CREATE TABLE IF NOT EXISTS products (
    id VARCHAR(64) PRIMARY KEY,
    canonical_title TEXT NOT NULL,
    brand VARCHAR(120),
    category VARCHAR(120),
    gtin_ean VARCHAR(50),
    image_url TEXT,
    created_at TIMESTAMPTZ DEFAULT NOW(),
    updated_at TIMESTAMPTZ DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS platform_listings (
    id BIGSERIAL PRIMARY KEY,
    product_id VARCHAR(64) REFERENCES products(id) ON DELETE CASCADE,
    merchant_name VARCHAR(80) NOT NULL,
    platform_sku VARCHAR(100),
    product_url TEXT NOT NULL,
    current_price NUMERIC(12, 2) NOT NULL,
    currency VARCHAR(10) DEFAULT 'INR',
    shipping_cost NUMERIC(10, 2) DEFAULT 0.00,
    estimated_tax NUMERIC(10, 2) DEFAULT 0.00,
    in_stock BOOLEAN DEFAULT TRUE,
    seller_rating NUMERIC(3, 2),
    return_policy_days INT DEFAULT 7,
    last_scraped_at TIMESTAMPTZ DEFAULT NOW(),
    UNIQUE(product_id, merchant_name, platform_sku)
);

CREATE TABLE IF NOT EXISTS price_history (
    recorded_at TIMESTAMPTZ NOT NULL,
    product_id VARCHAR(64) NOT NULL,
    merchant_name VARCHAR(80) NOT NULL,
    price NUMERIC(12, 2) NOT NULL,
    currency VARCHAR(10) DEFAULT 'INR'
);

SELECT create_hypertable('price_history', 'recorded_at', if_not_exists => TRUE);
CREATE INDEX IF NOT EXISTS idx_price_history_prod_time ON price_history (product_id, recorded_at DESC);

CREATE TABLE IF NOT EXISTS buyer_intelligence_reports (
    product_id VARCHAR(64) PRIMARY KEY REFERENCES products(id) ON DELETE CASCADE,
    authenticity_score INT CHECK (authenticity_score BETWEEN 0 AND 100),
    buyer_profitability_score INT CHECK (buyer_profitability_score BETWEEN 0 AND 100),
    return_friendliness_score INT CHECK (return_friendliness_score BETWEEN 0 AND 100),
    price_verdict VARCHAR(30),
    aspect_breakdown_json JSONB NOT NULL,
    detected_anomalies_json JSONB,
    analyzed_at TIMESTAMPTZ DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS purchasing_automations (
    id BIGSERIAL PRIMARY KEY,
    user_id VARCHAR(100) NOT NULL,
    user_email VARCHAR(255) NOT NULL,
    product_id VARCHAR(64) REFERENCES products(id) ON DELETE CASCADE,
    target_price NUMERIC(12, 2) NOT NULL,
    auto_buy_enabled BOOLEAN DEFAULT FALSE,
    restock_radar_enabled BOOLEAN DEFAULT TRUE,
    encrypted_payment_token VARCHAR(512),
    status VARCHAR(30) DEFAULT 'ACTIVE',
    created_at TIMESTAMPTZ DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_active_automations ON purchasing_automations (product_id, target_price) WHERE status = 'ACTIVE';