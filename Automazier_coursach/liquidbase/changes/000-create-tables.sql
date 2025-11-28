--liquibase formatted sql

--changeset Andrii Sereda:v1-1 runOnChange:true
CREATE TABLE scripts_executed (
        id SERIAL PRIMARY KEY,
        script_name VARCHAR(255) NOT NULL,
        timestamp TIMESTAMPTZ(0) NOT NULL DEFAULT CURRENT_TIMESTAMP(0),
        additional_info VARCHAR(255)
);
