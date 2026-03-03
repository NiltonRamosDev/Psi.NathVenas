ALTER TABLE pacientes
ADD COLUMN IF NOT EXISTS foto_url VARCHAR(500);

CREATE TABLE IF NOT EXISTS app_settings (
    id BIGSERIAL PRIMARY KEY,
    key_name VARCHAR(120) NOT NULL UNIQUE,
    value_text TEXT,
    created_at TIMESTAMP(0),
    updated_at TIMESTAMP(0)
);

