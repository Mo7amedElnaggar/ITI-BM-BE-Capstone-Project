package org.copilot.assistant;

import org.copilot.assistant.CopilotDtos.AgentName;
import org.copilot.assistant.CopilotDtos.PreparedDraftResponse;
import org.copilot.assistant.StepRunner.StepFailure;
import org.copilot.assistant.agent.AgentMessages.PreparationRequest;
import org.copilot.assistant.agent.AgentMessages.RequestDraft;
import org.copilot.assistant.agent.AgentResult;
import org.copilot.assistant.agent.RequestPreparationAgent;
import org.copilot.assistant.run.CopilotRun;
import org.copilot.assistant.run.RunRecorder;
import org.copilot.common.ApiException;
import org.copilot.common.CopilotProperties;
import org.copilot.identity.AppUser;
import org.copilot.servicerequest.RequestCategory;
import org.copilot.servicerequest.RequestDtos.CreateRequest;
import org.copilot.servicerequest.RequestDtos.RequestView;
import org.copilot.servicerequest.ServiceRequestRepository;
import org.copilot.servicerequest.ServiceRequestService;
import java.time.Instant;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class DraftPreparationService {

    private final RunRecorder recorder;
    private final RequestPreparationAgent preparationAgent;
    private final StepRunner stepRunner;
    private final ServiceRequestService serviceRequests;
    private final ServiceRequestRepository requests;
    private final CopilotProperties.Agents settings;

    public DraftPreparationService(RunRecorder recorder, RequestPreparationAgent preparationAgent, StepRunner stepRunner,
                                   ServiceRequestService serviceRequests, ServiceRequestRepository requests,
                                   CopilotProperties properties) {
        this.recorder = recorder;
        this.preparationAgent = preparationAgent;
        this.stepRunner = stepRunner;
        this.serviceRequests = serviceRequests;
        this.requests = requests;
        this.settings = properties.agents();
    }

    public PreparedDraftResponse prepare(AppUser user, String runId) {
        CopilotRun run = recorder.find(runId)
                .filter(found -> found.isOwnedBy(user))
                .orElseThrow(() -> ApiException.notFound("Copilot run not found."));
        if (run.isRefused()) {
            throw ApiException.conflict("A service request cannot be prepared from a refused answer.");
        }
        RequestCategory category = run.getSuggestedCategory();
        if (category == null) {
            throw ApiException.unprocessable("No service request category applies to this answer.", List.of());
        }
        if (requests.existsBySourceRunId(runId)) {
            throw ApiException.conflict("A draft was already prepared from this answer.");
        }

        RunLog runLog = new RunLog(recorder.stepCount(runId) + 1);
        Instant started = Instant.now();
        AgentResult<RequestDraft> result;
        try {
            result = stepRunner.run(() -> preparationAgent.run(
                    new PreparationRequest(run.getEffectiveQuestion(), run.getAnswer(), category, user.getBranchCode())),
                    settings.preparationTimeout());
        } catch (StepFailure failure) {
            runLog.failed(AgentName.REQUEST_PREPARATION, failure.status(), failure.getMessage(), started);
            recorder.appendSteps(runId, runLog);
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "The copilot could not prepare a draft right now. Please try again.", List.of());
        }
        runLog.succeeded(AgentName.REQUEST_PREPARATION, result.summary(), result.iterations(), started, result.modelCalls());

        RequestDraft draft = result.output();
        RequestView created = serviceRequests.create(user,
                new CreateRequest(category, draft.title(), draft.description(), draft.payload()),
                runId, "Draft prepared by the Request Preparation Agent");
        recorder.appendSteps(runId, runLog);
        return new PreparedDraftResponse(created, draft.missingFields());
    }
}
