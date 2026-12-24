CREATE DATABASE user_db;
CREATE DATABASE order_db;
CREATE DATABASE catalog_db;
CREATE DATABASE payment_db;
CREATE DATABASE delivery_db;

\connect payment_db;

CREATE TABLE IF NOT EXISTS payments (
    id BIGSERIAL PRIMARY KEY,
    order_id BIGINT NOT NULL,
    customer_keycloak_id VARCHAR(255) NOT NULL,
    amount NUMERIC(15, 2) NOT NULL,
    method VARCHAR(50) NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
    idempotency_key VARCHAR(255) NOT NULL UNIQUE,
    transaction_ref VARCHAR(255),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

\connect delivery_db;

CREATE TABLE IF NOT EXISTS deliveries (
    id BIGSERIAL PRIMARY KEY,
    tracking_code VARCHAR(50) UNIQUE,
    order_id BIGINT NOT NULL UNIQUE,
    store_id BIGINT NOT NULL,
    customer_keycloak_id VARCHAR(255) NOT NULL,
    shipper_keycloak_id VARCHAR(255),
    shipping_type VARCHAR(30) NOT NULL DEFAULT 'STANDARD',
    pickup_address TEXT NOT NULL,
    pickup_lat DOUBLE PRECISION,
    pickup_lng DOUBLE PRECISION,
    dropoff_address TEXT NOT NULL,
    dropoff_lat DOUBLE PRECISION,
    dropoff_lng DOUBLE PRECISION,
    otp_code VARCHAR(10),
    packing_proof_url TEXT,
    status VARCHAR(50) NOT NULL DEFAULT 'WAITING_SHIPPER',
    assigned_at TIMESTAMPTZ,
    delivered_at TIMESTAMPTZ
);

CREATE TABLE IF NOT EXISTS notifications (
    id BIGSERIAL PRIMARY KEY,
    recipient_keycloak_id VARCHAR(255) NOT NULL,
    title VARCHAR(255) NOT NULL,
    message TEXT NOT NULL,
    type VARCHAR(50) NOT NULL,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
