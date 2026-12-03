ALTER TABLE monitors
    ADD COLUMN recovery_threshold integer NOT NULL DEFAULT 1 CHECK (recovery_threshold BETWEEN 1 AND 10),
    ADD COLUMN consecutive_successes integer NOT NULL DEFAULT 0 CHECK (consecutive_successes BETWEEN 0 AND 10);
