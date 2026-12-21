# Krikbuzz Live

A beginner-friendly real-time cricket match centre built with Spring Boot 3, Java 17, JPA, JWT, MySQL, WebSockets, and React/Vite.

## Features
- Always-live `demo` match: India vs Australia
- Automatic delivery simulator every 2.5 seconds
- Live score, commentary, predictions, leaderboard, fan chat, and Ask the Match AI
- BCrypt passwords and JWT authentication
- ADMIN-only simulation endpoint
- Gemini commentary, Q&A, and moderation with rule-based fallbacks
- Native WebSocket replay for missed delivery events

## Project structure
```text
backend/   Spring Boot API
frontend/  React/Vite dashboard
docker-compose.yml
.devcontainer/devcontainer.json
.env.example
```

## Prerequisites
- Java 17+
- Maven
- Node.js 20+
- Docker (for MySQL and Compose)

## GitHub Codespaces
Open this repository in Codespaces. The dev container forwards ports 5173, 8080, and 3306. Start the services:

```bash
cd krikbuzz-live
docker compose up -d mysql
cd backend && mvn spring-boot:run
```

In another terminal:
```bash
cd krikbuzz-live/frontend
npm install
npm run dev
```

The frontend is available on forwarded port 5173 and the API on forwarded port 8080.

## Environment variables
Copy `.env.example` to `.env`. The backend automatically creates the demo match and admin account.

| Variable | Purpose |
|---|---|
| `JWT_SECRET` | Long random JWT signing secret |
| `GEMINI_API_KEY` | Optional Google Gemini API key |
| `ADMIN_EMAIL` | Initial/admin account email |
| `ADMIN_PASSWORD` | Initial/admin account password |
| `VITE_API_BASE_URL` | Frontend API origin |

The application never exposes the JWT secret or Gemini key to React.

## MySQL
Docker Compose starts MySQL 8 on port 3306 with database `krikbuzz`, user `krikbuzz`, and password `krikbuzz`. The backend default is an H2 development database. To use MySQL, set `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, and `DB_DRIVER` and run Docker Compose.

## API
| Method | Endpoint | Auth |
|---|---|---|
| GET | `/api/health` | Public |
| POST | `/api/auth/signup` | Public |
| POST | `/api/auth/login` | Public |
| GET | `/api/matches` | Public |
| GET | `/api/matches/{id}` | Public |
| GET | `/api/matches/{id}/balls?since=0` | Public |
| POST | `/api/matches/{id}/predictions` | JWT |
| GET | `/api/matches/{id}/leaderboard` | Public |
| POST | `/api/matches/{id}/chat` | JWT |
| GET | `/api/matches/{id}/chat` | JWT |
| POST | `/api/matches/{id}/ask` | JWT |
| POST | `/api/matches/{id}/simulate` | ADMIN |

Signup:
```bash
curl -X POST http://localhost:8080/api/auth/signup \
  -H 'Content-Type: application/json' \
  -d '{"email":"fan@example.com","password":"password123","name":"Rahul"}'
```

Chat:
```bash
curl -X POST http://localhost:8080/api/matches/demo/chat \
  -H 'Authorization: Bearer JWT_TOKEN' \
  -H 'Content-Type: application/json' \
  -d '{"text":"What a great shot!"}'
```

Prediction:
```bash
curl -X POST http://localhost:8080/api/matches/demo/predictions \
  -H 'Authorization: Bearer JWT_TOKEN' \
  -H 'Content-Type: application/json' \
  -d '{"innings":1,"over":1,"bucket":"6-10"}'
```

## WebSocket
Connect to:

```text
ws://localhost:8080/ws?matchId=demo&since=0
```

Provide `since` as the last sequence received. The server first replayed deliveries with a larger sequence and then sends live balls and chat JSON.

```json
{"type":"ball","seq":1,"matchId":"demo","over":1,"ball":1,"runs":4,"wicket":false,"commentary":"Beautifully timed!"}
```

## Simulator
The `@Scheduled` simulator runs every 2.5 seconds. It generates sequences in a transaction, handles legal-ball and extra-ball rules, updates the match scoreboard, saves each ball, broadcasts it first, and generates improved Gemini commentary asynchronously where configured.

## Gemini
Set `GEMINI_API_KEY` to enable natural commentary, match answers, and AI moderation. Without a key, the application uses deterministic cricket commentary and safe local moderation.

## Testing
```bash
cd krikbuzz-live/backend
mvn test
cd ../frontend
npm run build
```

## Common errors
- **Port already in use:** stop the old process or change the port environment variable.
- **Database connection refused:** wait for MySQL health before starting the backend.
- **401/403:** include `Authorization: Bearer <token>` or use an ADMIN account.
- **WebSocket does not connect:** verify `VITE_API_BASE_URL` is a reachable HTTP origin and use its `ws://` or `wss://` equivalent.
