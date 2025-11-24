-- Create onboarding database
CREATE DATABASE onboarding;

\c onboarding

-- Onboarding view table for queries
CREATE TABLE IF NOT EXISTS onboarding_view (
    workflow_id VARCHAR(255) PRIMARY KEY,
    customer_id VARCHAR(255),
    customer_name VARCHAR(255) NOT NULL,
    customer_type VARCHAR(50) NOT NULL,
    sales_person_id VARCHAR(255) NOT NULL,
    status VARCHAR(50) NOT NULL,
    offer_amount DECIMAL(12, 2),
    discount_percentage DECIMAL(5, 2),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Onboarding events table for audit trail
CREATE TABLE IF NOT EXISTS onboarding_events (
    id BIGSERIAL PRIMARY KEY,
    workflow_id VARCHAR(255) NOT NULL,
    event_type VARCHAR(100) NOT NULL,
    event_data TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Create indices for better query performance
CREATE INDEX idx_onboarding_status ON onboarding_view(status);
CREATE INDEX idx_onboarding_customer ON onboarding_view(customer_name);
CREATE INDEX idx_events_workflow ON onboarding_events(workflow_id);
CREATE INDEX idx_events_created ON onboarding_events(created_at);
