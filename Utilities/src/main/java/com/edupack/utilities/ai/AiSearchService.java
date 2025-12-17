package com.edupack.utilities.ai;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
public class AiSearchService {

    private static final Logger logger = LoggerFactory.getLogger(AiSearchService.class);

    @Value("${openai.api.url:https://api.openai.com/v1}")
    private String openAiApiUrl;

    @Value("${openai.api.key}")
    private String openAiApiKey;

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    // In-memory vector store for MVP (Map<EntityId, Embedding>)
    // In production, use a Vector DB like Pinecone, Milvus, or pgvector
    private final Map<String, List<Double>> entityEmbeddings = new HashMap<>();
    private final Map<String, String> entityDescriptions = new HashMap<>();


    public AiSearchService() {
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
    }

    /**
     * Generate embedding for a given text using OpenAI text-embedding-ada-002
     */
    public List<Double> generateEmbedding(String text) {
        if (text == null || text.isBlank()) {
            return Collections.emptyList();
        }

        try {
            String url = openAiApiUrl + "/embeddings";
            
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("input", text);
            requestBody.put("model", "text-embedding-ada-002");

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(openAiApiKey);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            // Simple response parsing (better to use DTOs)
            JsonNode response = restTemplate.postForObject(url, entity, JsonNode.class);

            if (response != null && response.has("data")) {
                JsonNode embeddingNode = response.get("data").get(0).get("embedding");
                List<Double> embedding = new ArrayList<>();
                if (embeddingNode.isArray()) {
                    for (JsonNode val : embeddingNode) {
                        embedding.add(val.asDouble());
                    }
                }
                return embedding;
            }

        } catch (Exception e) {
            logger.error("Failed to generate embedding", e);
        }

        return Collections.emptyList();
    }

    /**
     * Index an entity (store its embedding in memory)
     */
    public void indexEntity(String entityId, String description) {
        List<Double> embedding = generateEmbedding(description);
        if (!embedding.isEmpty()) {
            entityEmbeddings.put(entityId, embedding);
            entityDescriptions.put(entityId, description);
            logger.info("Indexed entity: {}", entityId);
        }
    }

    /**
     * Perform semantic search against indexed entities
     */
    public List<SearchResult> search(String query, int topK) {
        List<Double> queryEmbedding = generateEmbedding(query);
        if (queryEmbedding.isEmpty()) {
            return Collections.emptyList();
        }

        List<SearchResult> results = new ArrayList<>();

        for (Map.Entry<String, List<Double>> entry : entityEmbeddings.entrySet()) {
            String id = entry.getKey();
            List<Double> targetEmbedding = entry.getValue();
            double similarity = cosineSimilarity(queryEmbedding, targetEmbedding);
            results.add(new SearchResult(id, entityDescriptions.get(id), similarity));
        }

        results.sort((a, b) -> Double.compare(b.score(), a.score())); // Descending order

        if (results.size() > topK) {
            return results.subList(0, topK);
        }
        return results;
    }

    private double cosineSimilarity(List<Double> v1, List<Double> v2) {
        if (v1.size() != v2.size() || v1.isEmpty()) {
            return 0.0;
        }

        double dotProduct = 0.0;
        double normA = 0.0;
        double normB = 0.0;

        for (int i = 0; i < v1.size(); i++) {
            dotProduct += v1.get(i) * v2.get(i);
            normA += Math.pow(v1.get(i), 2);
            normB += Math.pow(v2.get(i), 2);
        }

        if (normA == 0 || normB == 0) {
            return 0.0;
        }
        return dotProduct / (Math.sqrt(normA) * Math.sqrt(normB));
    }

    public record SearchResult(String id, String description, double score) {}
}
