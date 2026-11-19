package org.naggar.knowledge.ingestion;

import org.naggar.identity.AppUser;
import org.naggar.knowledge.Document;

public record IngestionRequest(
        String fileName,
        byte[] bytes,
        String title,
        String category,
        Document.Source source,
        String storagePath,
        AppUser ingestedBy) {
}
