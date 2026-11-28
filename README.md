# ITI-BM-BE-Capstone-Project
evelop an internal A I copilot that helps simulated Banque Misr branch employees find reliable information about banking products and procedures, answer operational questions using approved documentation, and prepare service requests for supervisor review. 

## Run with Docker

```bash
cp .env.example .env        # then set JWT_SECRET to a random string of at least 32 characters
docker compose up --build
```

- App: http://localhost:3000 (nginx serves the frontend and proxies `/api` to the backend)
- Backend: http://localhost:8081 (health: `/actuator/health/readiness`)
- Swagger UI: http://localhost:8081/swagger-ui.html (call `POST /api/auth/login`, then paste the `accessToken` into "Authorize")
- Postgres (pgvector): `localhost:5432`, database `operations_copilot`

The first start downloads the embedding model and ingests `corpus/`, so the backend takes a minute or two to report healthy. The corpus is copied into the backend image; run `docker compose up --build` after changing it.

Demo users (seeded while `COPILOT_DEMO_SEED_USERS=true`): `employee1` / `Employee@123`, `employee2` / `Employee@123`, `supervisor1` / `Supervisor@123`, `supervisor2` / `Supervisor@123`.

## Follow-up questions

`POST /api/copilot/ask` accepts an optional `previousRunId` (the latest run of the conversation). The backend loads the earlier questions from its own records, using only the caller's runs and only answered questions, at most two back. It searches and validates the follow-up together with them, so "What about the fees?" works after a debit card question. Screening still applies to what the user typed. A follow-up that the documents found do not address is refused, and a `previousRunId` that does not belong to the caller returns 404. The response carries `previousRunId` and `standaloneQuestion` (what was searched); "New conversation" in the chat clears the context.

Run the evaluation against the running stack with `./eval/run-eval.sh` (results go to `eval/results/`).
