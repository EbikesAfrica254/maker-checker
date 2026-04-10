-- update outbox status enum
ALTER TABLE maker_checker.outbox DROP CONSTRAINT chk_outbox_status;
ALTER TABLE maker_checker.outbox
    ADD CONSTRAINT chk_outbox_status
        CHECK (status IN ('DEAD_LETTER', 'FAILED', 'PENDING', 'SENT'));
