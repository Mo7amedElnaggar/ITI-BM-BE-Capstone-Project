package org.copilot.assistant.agent;

import org.copilot.assistant.CopilotDtos.AgentName;

public interface Agent<I, O> {

    AgentName name();

    AgentResult<O> run(I input);
}
