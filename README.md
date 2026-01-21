# Stoom - Enterprise Gaming Platform

> A massively scalable online gaming platform built with microservices and modulith architecture, developed by a team of 5 over 8 weeks.

[![Java](https://img.shields.io/badge/Java-21-orange.svg)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5-green.svg)](https://spring.io/projects/spring-boot)
[![React](https://img.shields.io/badge/React-19.2-blue.svg)](https://reactjs.org/)
[![TypeScript](https://img.shields.io/badge/TypeScript-5.9-blue.svg)](https://www.typescriptlang.org/)

## Overview

**Stoom** is a comprehensive, enterprise-grade online gaming platform that combines the best of both worlds: a **modular monolith** for the core platform with **microservice architecture** for games and analytics. The platform features dynamic game discovery, real-time multiplayer lobbies, AI-powered assistance, social features, achievements, cosmetics marketplace, and advanced analytics.

### Key Highlights

- **5 developers** working collaboratively for **8 weeks**
- **Hybrid Architecture**: Modulith platform + Microservice games
- **3 Integrated Games**: Custom games + third-party integration via ACL
- **AI-Powered**: Chatbot recommendations + AI game opponents
- **Enterprise Analytics**: ELK stack for real-time monitoring
- **Production-Ready**: OAuth2, Keycloak, distributed messaging, CI/CD
- **Payment Integration**: Stripe checkout with webhook handling
- **Dynamic Discovery**: Games self-register to the platform
- **Domain Driven Design**: Platform and games fully built with DDD

## Architecture

### Hybrid Architecture Design

```
┌─────────────────────────────────────────────────────────────────┐
│                    STOOM PLATFORM (Modulith)                    │
│    ┌───────────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐     │
│    │ Communication │ │   Game   │ │  Lobby   │ │   User   │     │
│    │     Module    │ │  Module  │ │  Module  │ │  Module  │     │
│    └───────────────┘ └──────────┘ └──────────┘ └──────────┘     │
└─────────────────────────────────────────────────────────────────┘
                                ▼
                        RabbitMQ Event Bus
                                ▼
┌─────────────┐  ┌─────────────┐  ┌─────────────┐  ┌───────────┐
│ Tic-Tac-Toe │  │ Blitz Chess │  │  KDG Chess  │  │    ELK    │
│   Service   │  │   Service   │  │     ACL     │  │ Analytics │
└─────────────┘  └─────────────┘  └─────────────┘  └───────────┘
```

### Why Modulith + Microservices?

- **Platform as Modulith**: Tight cohesion for core features (users, payments, social)
- **Games as Microservices**: Independent deployment, scaling, and technology choices
- **Dynamic Discovery**: Games register themselves via service registry pattern
- **Event-Driven**: Loose coupling through domain events and RabbitMQ

---

## Core Features

### User Management
- **Authentication & Authorization**: OAuth2/OIDC via Keycloak
- **User Profiles**: Customizable profiles with avatars and preferences
- **Social Features**: Friend system, friend requests, online status
- **Notification System**: Real-time notifications with email integration (SendGrid)

### Gaming Platform
- **Game Store**: Browse, search, and purchase games
- **Dynamic Game Registry**: Games auto-register with the platform
- **Game Library**: Personal collection with play history
- **Achievements**: Cross-game achievement tracking
- **Leaderboards**: Competitive rankings per game
- **Match History**: Comprehensive gameplay statistics

### Lobby & Matchmaking
- **Real-time Lobbies**: WebSocket-based multiplayer lobbies
- **Smart Merging**: Greedy algorithm for optimal lobby merging
- **AI Opponents**: Configurable AI bots with difficulty levels
- **Friend Invitations**: Invite friends to private lobbies
- **Ready-Check System**: Synchronized game start mechanism

### Communication
- **Real-time Chat**: Group and direct messaging with WebSocket
- **AI Chatbot**: RAG-based game recommendations using Ollama
- **Conversation Management**: Persistent chat history
- **Participant Management**: Add/remove users dynamically

### Cosmetics & Economy
- **Virtual Currency**: Token-based economy system
- **Cosmetic Store**: Avatars, badges, and visual customizations
- **Inventory Management**: Track owned and equipped items
- **Payment Gateway**: Stripe integration for real purchases

### Analytics & Monitoring
- **ELK Stack**: Elasticsearch, Logstash, Kibana for log aggregation
- **Game Analytics**: Player behavior and performance tracking
- **Business Metrics**: Revenue, user engagement, game popularity
- **Real-time Dashboards**: Kibana visualizations

---

## 🗂️ Project Structure

```
stoom/
├── platform/                          # Core Platform (Modulith)
│   ├── backend/                       # Spring Boot 3.5 + Kotlin DSL
│   │   ├── communication/             # Chat & AI Chatbot modules
│   │   ├── game/                      # Game registry, library, orders
│   │   ├── lobby/                     # Multiplayer lobby system
│   │   ├── user/                      # User, friends, cosmetics, notifications
│   │   └── common/                    # Shared infrastructure
│   ├── frontend/                      # React 19 + TypeScript + Vite
│   │   ├── components/                # Reusable UI components
│   │   ├── pages/                     # Route pages
│   │   ├── services/                  # API clients
│   │   └── context/                   # Global state management
│   └── integration-events/            # Shared event contracts (Maven package)
│
├── chess/                             # Blitz Chess Game (Microservice)
│   ├── backend/                       # Spring Boot game service
│   └── frontend/                      # React game UI
│
├── tictactoe/                         # Tic-Tac-Toe Game (Microservice)
│   ├── backend/                       # Spring Boot game service
│   └── frontend/                      # React game UI
│
├── anti-corruption-layer/             # KDG Chess ACL (Third-party integration)
│   └── src/                           # Spring Boot adapter service
│
├── data-analytics/                    # ELK Stack Analytics
│   ├── elasticsearch/                 # Search & analytics engine
│   ├── logstash/                      # Log processing pipelines
│   ├── kibana/                        # Visualization dashboards
│   └── generate_test_data.py          # Analytics test data generator
│
└── project-config/                    # Docker Compose orchestration
    ├── compose.yaml                   # Infrastructure (Postgres, RabbitMQ, Keycloak, Redis, Nginx)
    ├── platform.yaml                  # Platform backend + frontend
    ├── ai.yaml                        # AI services (Ollama, chatbot, AI player)
    ├── analytics.yaml                 # ELK stack
    ├── chess.yaml                     # Blitz Chess game
    ├── tictactoe.yaml                 # Tic-Tac-Toe game
    └── kdg-chess.yaml                 # Third-party chess ACL
```

---

## Technology Stack

### Backend
| Technology | Usage |
|------------|-------|
| **Java 21** | Main programming language |
| **Spring Boot 3.5** | Application framework |
| **Spring Modulith 1.4** | Modular monolith architecture |
| **Spring Cloud 2025.0** | Distributed systems patterns |
| **Spring Security** | OAuth2 resource server |
| **Spring Data JPA** | Data persistence |
| **Spring AMQP** | RabbitMQ integration |
| **Spring WebSocket** | Real-time communication |
| **PostgreSQL 17** | Relational database |
| **Redis 8** | Caching & pub/sub |
| **RabbitMQ 3.13** | Message broker |
| **Keycloak 26** | Identity & access management |
| **Gradle (Kotlin DSL)** | Build automation |
| **OpenFeign** | Declarative HTTP clients |
| **Resilience4j** | HTTP retries & circuit breakers |
| **Stripe API** | Payment processing |

### Frontend
| Technology | Usage |
|------------|-------|
| **React 19** | UI framework |
| **TypeScript 5.9** | Type safety |
| **Vite 7** | Build tool & dev server |
| **TanStack Query** | Server state management |
| **Axios** | HTTP client |
| **STOMP over WebSocket** | Real-time messaging |
| **Keycloak JS** | Authentication |
| **Radix UI** | Accessible components |
| **Tailwind CSS 4** | Styling |
| **React Hook Form** | Form validation |
| **Motion** | Animations |

### AI & Analytics
| Technology | Usage |
|------------|-------|
| **Python 3.x** | AI services & scripting |
| **Ollama** | LLM inference (gpt-oss:20b) |
| **pgvector** | Vector embeddings storage |
| **Elasticsearch** | Full-text search & analytics |
| **Logstash** | Log aggregation & ETL |
| **Kibana** | Data visualization |

### Infrastructure
| Technology | Usage |
|------------|-------|
| **Docker** | Containerization |
| **Docker Compose** | Multi-container orchestration |
| **Nginx** | Reverse proxy & gateway |
| **GitLab CI/CD** | Automated pipelines |
| **Google Cloud Storage** | File storage |
| **SendGrid** | Email delivery |

---

## Getting Started

### Prerequisites
- Docker & Docker Compose
- GitLab access token for Maven packages
- Google Cloud credentials (`gcp-credentials.json`)
- Stripe API keys
- Ollama API key
- SendGrid API key

### Environment Setup

Create a `.env` file in `project-config/`:

```bash
# Database
DB_HOST=postgres
DB_PORT=5432
DB_USER=user
DB_PASS=password

# RabbitMQ
RABBIT_HOST=rabbitmq
RABBIT_PORT=5672
RABBIT_USER=user
RABBIT_PASS=password

# Redis
REDIS_HOST=redis
REDIS_PORT=6379

# Keycloak
JWK_SET_URI=http://keycloak:8180/auth/realms/stoom/protocol/openid-connect/certs
TOKEN_URI=http://keycloak:8180/auth/realms/stoom/protocol/openid-connect/token

# OAuth2 Client Secrets (configure in Keycloak)
PLATFORM_CLIENT_SECRET=<secret>
CHESS_CLIENT_SECRET=<secret>
TICTACTOE_CLIENT_SECRET=<secret>
KDG_CHESS_ACL_CLIENT_SECRET=<secret>

# Email
SENDER_EMAIL=<your-email>
SENDGRID_API_KEY=<key>

# Stripe
STRIPE_SECRET_KEY=<key>
STRIPE_WEBHOOK_SECRET=<secret>  # Generated after first run

# AI Services
OLLAMA_API_KEY=<key>
OLLAMA_BASE_URL=http://ollama:11434
CHAT_MODEL=gpt-oss:20b-cloud
EMBEDDING_MODEL=bge-m3

# AI Database
POSTGRES_USER=postgres
POSTGRES_PASSWORD=supDnQL7Gd1bMr2U5z4S85wV
POSTGRES_DB=production
POSTGRES_HOST=ai-postgres

# CORS
ALLOWED_ORIGINS=http://localhost:8000
```

### Launch Sequence

**Navigate to project-config directory:**
```bash
cd project-config
```

**1. Infrastructure (Required)**
```bash
docker compose -f compose.yaml up -d
```
Wait for services to stabilize, then copy the Stripe webhook secret from logs:
```bash
docker logs stripe-cli
# Add STRIPE_WEBHOOK_SECRET to .env
```

**2. AI Services (Optional)**
```bash
docker compose -f ai.yaml up -d
# Follow the Ollama signin URL in container logs
```

**3. Platform (Required)**
```bash
docker compose -f platform.yaml up -d
```

**4. Analytics (Optional)**
```bash
docker compose -f analytics.yaml up -d
```

**5. Games (Optional)**
```bash
docker compose -f tictactoe.yaml up -d
docker compose -f chess.yaml up -d
docker compose -f kdg-chess.yaml up -d  # ACL for third-party game
```

### Access Points

| Service | URL |
|---------|-----|
| **Platform** | http://localhost:80 |
| **Keycloak Admin** | http://localhost:80/auth (admin/admin) |
| **RabbitMQ Management** | http://localhost:15672 (user/password) |
| **Kibana Dashboard** | http://localhost:5601 |
| **Platform API** | http://localhost:80/api |

---

## Key Technical Patterns

### Domain-Driven Design (DDD)
- **Bounded Contexts**: Each module represents a bounded context
- **Aggregates**: Strong consistency boundaries (User, Game, Lobby, Order)
- **Domain Events**: Cross-module communication via events
- **Repository Pattern**: Abstraction over data access
- **Value Objects**: Email, Money, UserId, GameId

### Event-Driven Architecture
- **Module Events**: Intra-platform communication (Spring Modulith)
- **Integration Events**: Platform ↔ Games via RabbitMQ
- **Event Sourcing**: Match history and analytics events
- **CQRS**: Separate read models for leaderboards and player projections

### Microservice Patterns
- **Service Registry**: Games register themselves dynamically
- **API Gateway**: Nginx reverse proxy for unified entry point
- **Circuit Breaker**: Resilient external service calls
- **Health Checks**: Scheduled health monitoring for game services
- **Anti-Corruption Layer**: Adapter for third-party chess game

### Real-time Communication
- **WebSocket (STOMP)**: Chat, lobby updates, notifications
- **Redis Pub/Sub**: WebSocket horizontal scaling
- **Server-Sent Events**: Live game state updates

### Security & Authentication
- **OAuth2 Resource Server**: JWT validation
- **Keycloak Integration**: Centralized identity management
- **Role-Based Access Control**: Platform admin, user roles
- **Rate Limiting**: API endpoint protection

### Data Management
- **PostgreSQL**: Primary ACID-compliant storage
- **Redis**: Session cache, WebSocket pub/sub, idempotency
- **Google Cloud Storage**: User-generated content (avatars, game assets)
- **pgvector**: AI embedding storage for RAG

### Testing Strategy
- **Unit Tests**: Domain logic and services
- **Integration Tests**: Repository, WebSocket, REST endpoints
- **Test Containers**: Isolated database and RabbitMQ for tests
- **Test Security Config**: Mock authentication for testing

---

## Platform Modules

### User Module
- **Profile Management**: CRUD operations with Keycloak sync
- **Friend System**: Requests, approvals, online status
- **Cosmetics**: Virtual items, inventory, equipment
- **Notifications**: Push, email, in-app notifications
- **Favourite Games**: Quick access to preferred games

### Game Module
- **Registry**: Dynamic game discovery and metadata
- **Library**: User's owned games and play history
- **Orders**: Purchase flow with Stripe integration
- **Achievements**: Cross-game progression tracking
- **Health Checks**: Monitor game service availability

### Lobby Module
- **Matchmaking**: Queue-based and invite-based lobbies
- **Player Projections**: Cached player data for performance
- **Lobby Merging**: Combine lobbies for faster matchmaking
- **AI Integration**: Add AI opponents to lobbies
- **Game Tickets**: Generate session tokens for games

### Communication Module
- **Chat**: Real-time group and DM conversations
- **Chatbot**: AI-powered game recommendations (RAG with Ollama)
- **Message History**: Persistent conversation storage
- **WebSocket Events**: Live message delivery

---

## Game Services

### Blitz Chess
- **Backend**: Spring Boot with custom chess engine
- **Frontend**: Interactive chessboard UI
- **Features**: Timed matches, move validation, AI opponents, Elo system ...

### Tic-Tac-Toe
- **Backend**: Spring Boot with game logic
- **Frontend**: Interactive grid UI
- **Features**: 2-player matches, AI opponents

### KDG Chess (ACL)
- **Purpose**: Integrate third-party chess game
- **Pattern**: Anti-Corruption Layer translates protocols
- **Benefits**: Preserves platform domain model
- **Backend**: Adapter service in Spring Boot

---

## Analytics & Monitoring

### ELK Stack
- **Elasticsearch**: Stores logs and game events
- **Logstash**: Processes and enriches log data
- **Kibana**: Visualizes metrics and trends

### Tracked Metrics
- User engagement (DAU, MAU, retention)
- Game popularity and session duration
- Revenue and conversion rates
- Achievement completion rates

## Team & Timeline

**Team Size**: 5 developers  
**Duration**: 8 weeks (November - December 2025)  
**Methodology**: Agile & SCRUM

## License

This project was created as part of an academic program. All rights reserved.

## Acknowledgments

Developed as part of the Integration Project (Year 3) at Karel de Grote Hogeschool.

**Tech Stack Inspiration**: Steam, Discord, Epic Games Store  
**Special Thanks**: Teaching staff and project mentors

---

<div align="center">
  <strong>Built with ❤️ by Team 12</strong>
</div>
