package com.edupack.utilities.ai.rag;

import java.util.List;

/** Converts embedding vectors to the pgvector text literal format. */
public final class AiRagVectors {

    private AiRagVectors() {
    }

    public static String toLiteral(List<Double> embedding) {
        if (embedding == null || embedding.isEmpty()) {
            throw new IllegalArgumentException("Embedding vector is empty.");
        }
        StringBuilder builder = new StringBuilder("[");
        for (int index = 0; index < embedding.size(); index++) {
            if (index > 0) {
                builder.append(',');
            }
            double value = embedding.get(index);
            if (!Double.isFinite(value)) {
                throw new IllegalArgumentException("Embedding vector contains a non-finite value.");
            }
            builder.append(value);
        }
        return builder.append(']').toString();
    }
}
