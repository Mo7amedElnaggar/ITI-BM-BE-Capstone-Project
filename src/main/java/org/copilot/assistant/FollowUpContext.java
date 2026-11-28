package org.copilot.assistant;

import org.copilot.assistant.run.CopilotRun;
import org.copilot.assistant.run.RunRecorder;
import org.copilot.common.ApiException;
import org.copilot.identity.AppUser;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.function.UnaryOperator;
import org.springframework.stereotype.Component;

/**
 * Resolves the conversation a follow-up question belongs to. The context is read from the stored runs, never from
 * the client, so a caller cannot plant earlier "answers". Only the caller's own runs are used, and only questions
 * that were answered: a refused question (for example a prompt injection) never becomes context.
 */
@Component
public class FollowUpContext {

    /** The standalone question is the follow-up followed by this marker and the earlier questions. */
    public static final String MARKER = " (follow-up to: ";

    static final int MAX_EARLIER_QUESTIONS = 2;
    private static final int MAX_RUNS_WALKED = 6;

    public record Conversation(String previousRunId, List<String> earlierQuestions) {

        public boolean hasContext() {
            return !earlierQuestions.isEmpty();
        }

        public String standalone(String followUp, UnaryOperator<String> clean) {
            if (!hasContext()) {
                return followUp;
            }
            return followUp + MARKER + String.join("; ", earlierQuestions.stream().map(clean).toList()) + ")";
        }
    }

    private final RunRecorder recorder;

    public FollowUpContext(RunRecorder recorder) {
        this.recorder = recorder;
    }

    public Optional<Conversation> resolve(AppUser user, String previousRunId) {
        if (previousRunId == null || previousRunId.isBlank()) {
            return Optional.empty();
        }
        CopilotRun previous = owned(user, previousRunId)
                .orElseThrow(() -> ApiException.notFound("Copilot run not found."));

        List<String> earlier = new ArrayList<>();
        CopilotRun current = previous;
        for (int walked = 0; current != null && walked < MAX_RUNS_WALKED && earlier.size() < MAX_EARLIER_QUESTIONS; walked++) {
            if (!current.isRefused()) {
                earlier.add(current.getQuestion());
            }
            current = current.getPreviousRunId() == null ? null : owned(user, current.getPreviousRunId()).orElse(null);
        }
        Collections.reverse(earlier);
        return Optional.of(new Conversation(previous.getRunId(), List.copyOf(earlier)));
    }

    /** The follow-up text without the earlier questions, or the whole text when it is not a follow-up. */
    public static String followUpPart(String standaloneQuestion) {
        int marker = standaloneQuestion.indexOf(MARKER);
        return marker < 0 ? standaloneQuestion : standaloneQuestion.substring(0, marker);
    }

    private Optional<CopilotRun> owned(AppUser user, String runId) {
        return recorder.find(runId).filter(run -> run.isOwnedBy(user));
    }
}
