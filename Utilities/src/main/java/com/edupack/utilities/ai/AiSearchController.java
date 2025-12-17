package com.edupack.utilities.ai;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ai")
public class AiSearchController {

    private final AiSearchService aiSearchService;

    public AiSearchController(AiSearchService aiSearchService) {
        this.aiSearchService = aiSearchService;
    }

    @GetMapping("/search")
    public List<AiSearchService.SearchResult> search(@RequestParam("q") String query,
                                                     @RequestParam(value = "limit", defaultValue = "5") int limit) {
        return aiSearchService.search(query, limit);
    }

    @PostMapping("/index")
    public void index(@RequestBody Map<String, String> payload) {
        // payload: { "id": "123", "text": "Student Name..." }
        if (payload.containsKey("id") && payload.containsKey("text")) {
            aiSearchService.indexEntity(payload.get("id"), payload.get("text"));
        }
    }
}
