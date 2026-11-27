package org.naggar.assistant.agent;

import org.naggar.assistant.ModelGateway.ModelReply;
import java.util.List;

public record AgentResult<T>(T output, String summary, int iterations, List<ModelReply> modelCalls) {
}
