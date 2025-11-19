-- Create claim_history table for audit trail
CREATE TABLE claim_history (
    id BIGSERIAL PRIMARY KEY,
    claim_id BIGINT NOT NULL,
    previous_status VARCHAR(50),
    new_status VARCHAR(50) NOT NULL,
    action VARCHAR(100) NOT NULL,
    notes TEXT,
    changed_by VARCHAR(100) NOT NULL,
    changed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_claim_history_claim
        FOREIGN KEY (claim_id) REFERENCES warranty_claims(id)
        ON DELETE CASCADE
);

CREATE INDEX idx_claim_history_claim_id ON claim_history(claim_id);
CREATE INDEX idx_claim_history_changed_at ON claim_history(changed_at);

-- Add comments for documentation
COMMENT ON TABLE warranty_claims IS 'Main table storing warranty claim information';
COMMENT ON TABLE claim_parts IS 'Parts associated with warranty claims';
COMMENT ON TABLE claim_attachments IS 'File attachments for warranty claims (photos, reports, etc.)';
COMMENT ON TABLE claim_history IS 'Audit trail of all changes to warranty claims';