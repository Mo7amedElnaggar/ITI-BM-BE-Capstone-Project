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

Run the evaluation against the running stack with `./eval/run-eval.sh` (results go to `eval/results/`).
