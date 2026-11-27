package org.naggar.assistant.agent;

import org.naggar.assistant.CopilotDtos.AgentName;

public interface Agent<I, O> {

    AgentName name();

    AgentResult<O> run(I input);
}
