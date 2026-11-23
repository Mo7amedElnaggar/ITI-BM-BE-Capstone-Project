package com.banquemisr.copilot.acceptance;

import java.util.ArrayList;
import java.util.List;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.Embedding;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.embedding.EmbeddingRequest;
import org.springframework.ai.embedding.EmbeddingResponse;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;

/**
 * Replaces the ONNX embedding model with a deterministic stub. Integration tests never retrieve
 * documents, so the vectors only need to satisfy the bean contract and the 384-dimension schema.
 */
@TestConfiguration
public class TestEmbeddingConfiguration {

    public static final int DIMENSIONS = 384;

    @Bean
    EmbeddingModel stubEmbeddingModel() {
        return new EmbeddingModel() {
            @Override
            public EmbeddingResponse call(EmbeddingRequest request) {
                List<Embedding> embeddings = new ArrayList<>();
                for (int i = 0; i < request.getInstructions().size(); i++) {
                    embeddings.add(new Embedding(new float[DIMENSIONS], i));
                }
                return new EmbeddingResponse(embeddings);
            }

            @Override
            public float[] embed(Document document) {
                return new float[DIMENSIONS];
            }

            @Override
            public int dimensions() {
                return DIMENSIONS;
            }
        };
    }
}
