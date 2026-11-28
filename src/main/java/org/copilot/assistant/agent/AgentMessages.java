package org.copilot.assistant.agent;

import org.copilot.retrieval.Evidence;
import org.copilot.servicerequest.RequestCategory;
import org.copilot.servicerequest.RequestPayload;
import java.util.List;

public final class AgentMessages {

    private AgentMessages() {
    }

    public record RetrievalRequest(String question) {
    }

    public record RetrievalResult(List<Evidence> evidence, String query) {
    }

    public record ValidationRequest(String question, List<Evidence> evidence) {
    }

    public record PreparationRequest(String question, String answer, RequestCategory category, String branchCode) {
    }

    public record RequestDraft(String title, String description, RequestPayload payload, List<String> missingFields) {
    }
}
