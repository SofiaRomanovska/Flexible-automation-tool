-- Liquibase changeset: 001-create-script-executions
-- Author: Automazier Team

CREATE TABLE script_executions (
    id BIGSERIAL PRIMARY KEY,
    script_id VARCHAR(255) NOT NULL,
    script_name VARCHAR(255) NOT NULL,
    timestamp TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status VARCHAR(50) NOT NULL,
    comment VARCHAR(500)
);

CREATE INDEX idx_script_id ON script_executions(script_id);
CREATE INDEX idx_timestamp ON script_executions(timestamp DESC);
CREATE INDEX idx_status ON script_executions(status);

COMMENT ON TABLE script_executions IS 'Історія виконань скриптів';
COMMENT ON COLUMN script_executions.script_id IS 'ID скрипта (з JSON)';
COMMENT ON COLUMN script_executions.status IS 'Статус виконання: SUCCESS або ERROR';
