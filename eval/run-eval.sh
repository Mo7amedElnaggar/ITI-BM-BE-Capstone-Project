#!/usr/bin/env bash
# Runs the evaluation against a backend that is already running (default http://localhost:8081).
# Needs the demo users (COPILOT_DEMO_SEED_USERS=true) and the bundled corpus loaded.
# Overrides: EVAL_BASE_URL, EVAL_CASES, EVAL_OUTPUT.
set -euo pipefail
cd "$(dirname "$0")/.."
MVN=./mvnw
[ -x "$MVN" ] || MVN=mvn
"$MVN" -q compile spring-boot:run -Dspring-boot.run.main-class=org.copilot.evaluation.EvaluationRunner
