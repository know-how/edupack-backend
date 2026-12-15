-- ============================================================================
-- Edupack ERP - V38: AI document intelligence (RAG)
-- ============================================================================
-- Read-only document corpus for grounded, cited answers. Embeddings use the
-- pgvector extension. The embedding column is intentionally declared without a
-- fixed dimension so any provider can be used; all chunks of a corpus must be
-- embedded with the same model. Once the dimension is stable, it can be pinned
-- (ALTER COLUMN embedding TYPE vector(N)) and an HNSW index added for scale.

CREATE EXTENSION IF NOT EXISTS vector;

CREATE TABLE IF NOT EXISTS public.ai_document (
    id                     BIGSERIAL PRIMARY KEY,
    active                 boolean DEFAULT true,
    created_by             character varying(255),
    created_date           timestamp(6) without time zone,
    deleted                boolean DEFAULT false,
    last_modified_by       character varying(255),
    last_modified_date     timestamp(6) without time zone,
    version                integer,
    title                  character varying(255) NOT NULL,
    filename               character varying(512) NOT NULL,
    content_type           character varying(128),
    module                 character varying(64),
    source                 character varying(64),
    sha256                 character varying(64) NOT NULL,
    status                 character varying(32) NOT NULL DEFAULT 'PENDING',
    error_message          character varying(2000),
    chunk_count            integer NOT NULL DEFAULT 0,
    embedding_model        character varying(160),
    embedding_dimensions   integer
);

CREATE UNIQUE INDEX IF NOT EXISTS ux_ai_document_sha256
    ON public.ai_document (sha256);

CREATE INDEX IF NOT EXISTS ix_ai_document_module
    ON public.ai_document (module);

CREATE INDEX IF NOT EXISTS ix_ai_document_status
    ON public.ai_document (status);

CREATE TABLE IF NOT EXISTS public.ai_document_chunk (
    id                  BIGSERIAL PRIMARY KEY,
    active              boolean DEFAULT true,
    created_by          character varying(255),
    created_date        timestamp(6) without time zone,
    deleted             boolean DEFAULT false,
    last_modified_by    character varying(255),
    last_modified_date  timestamp(6) without time zone,
    version             integer,
    document_id         bigint NOT NULL,
    chunk_index         integer NOT NULL,
    content             text NOT NULL,
    token_count         integer,
    embedding           vector,
    CONSTRAINT fk_ai_document_chunk_document
        FOREIGN KEY (document_id) REFERENCES public.ai_document (id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS ix_ai_document_chunk_document
    ON public.ai_document_chunk (document_id);

CREATE INDEX IF NOT EXISTS ix_ai_document_chunk_order
    ON public.ai_document_chunk (document_id, chunk_index);
