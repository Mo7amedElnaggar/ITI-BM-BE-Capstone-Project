package org.copilot.assistant.agent;

import org.copilot.assistant.ModelGateway.ModelReply;
import java.util.List;

public record AgentResult<T>(T output, String summary, int iterations, List<ModelReply> modelCalls) {
}
