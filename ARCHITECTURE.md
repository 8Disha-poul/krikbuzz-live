# Architecture

## Diagram
```mermaid
flowchart LR
  UI[React app] -->|REST| API[Spring Boot]
  API -->|WebSocket| UI
  SIM[Simulator] --> API
  API --> DB[(PostgreSQL)]
  API --> AI[Gemini]
```
One Spring Boot app serves React, REST and WebSocket. It runs on Render with PostgreSQL on Aiven.

## Data model
| Table      | Holds                                         |
|------------|-----------------------------------------------|
| users      | email, name, password hash, role              |
| auth_token | login token and its user                      |
| matches    | match id and teams                            |
| ball       | seq, over, players, result, score, commentary |
| prediction | user, over, bucket, points                    |
|chat_message| name and text                                 |

## How it works
- Each ball is saved with an increasing `seq`, then sent to all fans. A reconnecting fan sends the last `seq` and gets the missed balls first.
- Only the next over can be predicted. Scoring is 10 for the right bucket and 3 for a neighbouring one.
- Commentary is added later in batches, so it never delays a ball.
- For Ask, Java calculates the stats and rejects AI answers containing numbers not in them.

## Trade-offs
- One server only, with rate limits and connections held in memory.
- Fans are sent to one at a time, so a slow connection can delay others.
- Login tokens do not expire.
- Only the latest 20,000 balls are kept.
- If Gemini is unavailable, commentary uses templates and moderation uses a word list.
- With nobody connected, commentary uses templates to save AI quota.
- Moderation can miss some insults.