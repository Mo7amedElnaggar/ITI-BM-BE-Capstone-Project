CREATE TABLE app_user (
    id UUID PRIMARY KEY,
    username VARCHAR(30) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    full_name VARCHAR(120) NOT NULL,
    role VARCHAR(16) NOT NULL CHECK (role IN ('EMPLOYEE', 'SUPERVISOR')),
    branch_code VARCHAR(7) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE audit_event (
    id UUID PRIMARY KEY,
    action VARCHAR(40) NOT NULL,
    actor_id UUID REFERENCES app_user (id),
    resource_type VARCHAR(40) NOT NULL,
    resource_id VARCHAR(100) NOT NULL,
    detail VARCHAR(1000),
    run_id VARCHAR(64),
    at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX audit_event_run ON audit_event (run_id);
CREATE INDEX audit_event_at ON audit_event (at DESC);
