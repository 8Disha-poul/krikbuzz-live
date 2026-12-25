# Krikbuzz Live
A real-time cricket match centre with an always-running demo match.

**Live:** https://krikbuzz-live-kne7.onrender.com/

## Setup
Needs Java 21, Node 22 and PostgreSQL.
1. Create a database named `krikbuzz`.
2. Set the variables in `.env.example` as environment variables (in STS: Run Configurations, Environment).
3. Run `BackendApplication` in `backend`.
4. In `frontend`, run `npm install` and `npm run dev`, then open http://localhost:5173.

## Test logins
| Role | Email              | Password                 |
|------|--------------------|--------------------------|
| Fan  | fan@test.com       | fan12345                 |
| Admin| admin@krikbuzz.com | admin#1234               |

## Feature status
| Feature                          | Status   |
|----------------------------------|----------|
| M1 Auth and roles                | Done     |
| M2 Live feed and scoreboard      | Done     |
| M3 WebSocket with catch-up       | Done     |
| M4 Predictions and leaderboard   | Done     |
| M5 Chat, rate limit, moderation  | Done     |
| M6 AI commentary and Ask         | Done     |
| M7 Responsive UI and states      | Basic    |
| G1 Redis scaling                 | Not done |
| G2 Innings summary               | Not done |

## AI usage log
| Date     | Tool  | Used for                                                  |
|----------|-------|-----------------------------------------------------------|
| 22–25 Dec| Claude| Planning, code generation, debugging, deployment and      |
|          |       | documentation help                                        |
|In the app| Gemini| Commentary, Ask the match, chat moderation                |