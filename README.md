# edupack-backend
School management system erp with java springboot

## AI knowledge assistant

The `Utilities` module provides an OpenAI-compatible AI provider client and a
retrieval-grounded chat endpoint. Configure the active provider in the
application environment:

| Variable | Default | Purpose |
|---|---|---|
| `AI_PROVIDER_NAME` | `openai-compatible` | Initial provider label |
| `AI_PROVIDER_BASE_URL` | `https://api.openai.com/v1` | Initial OpenAI-compatible API base URL |
| `AI_PROVIDER_API_KEY` | empty | Provider key; `OPENAI_API_KEY` is accepted as a fallback |
| `AI_CHAT_MODEL` | `gpt-4o-mini` | Initial chat completion model |
| `AI_EMBEDDING_MODEL` | `text-embedding-3-small` | Initial embedding model |
| `AI_CONNECT_TIMEOUT_MS` | `5000` | Connection timeout |
| `AI_READ_TIMEOUT_MS` | `30000` | Request timeout |

`POST /api/ai/index` indexes `{ "id": "...", "text": "..." }`,
`GET /api/ai/search?q=...&limit=5` performs semantic search,
`POST /api/ai/chat` accepts `{ "message": "...", "limit": 5 }`, and
`GET /api/ai/provider` reports the selected provider and model names without
exposing credentials. Admins can update the provider name, base URL, and model
names through `PUT /api/ai/provider`; these values are persisted in PostgreSQL
by Flyway migration V11 and applied immediately. The API key remains
environment-only. AI endpoints require authentication, and provider updates
require an administrator role.

Admins can also maintain a catalog of OpenAI-compatible providers and their
models from the AI Providers and AI Model Catalog pages. The catalog is stored
in PostgreSQL by Flyway migration V12 and supports provider/model create, edit,
and delete operations. Registered models marked as chat or embedding-capable
are available as selections on the AI Settings page. Catalog entries do not
store credentials; requests use the backend's environment-managed API key.
Provider and model catalog endpoints are under `/api/ai/providers` and require
an administrator role. Anthropic- and Gemini-specific request formats are not
supported by the current AI client.

The index is currently in-memory and is cleared whenever the application
restarts. This is a retrieval-augmented assistant foundation, not yet a
persistent document-ingestion or autonomous-agent workflow.
