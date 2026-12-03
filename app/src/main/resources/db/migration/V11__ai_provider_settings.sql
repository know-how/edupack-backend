CREATE TABLE ai_provider_settings (
    id SMALLINT PRIMARY KEY CHECK (id = 1),
    provider_name VARCHAR(80) NOT NULL,
    base_url VARCHAR(500) NOT NULL,
    chat_model VARCHAR(120) NOT NULL,
    embedding_model VARCHAR(120) NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);
