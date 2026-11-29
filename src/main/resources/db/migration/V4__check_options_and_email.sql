ALTER TABLE monitors ADD COLUMN bearer_ciphertext text;
ALTER TABLE monitors ADD COLUMN max_latency_ms integer CHECK (max_latency_ms BETWEEN 1 AND 30000);
ALTER TABLE monitors ADD COLUMN expected_media_type varchar(127);
ALTER TABLE executions DROP CONSTRAINT executions_outcome_check;
ALTER TABLE executions ADD CHECK (outcome IN (
    'PASSED', 'UNEXPECTED_STATUS', 'TIMEOUT', 'NETWORK_ERROR', 'UNEXPECTED_MEDIA_TYPE', 'SLOW_RESPONSE'
));
ALTER TABLE notifications ADD COLUMN email_due_at timestamptz;
ALTER TABLE notifications ADD COLUMN email_attempts integer NOT NULL DEFAULT 0;
ALTER TABLE notifications ADD COLUMN email_sent_at timestamptz;
CREATE INDEX notifications_email_due_idx ON notifications(email_due_at)
    WHERE email_due_at IS NOT NULL AND email_sent_at IS NULL;
