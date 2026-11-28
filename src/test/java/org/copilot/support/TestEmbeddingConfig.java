package org.copilot.support;

import java.util.ArrayList;
import java.util.List;

import org.copilot.knowledge.DocumentChunk;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.Embedding;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.embedding.EmbeddingRequest;
import org.springframework.ai.embedding.EmbeddingResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * The test profile turns off the local ONNX embedding model (spring.ai.model.embedding=none) so tests never
 * download it. This stand-in returns a fixed-size vector derived from the text, which is enough for wiring.
 */
@Configuration
@Profile("test")
public class TestEmbeddingConfig {

    @Bean
    EmbeddingModel embeddingModel() {
        return new EmbeddingModel() {
            @Override
            public EmbeddingResponse call(EmbeddingRequest request) {
                List<Embedding> embeddings = new ArrayList<>();
                List<String> texts = request.getInstructions();
                for (int i = 0; i < texts.size(); i++) {
                    embeddings.add(new Embedding(vector(texts.get(i)), i));
                }
                return new EmbeddingResponse(embeddings);
            }

            @Override
            public float[] embed(Document document) {
                return vector(document.getText());
            }

            @Override
            public int dimensions() {
                return DocumentChunk.EMBEDDING_DIMENSIONS;
            }
        };
    }

    private static float[] vector(String text) {
        float[] vector = new float[DocumentChunk.EMBEDDING_DIMENSIONS];
        vector[Math.floorMod(text == null ? 0 : text.hashCode(), vector.length)] = 1f;
        return vector;
    }
}
