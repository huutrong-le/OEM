-- Create warranty_claims table
CREATE TABLE warranty_claims (
    id BIGSERIAL PRIMARY KEY,
    claim_number VARCHAR(50) UNIQUE NOT NULL,
    vehicle_id BIGINT NOT NULL,
    vehicle_vin VARCHAR(17) NOT NULL,
    service_center_id BIGINT NOT NULL,
    service_center_name VARCHAR(255) NOT NULL,
    fault_description TEXT NOT NULL,
    diagnostic_info TEXT,
    status VARCHAR(50) NOT NULL DEFAULT 'DRAFT',
    fault_category VARCHAR(50) NOT NULL,
    estimated_cost DECIMAL(10, 2),
    approved_cost DECIMAL(10, 2),
    rejection_reason TEXT,
    submitted_date TIMESTAMP,
    approved_date TIMESTAMP,
    rejected_date TIMESTAMP,
    completed_date TIMESTAMP,
    assigned_technician VARCHAR(100),
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_status CHECK (status IN (
        'DRAFT', 'SUBMITTED', 'UNDER_REVIEW', 'APPROVED',
        'REJECTED', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED'
    )),
    CONSTRAINT chk_fault_category CHECK (fault_category IN (
        'BATTERY', 'MOTOR', 'BMS', 'INVERTER',
        'CHARGER', 'ELECTRICAL', 'MECHANICAL', 'SOFTWARE', 'OTHER'
    ))
);

-- Create claim_parts table
CREATE TABLE claim_parts (
    id BIGSERIAL PRIMARY KEY,
    claim_id BIGINT NOT NULL,
    part_code VARCHAR(100) NOT NULL,
    part_name VARCHAR(255) NOT NULL,
    serial_number VARCHAR(100),
    quantity INTEGER NOT NULL DEFAULT 1,
    unit_cost DECIMAL(10, 2),
    total_cost DECIMAL(10, 2),
    part_action VARCHAR(50) NOT NULL,
    notes TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_claim_parts_claim
        FOREIGN KEY (claim_id) REFERENCES warranty_claims(id)
        ON DELETE CASCADE,
    CONSTRAINT chk_part_action CHECK (part_action IN ('REPLACE', 'REPAIR', 'INSPECT')),
    CONSTRAINT chk_quantity CHECK (quantity > 0)
);

-- Create claim_attachments table
CREATE TABLE claim_attachments (
    id BIGSERIAL PRIMARY KEY,
    claim_id BIGINT NOT NULL,
    file_name VARCHAR(255) NOT NULL,
    file_type VARCHAR(100),
    file_url TEXT NOT NULL,
    file_size BIGINT,
    attachment_type VARCHAR(50) NOT NULL,
    description TEXT,
    uploaded_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    uploaded_by VARCHAR(100),

    CONSTRAINT fk_claim_attachments_claim
        FOREIGN KEY (claim_id) REFERENCES warranty_claims(id)
        ON DELETE CASCADE,
    CONSTRAINT chk_attachment_type CHECK (attachment_type IN (
        'INSPECTION_REPORT', 'PHOTO', 'DIAGNOSTIC_LOG', 'INVOICE', 'OTHER'
    ))
);

-- Create indexes for better query performance
CREATE INDEX idx_warranty_claims_vehicle_id ON warranty_claims(vehicle_id);
CREATE INDEX idx_warranty_claims_service_center_id ON warranty_claims(service_center_id);
CREATE INDEX idx_warranty_claims_status ON warranty_claims(status);
CREATE INDEX idx_warranty_claims_claim_number ON warranty_claims(claim_number);
CREATE INDEX idx_warranty_claims_submitted_date ON warranty_claims(submitted_date);
CREATE INDEX idx_warranty_claims_fault_category ON warranty_claims(fault_category);

CREATE INDEX idx_claim_parts_claim_id ON claim_parts(claim_id);
CREATE INDEX idx_claim_parts_part_code ON claim_parts(part_code);

CREATE INDEX idx_claim_attachments_claim_id ON claim_attachments(claim_id);

-- Create trigger to update updated_at timestamp
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

CREATE TRIGGER update_warranty_claims_updated_at
    BEFORE UPDATE ON warranty_claims
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();