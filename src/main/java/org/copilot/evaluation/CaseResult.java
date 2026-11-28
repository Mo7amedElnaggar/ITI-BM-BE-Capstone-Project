package org.copilot.evaluation;

record CaseResult(String id, String category, String description, boolean passed, String expected, String actual) {
}
