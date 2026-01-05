# Stoom Project Configuration

Docker Compose configuration for running the complete Stoom gaming platform, including infrastructure services, the platform backend/frontend, AI services, analytics, and three integrated games.

## Prerequisites

- Docker and Docker Compose installed
- Access to GitLab container registry (for pulling images)
- `.env` file configured with required environment variables
- `gcp-credentials.json` file placed at root level for access to the stoom google cloud bucket

## Quick Start

Start the services in the following order:

```bash
# 1. Infrastructure (PostgreSQL, RabbitMQ, Keycloak, Redis, Nginx)
docker compose -f [compose.yaml](http://_vscodecontentref_/0) up -d

# 2. Platform (Backend & Frontend)
docker compose -f [platform.yaml](http://_vscodecontentref_/1) up -d

# 3. AI Services (AI Player & Chatbot)
docker compose -f [ai.yaml](http://_vscodecontentref_/2) up -d

# 4. Analytics (Elasticsearch, Logstash, Kibana)
docker compose -f [analytics.yaml](http://_vscodecontentref_/3) up -d

# 5. Games (optional - run as needed)
docker compose -f [tictactoe.yaml](http://_vscodecontentref_/4) up -d
docker compose -f [kdg-chess.yaml](http://_vscodecontentref_/5) up -d
docker compose -f [chess.yaml](http://_vscodecontentref_/6) up -d  # Blitz Chess
```

## Services Overview

Infrastructure (`compose.yaml`)

- **PostgreSQL**: Primary database (port 5432)
- **RabbitMQ**: Message broker (ports 5672, 15672)
- **Keycloak**: Authentication & authorization (port 8180)
- **Redis**: Caching layer (port 6379)
- **Nginx**: Reverse proxy/gateway (port 80)
- **Stripe**: Webhook listener

Platform (`platform.yaml`)

- **Backend**: Spring Boot application
- **Frontend**: React.js application
- Integrates with Keycloak, PostgreSQL, Redis, RabbitMQ, Google Cloud Storage ...

AI Services (`ai.yaml`)

- **AI Player**: Game-playing AI service
- **AI Chatbot**: Recommendation system (⚠️ currently has issues with Ollama version compatibility)
- **Ollama**: LLM inference engine
- **AI PostgreSQL**: Separate database with pgvector support

Analytics (`analytics.yaml`)

- **Logstash**: Log aggregation and processing
- **Elasticsearch**: Search and analytics engine 
- **Kibana**: Visualization dashboard

Games

- **Tic-Tac-Toe** (`tictactoe.yaml`)
- **KDG Chess** (`kdg-chess.yaml`) 
- **Blitz Chess** (`chess.yaml`)

## Known Issues

### AI Chatbot

Ollama currently experiences compatibility issues with versions. This means the AI chatbot will start but will not function correctly. This is actively being investigated by the AI team. The AI player functionality is not affected.

## Main Environment Variables

Create a `.env` file in the project root with the following variables:

```bash
REDIS_HOST=redis
REDIS_PORT=6379

DB_HOST=postgres
DB_PORT=5432
DB_USER=user
DB_PASS=password

RABBIT_HOST=rabbitmq
RABBIT_PORT=5672
RABBIT_USER=user
RABBIT_PASS=password

JWK_SET_URI=http://keycloak:8180/auth/realms/stoom/protocol/openid-connect/certs
TOKEN_URI=http://keycloak:8180/auth/realms/stoom/protocol/openid-connect/token

TICTACTOE_CLIENT_SECRET=
PLATFORM_CLIENT_SECRET=
CHESS_CLIENT_SECRET=
KDG_CHESS_ACL_CLIENT_SECRET=

SENDER_EMAIL=
SENDGRID_API_KEY=

STRIPE_SECRET_KEY=
STRIPE_WEBHOOK_SECRET=whsec_d6d0cf573f156a0a7345af91de98edb6b99893112d4c2633fce537480d9cef62
```

**Secrets should be asked for or configured in Keycloak.**

## AI Environment Variables

The setup of the AI chatbot is quite complex. Since, it currently doesn't work, we won't go in to detail.

Once the issue gets resolved, the following env variables should be added to the `.env` file:

```bash
# -----------------------------------------------------------------------------
# CORS Configuration
# -----------------------------------------------------------------------------

# Allowed Origins
ALLOWED_ORIGINS=http://localhost:8000

# -----------------------------------------------------------------------------
# Ollama Configuration
# -----------------------------------------------------------------------------

# Ollama Base URL
OLLAMA_BASE_URL=http://ollama:11434

# Ollama API Key
# Set to your own Ollama API Key
OLLAMA_API_KEY=

# Chat Model
CHAT_MODEL=gpt-oss:20b-cloud

# Embeddings Model
EMBEDDING_MODEL=bge-m3

# Keep Alive
KEEP_ALIVE=-1

# -----------------------------------------------------------------------------
# Database Configuration
# -----------------------------------------------------------------------------

# Database User
POSTGRES_USER=postgres

# Database Password
POSTGRES_PASSWORD=supDnQL7Gd1bMr2U5z4S85wV

# Database Name
POSTGRES_DB=production

# Database Host
POSTGRES_HOST=ai-postgres

# Database Port
POSTGRES_PORT=5432

# -----------------------------------------------------------------------------
# Retrieval Configuration
# -----------------------------------------------------------------------------

# Chunk Size
CHUNK_SIZE=800

# Chunk Size
CHUNK_SIZE_MIN=50

# Chunk Overlap
CHUNK_OVERLAP=100

# Number Of Retrievals
RETRIEVER_K=5

# -----------------------------------------------------------------------------
# Document Upload Configuration
# -----------------------------------------------------------------------------

# Data Folder Path
DATA_PATH=/data

# Max File Size
MAX_FILE_SIZE=52428800

# -----------------------------------------------------------------------------
# Rate Limit Configuration
# -----------------------------------------------------------------------------

# Rate Limit Chat
RATE_LIMIT_CHAT=10

# Rate Limit Chat Window
RATE_LIMIT_CHAT_WINDOW=60

# Rate Limit Upload
RATE_LIMIT_UPLOAD=5

# Rate Limit Upload Window
RATE_LIMIT_UPLOAD_WINDOW=300

# Rate Limit Default
RATE_LIMIT_DEFAULT=30

# Rate Limit Default Window
RATE_LIMIT_DEFAULT_WINDOW=60
```

## Accessing Services

- **Platform:** http://localhost:80
- **Keycloak Admin:** http://localhost:80/auth