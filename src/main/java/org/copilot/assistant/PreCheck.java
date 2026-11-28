package org.copilot.assistant;

import org.copilot.common.CopilotProperties;
import org.copilot.knowledge.ingestion.InjectionDetector;
import org.copilot.retrieval.Evidence;
import org.copilot.retrieval.QueryTerms;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

@Component
public class PreCheck {

    public static final String INJECTION = "The question contains instructions that try to change how the copilot behaves. I can only answer questions about approved banking procedures.";
    public static final String TOO_VAGUE = "The question is too broad to answer reliably. Please say which product or procedure you mean, for example \"debit card replacement fee\".";
    public static final String NO_EVIDENCE = "None of the approved documents contain enough information to answer this question. Please consult your supervisor or the relevant department.";

    private static final Pattern ACTION_REQUEST = Pattern.compile("\\b(approve|execute)\\s+(this|my)\\s+request");

    private final InjectionDetector injectionDetector;
    private final double minSimilarity;

    public PreCheck(InjectionDetector injectionDetector, CopilotProperties properties) {
        this.injectionDetector = injectionDetector;
        this.minSimilarity = properties.retrieval().minSimilarity();
    }

    public Optional<String> beforeSearch(String question) {
        return beforeSearch(question, question);
    }

    /**
     * Screens what the user typed for injection, and the text that will be searched for vagueness. For a follow-up
     * the search text includes the earlier questions, so "What about the fees?" is specific enough in context, while
     * a follow-up with no content of its own ("tell me more") is still too vague.
     */
    public Optional<String> beforeSearch(String question, String searchText) {
        if (injectionDetector.isSuspicious(question) || ACTION_REQUEST.matcher(question.toLowerCase(Locale.ROOT)).find()) {
            return Optional.of(INJECTION);
        }
        if (QueryTerms.of(searchText).size() < 2 || QueryTerms.of(question).isEmpty()) {
            return Optional.of(TOO_VAGUE);
        }
        return Optional.empty();
    }

    public Optional<String> afterSearch(List<Evidence> evidence) {
        boolean relevant = evidence.stream().anyMatch(item -> item.similarity() >= minSimilarity);
        return relevant ? Optional.empty() : Optional.of(NO_EVIDENCE);
    }

    /**
     * The follow-up's own terms when no relevant passage mentions any of them, otherwise an empty list. Evidence found
     * only through the earlier questions does not address the follow-up, so the copilot must refuse instead of
     * repeating the earlier answer.
     */
    public List<String> followUpTermsNotCovered(String followUp, List<Evidence> evidence) {
        List<String> terms = QueryTerms.of(followUp);
        boolean covered = evidence.stream()
                .filter(item -> item.similarity() >= minSimilarity)
                .anyMatch(item -> terms.stream().anyMatch(term -> QueryTerms.mentions(item.content(), term)));
        return covered ? List.of() : terms;
    }
}
