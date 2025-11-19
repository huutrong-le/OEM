-- Create vehicles table
CREATE TABLE vehicles (
    id BIGSERIAL PRIMARY KEY,
    vin VARCHAR(17) UNIQUE NOT NULL,
    model VARCHAR(100) NOT NULL,
    manufacturer VARCHAR(100) NOT NULL,
    manufacturing_year INTEGER,
    battery_capacity DOUBLE PRECISION,
    motor_power DOUBLE PRECISION,
    purchase_date TIMESTAMP,
    warranty_start_date TIMESTAMP,
    warranty_end_date TIMESTAMP,
    customer_name VARCHAR(255) NOT NULL,
    customer_email VARCHAR(255),
    customer_phone VARCHAR(20),
    status VARCHAR(50) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Create vehicle_parts table
CREATE TABLE vehicle_parts (
    id BIGSERIAL PRIMARY KEY,
    vehicle_id BIGINT NOT NULL,
    part_name VARCHAR(255) NOT NULL,
    part_code VARCHAR(100) NOT NULL,
    serial_number VARCHAR(100) UNIQUE NOT NULL,
    installation_date TIMESTAMP,
    part_type VARCHAR(50) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_vehicle FOREIGN KEY (vehicle_id)
        REFERENCES vehicles(id) ON DELETE CASCADE
);

-- Create indexes
CREATE INDEX idx_vehicles_vin ON vehicles(vin);
CREATE INDEX idx_vehicles_status ON vehicles(status);
CREATE INDEX idx_vehicles_customer_email ON vehicles(customer_email);
CREATE INDEX idx_vehicle_parts_vehicle_id ON vehicle_parts(vehicle_id);
CREATE INDEX idx_vehicle_parts_serial_number ON vehicle_parts(serial_number);