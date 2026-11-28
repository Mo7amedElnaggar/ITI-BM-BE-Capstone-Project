package org.copilot.knowledge.ingestion;

import org.copilot.identity.AppUser;
import org.copilot.knowledge.Document;

public record IngestionRequest(
        String fileName,
        byte[] bytes,
        String title,
        String category,
        Document.Source source,
        String storagePath,
        AppUser ingestedBy) {
}
