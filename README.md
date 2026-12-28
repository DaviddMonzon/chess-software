# chess-software

A web application to play chess between two people: one creates a room, the other joins it from the list of waiting rooms, and both play the game in their browsers with every FIDE rule checked by the server. Each game is stored move by move, so it can be reviewed afterwards, downloaded as PGN or opened in Lichess, and its result changes the Elo rating of both players.

It is made of **five microservices** and **one web application**, all in Java 27, with a PostgreSQL database per service. Final project of *Ingeniería del Software II* (ULPGC).

![A game in progress: the board with the legal moves of the selected knight and the scoresheet in algebraic notation](documents/screenshots/match.png)

## Contents

- [Quick start](#quick-start)
- [The application](#the-application)
- [Architecture](#architecture)
- [Domain](#domain)
- [HTTP contract](#http-contract)
- [Configuration](#configuration)
- [Dependencies](#dependencies)
- [Persistence and traceability](#persistence-and-traceability)
- [Own contribution: algebraic notation, PGN and Lichess](#own-contribution-algebraic-notation-pgn-and-lichess)
- [Verification](#verification)
- [How it was built](#how-it-was-built)
- [Known limits](#known-limits)
- [Design decisions](#design-decisions)
- [Credits](#credits)

## Quick start

Only Git and Docker (with Docker Compose) are needed. Java and Maven are not: the images compile the code.

```bash
git clone https://github.com/DaviddMonzon/chess-software.git
cd chess-software
cp .env.example .env
docker compose up --build -d
```

The first build downloads the base images and the dependencies, so it takes a few minutes. Then open **http://localhost**.

To play against yourself, open a second browser, or a private window of the same one, and create a second account there: the session is kept in a cookie, so each window is a different player.

| To | Command |
|---|---|
| Stop, keeping the data | `docker compose down` |
| Stop and delete all the data | `docker compose down -v` |
| Follow the log of a service | `docker compose logs -f match-service` |

To compile and run without Docker, see [Running without Docker](#running-without-docker).

## The application

The interface is in Spanish, the language of its users. The pictures were taken on 28 December 2026 with four invented players.

### Account

Creating an account asks for the nickname, the e-mail, a password of 15 to 64 characters, the personal data and the level of the player, which sets the initial rating. Signing in accepts the nickname or the e-mail.

| Sign in | Create an account |
|---|---|
| ![Sign-in form](documents/screenshots/log-in.png) | ![Sign-up form with the four levels](documents/screenshots/sign-up.png) |

### Rooms

**Salas** lists the rooms that are waiting for an opponent, with the rating of whoever created them. On the right, the player sees their own rating and their last games.

![List of waiting rooms](documents/screenshots/rooms.png)

**Crear sala** opens a room, and its creator plays with white. The room waits until somebody joins, and can be cancelled meanwhile:

![A new room waiting for an opponent](documents/screenshots/waiting-for-opponent.png)

### The game

The first picture of this page is the board during a game. Clicking a piece shows its legal moves, which come from the server; the last move is highlighted; the scoresheet on the right is written in algebraic notation. Each player sees the board from their side, and the page asks the server for news every second.

| Promotion | Resignation |
|---|---|
| ![Choosing the piece of a promotion](documents/screenshots/promotion.png) | ![Confirmation before resigning](documents/screenshots/resign.png) |

When the game ends, by checkmate, stalemate, any other draw or resignation, both players see the result and how their rating has changed:

![End of the game with the change of rating](documents/screenshots/game-over.png)

### History and replay

The profile lists every game of the player, finished or not. A finished game can be replayed move by move with the arrows or the keyboard, downloaded as PGN or opened in Lichess:

![Profile with the history of games](documents/screenshots/profile.png)

![Replay of a finished game at move 3](documents/screenshots/replay.png)

### Ranking and players

| Ranking | Profile of another player |
|---|---|
| ![Ranking by rating](documents/screenshots/ranking.png) | ![Public profile of another player](documents/screenshots/other-player.png) |

### Account settings

| Edit the profile | Change the e-mail | Close the account |
|---|---|---|
| ![Form to edit the profile](documents/screenshots/edit-profile.png) | ![Form to change the e-mail](documents/screenshots/change-email.png) | ![Confirmation to close the account](documents/screenshots/close-account.png) |

## Architecture

### Systems

```mermaid
flowchart TB
    browser([Browser<br/>HTML + board.js + match.js])
    browser -->|HTTP: pages, forms and JSON| web[web-app<br/>:8085, published on :80]
    web -->|HTTP + JSON| match & user & authentication & player & game
    web -.->|POST /api/import| lichess([lichess.org])
    subgraph backend [Backend]
        match[match-service<br/>:8081]
        user[user-service<br/>:8082]
        game[game-service<br/>:8080]
        authentication[authentication-service<br/>:8083]
        player[player-service<br/>:8084]
        match --> game & authentication & player
        user --> authentication & player
    end
    subgraph postgres [PostgreSQL 18]
        direction LR
        games[(games)]
        matches[(matches)]
        users[(users)]
        accounts[(authentication)]
        players[(players)]
    end
    game --- games
    match --- matches
    user --- users
    authentication --- accounts
    player --- players
```

| Module | Responsibility | Database |
|---|---|---|
| `game-service` | The rules of chess: legal moves, check, end of the game, notation and PGN | `games` |
| `match-service` | Rooms: who plays with which colour, whose turn it is, results and history | `matches` |
| `user-service` | Profiles: name, birth date, gender and photo | `users` |
| `authentication-service` | Accounts, passwords and sessions | `authentication` |
| `player-service` | Ratings, statistics and ranking | `players` |
| `web-app` | The web interface. It only talks to the services over HTTP | None |

The arrows between services are HTTP requests, and none of them forms a cycle. `game-service`, `authentication-service` and `player-service` call nobody. No module reads the database of another: each service has its own database and its own PostgreSQL user, and can only see its own data. The web application never touches a database.

Two kinds of credential travel between modules:

- **Session token.** `authentication-service` gives it when someone signs in, and the browser keeps it in an HttpOnly cookie that only `web-app` reads. Every action of a player carries it as `Authorization: Bearer <token>`, and `match-service` and `user-service` ask `authentication-service` whose it is. A player cannot pretend to be another one by changing a field of the request.
- **Service key.** The routes that only other services may call (create a game, move a piece, record a result…) need the header `Service-Key`. This way, nobody can move a piece directly in `game-service` and skip the turn check of `match-service`.

### Inside each module

Every module, backend or frontend, follows the same hexagonal structure. Dependencies point inwards: `infrastructure` knows `architecture`, never the other way round, and nothing in `architecture` imports Javalin, Gson or JDBC.

```text
backend/game-service/src/main/java/software/ulpgc/chess/gameservice/
├── architecture/
│   ├── model/         Board, Square, Piece, Move, Position, Game…      what a game is
│   │   └── notation/  AlgebraicMove, Scoresheet
│   ├── domain/        MoveValidator, PawnRule, CastlingRule, LegalMoves…  the rules of chess
│   │   └── notation/  AlgebraicMoveFormatter, Disambiguation…
│   ├── ports/         GameStore                                          what the use cases need
│   └── usecases/      CreateGameUseCase, MakeMoveUseCase…                one class per operation
└── infrastructure/
    ├── adapters/
    │   ├── dtos/         JSON formats
    │   ├── endpoints/    one Javalin handler per route
    │   ├── persistence/  PostgresGameStore
    │   └── pgn/          PgnScoresheetSerializer and its sections
    ├── ErrorResponses.java   exceptions to HTTP status codes
    ├── Settings.java         environment variables
    └── Main.java             connects the pieces
```

`domain` only exists where there are rules: in `game-service` (chess) and `player-service` (Elo). The other services have `model`, `ports` and `usecases`. Those that call other services have `adapters/gateways` with their HTTP clients.

| Module | Use cases | Ports, and the adapters that implement them |
|---|---|---|
| `game-service` | Create a game, make a move, resign, retrieve the game, its positions and its scoresheet | `GameStore` → `PostgresGameStore` |
| `match-service` | Create a room, join it, make a move, resign, retrieve a room, the waiting rooms, the history and the scoresheet | `MatchStore` → `PostgresMatchStore`; `GameGateway`, `PlayerGateway`, `AuthenticationGateway` → `Http…Gateway` |
| `user-service` | Register, retrieve, update and delete a profile | `UserStore` → `PostgresUserStore`; `PlayerGateway`, `AuthenticationGateway` → `Http…Gateway` |
| `authentication-service` | Create an account, sign in and out, retrieve a session, change the password or the e-mail, close the account | `AccountStore`, `SessionStore` → `Postgres…Store`; `PasswordHasher` → `Pbkdf2PasswordHasher` |
| `player-service` | Create a player, record a result, retrieve a player and the ranking | `PlayerStore` → `PostgresPlayerStore` |

### The frontend

`web-app` has the same layers. The pages are generated on the server with JMustache, and the only JavaScript draws the board, asks for news every second and sends the moves.

```text
frontend/web-app/src/main/java/software/ulpgc/chess/webapp/
├── architecture/
│   ├── model/      Match, Game, Move, Room, Player, Session…
│   ├── ports/      MatchGateway, GameGateway, UserGateway, AuthenticationGateway, PlayerGateway, LichessGateway
│   └── usecases/   CreateRoomUseCase, JoinMatchUseCase, MakeMoveUseCase, ResignMatchUseCase… (23)
└── infrastructure/
    ├── adapters/
    │   ├── endpoints/  input adapters: one handler per route of the browser
    │   ├── pages/      what each page shows, in Spanish
    │   └── gateways/   output adapters: HttpMatchGateway, HttpGameGateway… over ServiceClient
    ├── Gateways.java, Routes.java, ErrorPages.java, Settings.java
    └── Main.java
```

| Part asked for by the assignment | Where it is |
|---|---|
| UI as input adapter | `adapters/endpoints`, `adapters/pages`, the templates in `resources/templates` and `board.js`, `match.js` |
| Interaction use cases | `architecture/usecases`. Every action of the user goes through one; only `SignedIn` reads the session directly, as a decorator of the routes that need it |
| Service port | The six interfaces in `architecture/ports` |
| Communication adapter | `adapters/gateways`: the `Http…Gateway` classes are the only ones that know there is HTTP behind the ports |

**The communication can be replaced.** The use cases receive the ports in their constructor, so the tests use `FakeBackend`, `FakeMatchGateway` and `FakeAuthenticationGateway` instead of the HTTP adapters, without touching a use case. The same is done in the backend with `InMemoryGameStore`, `FakeGameGateway`, `FakePlayerGateway`, `FakePasswordHasher` and the other doubles in `src/test`.

### The way of a move

What happens when the player with white drops a piece on a square:

```mermaid
sequenceDiagram
    actor Ana
    participant js as match.js
    participant web as web-app
    participant match as match-service
    participant auth as authentication-service
    participant game as game-service
    participant player as player-service
    Ana->>js: Drags the knight from g1 to f3
    js->>web: POST /matches/{id}/moves {"from":"g1","to":"f3"}
    web->>match: POST /v1/matches/{id}/moves with the session token
    match->>auth: GET /v1/sessions/current
    auth-->>match: {"nickname":"ana"}
    match->>game: GET /v1/games/{gameId}
    game-->>match: Whose turn it is, and the status
    match->>match: Is ana a player of this room, with white, and is it her turn?
    match->>game: POST /v1/games/{gameId}/moves with the Service-Key
    game->>game: Is the move legal? Store it and calculate the status
    game-->>match: {"status":"Ongoing"}
    opt The move ended the game
        match->>player: POST /v1/results with the Service-Key
        player->>player: New Elo of both players
    end
    match-->>web: {"status":"Ongoing"}
    web-->>js: 204
    js->>web: GET /matches/{id}/state every second, from both browsers
```

The steps that matter, by class:

| Step | Class | Layer |
|---|---|---|
| Read the move sent by the browser | `MoveEndPoint` (web-app) | Input adapter |
| Send it to the backend | `MakeMoveUseCase` → `MatchGateway` → `HttpMatchGateway` (web-app) | Use case, port, output adapter |
| Find out who is moving | `AuthenticatedEndPoint` → `AuthenticationGateway` (match-service) | Adapter and port |
| One move at a time in each room | `MatchLocks` | Use case |
| Check the room, the player and the turn | `MakeMoveUseCase`, `Match` (match-service) | Use case and model |
| Check the move against the rules | `MoveValidator` and its `Rule`s (game-service) | Domain |
| Calculate check, checkmate or draw | `GameProgress`, `GameStatusDetector` | Domain |
| Store the move | `GameStore` → `PostgresGameStore` | Port and adapter |
| Record the result and the new ratings | `MatchCompletion` → `PlayerGateway`; `RecordResultUseCase`, `RatedGame` (player-service) | Use case and domain |
| Turn an exception into 400, 401, 403, 404, 409 or 503 | `ErrorResponses` | Infrastructure |

## Domain

### Chess rules

**All the rules of FIDE that do not need a claim or a clock are checked by the server.** The frontend does not validate anything: it draws the legal moves that `GET /v1/games/{id}` returns.

| Rule | Class |
|---|---|
| Movement of each piece, and that nothing blocks the way | `PawnRule`, `KnightRule`, `BishopRule`, `RookRule`, `QueenRule`, `KingRule`, chosen by `MovingPieceRule` |
| Turn, and no capturing a piece of your own colour | `TurnRule`, `CaptureRule` |
| Double step of the pawn and capture *en passant* | `PawnRule`, with the square kept in `State` |
| Castling: king and rook not moved, nothing in between, the king not in check and not crossing an attacked square | `CastlingRule`, with the rights kept in `State` |
| Promotion: required on the last rank, only to queen, rook, bishop or knight of the same colour | `PromotionRule` |
| No move may leave your own king in check | `KingSafetyRule`, with `AttackDetector` |
| Check, checkmate and stalemate | `GameStatusDetector`, `LegalMoves` |
| Insufficient material: king against king, king and a minor piece against king, and only bishops on squares of the same colour | `InsufficientMaterial` |
| Automatic draws by fivefold repetition (art. 9.6.1) and 75 moves (art. 9.6.2) | `FivefoldRepetition`, `SeventyFiveMoveRule` |
| Resignation | `Game.resignedBy`, `ResignGameUseCase` |

`MoveValidator` accepts a move only if every rule of a list accepts it (`allMatch`). A new rule is a new class in that list; the others are not touched.

The rules are checked with **perft**, the usual test of chess engines: it counts every sequence of legal moves up to a depth and compares the total with published values. `PerftTest` gives 20, 400 and 8,902 from the initial position, and the expected numbers for Kiwipete and positions 3, 4 and 5 of the [Chess Programming Wiki](https://www.chessprogramming.org/Perft_Results), which test castling, *en passant*, promotion and pins.

**Not implemented:** draws that need a claim (threefold repetition and 50 moves), offering and accepting a draw, and the clock. See [Known limits](#known-limits).

### Rooms: how two players meet

The mechanism is a **list of waiting rooms**.

1. A player creates a room. `match-service` asks `game-service` for a new game, and the room waits with its creator as white.
2. The room appears in the list of every other player, with the rating of its creator.
3. Another player joins and plays with black. From then on the room is full.
4. Both browsers ask for the state of the room every second and show the move of the opponent as soon as it arrives.
5. The room ends with the game. If it ended with a result, `match-service` sends it to `player-service`, which updates the ratings; the history of both players shows it.

Some rules of the room:

- Only its two players can move, and only in their turn. A third person can watch it, but gets 403 if they try to move.
- Nobody can join their own room or a full one.
- Resigning before any move has been played **aborts** the game: it is recorded without a winner and does not change the ratings. That is also how a waiting room is cancelled.
- The result is recorded once: `player-service` rejects a second result for the same room, so a retry cannot count a game twice.

| State of the room | When |
|---|---|
| Waiting | It has white and no black |
| In progress | It has both players and no result |
| Finished | It has a result: `WhiteWins`, `BlackWins`, `Draw` or `Aborted` |

## HTTP contract

JSON in UTF-8 with the field names below. Squares are written as `e4`, pieces as `WhiteQueen`, colours as `White` and `Black`, and times in ISO 8601 UTC. All the routes have the prefix `/v1`.

### Errors

Every error has the same body:

```json
{"error": "Match not found: 7a7bdc2d-94b4-4dad-a61e-a2aa365f9d00"}
```

| Status | Meaning | Examples |
|---|---|---|
| 400 | Incomplete or invalid data, or a move against the rules | `Missing square`, `Invalid square: z9`, `Invalid JSON`, `Illegal move`, `Invalid promotion: Rey`, `Password must be 15 to 64 characters` |
| 401 | No session, an expired one, wrong credentials or a missing service key | `Invalid or expired session`, `Invalid credentials`, `Invalid service key` |
| 403 | A session that may not do that | `Not a player of this match`, `Incorrect password` |
| 404 | It does not exist | `Match not found: …`, `Game not found: …`, `Player not found: …`, `User not found: …` |
| 409 | It contradicts the state of the room or the data already stored | `Not your turn`, `Game is over`, `Match is awaiting opponent`, `Match already has an opponent`, `Cannot join your own match`, `Account already exists: ana` |
| 503 | Another service is down | `Game service unavailable` |

The fixed words that start each message are part of the contract: the web application uses them to decide what to tell the user.

### game-service · 8080

| Method and route | Key | Answer |
|---|---|---|
| `POST /v1/games` | Service | 201 `{"id": "…"}` |
| `GET /v1/games/{id}` | | 200 with the game |
| `GET /v1/games/{id}/positions` | | 200 with every position from the start, to replay it |
| `GET /v1/games/{id}/scoresheet?white=&black=&date=` | Service | 200 with the PGN (`application/x-chess-pgn`) |
| `POST /v1/games/{id}/moves` | Service | 200 `{"status": "Check"}` |
| `POST /v1/games/{id}/resignation` | Service | 200 `{"status": "WhiteResigned"}` |

A move, with `promotion` only when a pawn reaches the last rank:

```json
{"from": "e7", "to": "e8", "promotion": "WhiteQueen"}
```

A game (shortened). `board` maps each occupied square to its piece, and `legalMoves` is empty when the game is over:

```json
{"moves": [{"from": "f2", "to": "f3"}, {"from": "e7", "to": "e5"}, {"from": "g2", "to": "g4"}, {"from": "d8", "to": "h4"}],
 "board": {"e1": "WhiteKing", "h4": "BlackQueen", "…": "…"},
 "turn": "White", "status": "Checkmate", "result": "BlackWins", "legalMoves": []}
```

`status` is one of `Ongoing`, `Check`, `Checkmate`, `Stalemate`, `InsufficientMaterial`, `FivefoldRepetition`, `SeventyFiveMoveRule`, `WhiteResigned`, `BlackResigned`. `result` is `WhiteWins`, `BlackWins`, `Draw` or `Unfinished`. A resignation is `{"color": "White"}`.

### match-service · 8081

| Method and route | Key | Answer |
|---|---|---|
| `POST /v1/matches` | Session | 201 `{"id": "…"}`. The room, with the session's player as white |
| `GET /v1/matches/waiting` | | 200 with the rooms waiting for an opponent, oldest first |
| `GET /v1/matches/{id}` | | 200 with the room |
| `POST /v1/matches/{id}/join` | Session | 204. The session's player becomes black |
| `POST /v1/matches/{id}/moves` | Session | 200 `{"status": "…"}`, with the body of a move |
| `POST /v1/matches/{id}/resignation` | Session | 200 with the finished room |
| `GET /v1/matches?player=` | | 200 with the history of a player, newest first |
| `GET /v1/matches/{id}/scoresheet` | | 200 with the PGN, as a file `match-<id>.pgn` |

```json
{"id": "85bd27f7-491c-49e8-960b-b7b149201fb3", "gameId": "26858a93-e2d4-4a65-8452-6ec3f56cc1ef",
 "white": "ana", "black": "ben", "createdAt": "2026-12-28T20:32:04.242Z", "result": "BlackWins"}
```

`black` is missing while the room waits, and `result` while nobody has won. `result` can be `WhiteWins`, `BlackWins`, `Draw` or `Aborted`.

### user-service · 8082

| Method and route | Key | Answer |
|---|---|---|
| `POST /v1/users` | Session | 201 with the profile. Also creates the player in `player-service` |
| `GET /v1/users/current` | Session | 200 with the whole profile |
| `PUT /v1/users/current` | Session | 200 with the new profile |
| `DELETE /v1/users/current` | Session | 204 |
| `GET /v1/users/{nickname}` | | 200 with the public part: `nickname`, `name`, `photoUrl` |

```json
{"name": "Ana", "birthDate": "2001-04-12", "gender": "Female", "photoUrl": "https://…", "skillLevel": "Intermediate"}
```

The nickname comes from the session, never from the body. `gender` is `Male` or `Female`; `photoUrl` is optional and must start with `http://` or `https://`; `skillLevel` is only read when registering.

### authentication-service · 8083

| Method and route | Key | Answer |
|---|---|---|
| `POST /v1/accounts` | | 201 `{"nickname", "email"}` |
| `POST /v1/sessions` | | 201 `{"token": "…"}`, valid for 24 hours |
| `GET /v1/sessions/current` | Session | 200 `{"nickname": "ana"}` |
| `DELETE /v1/sessions/current` | Session | 204 |
| `PUT /v1/accounts/current/password` | Session | 204. Closes every other session |
| `PUT /v1/accounts/current/email` | Session | 200 `{"nickname", "email"}` |
| `POST /v1/accounts/current/closure` | Session | 204 |

```json
{"nickname": "ana", "email": "ana@example.com", "password": "una-frase-bastante-larga"}
```

```json
{"login": "ana@example.com", "password": "una-frase-bastante-larga"}
```

Changing the password takes `{"currentPassword", "newPassword"}`; changing the e-mail, `{"password", "email"}`; closing the account, `{"password"}`.

The nickname has 3 to 25 letters, digits, `_` or `-`, starts and ends with a letter or a digit, is not only digits and is not `current`. Upper and lower case are the same nickname. The password has 15 to 64 characters and cannot be the nickname, following [NIST SP 800-63B](https://pages.nist.gov/800-63-4/sp800-63b.html), which prefers length to forced symbols.

### player-service · 8084

| Method and route | Key | Answer |
|---|---|---|
| `POST /v1/players` | Service | 201 with the player |
| `GET /v1/players` | | 200 with the ranking: the first 100 players with at least one game, by rating |
| `GET /v1/players/{nickname}` | | 200 with the player |
| `POST /v1/results` | Service | 200 with both players updated. 409 if that room already has a result |

```json
{"nickname": "ana", "rating": 1164, "peakRating": 1200, "wins": 0, "draws": 0, "losses": 1, "gamesPlayed": 1}
```

```json
{"matchId": "85bd27f7-491c-49e8-960b-b7b149201fb3", "white": "ana", "black": "ben", "result": "BlackWins"}
```

The initial rating depends on the level: 400 (`NewToChess`), 800 (`Beginner`), 1200 (`Intermediate`) or 1600 (`Advanced`). The change follows the [FIDE rating regulations](https://handbook.fide.com/chapter/B022024): K is 40 for the first 30 games, 20 afterwards and 10 once the player has reached 2400, and a difference of more than 400 points counts as 400, except for players rated 2650 or more.

### web-app · 8085

These are the routes of the browser. Most of them answer an HTML page; those that `match.js` calls answer JSON.

| Route | What it does |
|---|---|
| `GET /login`, `POST /login`, `GET /signup`, `POST /signup`, `POST /logout` | Account |
| `GET /rooms`, `POST /rooms` | List of rooms, create one |
| `GET /matches/{id}`, `POST /matches/{id}/join` | Page of a room, join it |
| `GET /matches/{id}/state` | JSON: board, turn, status, legal moves of the viewer, scoresheet and result |
| `GET /matches/{id}/positions` | JSON: positions to replay the game |
| `POST /matches/{id}/moves`, `POST /matches/{id}/resignation` | JSON: move or resign. 204, or an error with a text for the player |
| `GET /matches/{id}/scoresheet`, `POST /matches/{id}/lichess` | Download the PGN, open the game in Lichess |
| `GET /ranking`, `GET /players/{nickname}` | Ranking and public profile |
| `GET /profile`, `GET /profile/{panel}`, `POST /profile/edit`, `POST /profile/email`, `POST /profile/password`, `POST /profile/closure` | Own profile and account |

## Configuration

Nothing depends on the machine: there are no absolute paths in the code, and addresses, ports and passwords come from environment variables. Docker Compose reads the secrets from `.env`, which is not in the repository.

**Change the values of `.env` before any real use.** Those of `.env.example` are public.

| Variable in `.env` | For |
|---|---|
| `POSTGRES_PASSWORD` | Administrator of PostgreSQL |
| `GAMES_DB_PASSWORD`, `MATCHES_DB_PASSWORD`, `USERS_DB_PASSWORD`, `AUTHENTICATION_DB_PASSWORD`, `PLAYERS_DB_PASSWORD` | User of each database. They are created the first time, with the volume empty |
| `SERVICE_KEY` | Key shared by the services for their internal routes. It never reaches the browser |

| Port | Module | Published by Docker Compose |
|---|---|---|
| 80 | `web-app` (8085 inside the container) | On every interface |
| 8080 to 8084 | The five services | Only on `127.0.0.1`, to try the API with curl |
| 5432 | PostgreSQL | Only on `127.0.0.1` |

### Running without Docker

It needs Java 27 and a PostgreSQL with the five databases and users of [`docker/postgres/init.sh`](docker/postgres/init.sh). The easiest way to get it is the one of Docker Compose alone:

```bash
docker compose up -d postgres
./mvnw package -DskipTests
```

`mvnw` downloads Maven the first time (on Windows, `mvnw.cmd`). Each module leaves an executable JAR in its `target` directory, and every [release](https://github.com/DaviddMonzon/chess-software/releases) includes them. Then each one is started with its variables, for example in Bash:

```bash
SERVICE_KEY=a-key DATABASE_PASSWORD=change-me-games java -jar backend/game-service/target/game-service.jar
```

Or in PowerShell:

```powershell
$env:SERVICE_KEY = "a-key"; $env:DATABASE_PASSWORD = "change-me-games"; java -jar backend/game-service/target/game-service.jar
```

`web-app` needs no variables: `java -jar frontend/web-app/target/web-app.jar` and http://localhost:8085.

| Variable | Default | Used by |
|---|---|---|
| `PORT` | 8080, 8081, 8082, 8083, 8084 and 8085 | Every module |
| `DATABASE_URL` | `jdbc:postgresql://localhost:5432/<database>` | The five services |
| `DATABASE_USER` | The name of the database: `games`, `matches`, `users`, `authentication`, `players` | The five services |
| `DATABASE_PASSWORD` | None, required | The five services |
| `SERVICE_KEY` | None, required. The same in all of them | `game-service`, `match-service`, `user-service`, `player-service` |
| `GAME_SERVICE_URL`, `MATCH_SERVICE_URL`, `USER_SERVICE_URL`, `AUTHENTICATION_SERVICE_URL`, `PLAYER_SERVICE_URL` | `http://localhost:8080` to `8084` | The modules that call them |
| `LICHESS_URL` | `https://lichess.org` | `web-app` |
| `TIME_ZONE` | `Atlantic/Canary` | `web-app`, to show dates |

A service without a required variable does not start, and says which one is missing.

## Dependencies

| Dependency | Version | Used by | For |
|---|---|---|---|
| Java (Eclipse Temurin) | 27 | Every module | Language and execution |
| Maven (through `mvnw`) | 3.10.3 | Every module | Build |
| Javalin | 7.2.4 | Every module | HTTP server |
| Gson | 2.15.0 | Every module | JSON |
| SLF4J Simple | 2.0.20 | Every module | Logs of Javalin and of unexpected errors |
| PostgreSQL and its JDBC driver | 18 and 42.7.15 | The five services | Database |
| JMustache | 1.16 | `web-app` | HTML templates |
| JUnit | 5.11.4 | Tests of every module | Tests |
| Testcontainers | 2.0.5 | Tests of the five services | A real PostgreSQL in the tests |

The versions are declared once, in the parent [`pom.xml`](pom.xml). Maven packs each module, with what it needs, in one executable JAR.

## Persistence and traceability

### Data model

PostgreSQL 18, in a Docker volume that survives `docker compose down`. There is one server with five databases and a different user for each, created by [`docker/postgres/init.sh`](docker/postgres/init.sh). Each service creates its tables when it starts.

```mermaid
erDiagram
    accounts ||--o{ sessions : "signs in with"
    accounts ||--o| users : "has the profile"
    users |o--|| players : "plays as"
    players ||--o{ matches : "plays"
    matches ||--|| games : "is played in"
    matches ||--o| results : "is rated once"
    accounts {
        text nickname PK
        text email UK
        text password_hash "PBKDF2-SHA256"
        boolean closed
    }
    sessions {
        bytea token_hash PK "SHA-256 of the token"
        text nickname
        timestamptz expires_at
    }
    users {
        text nickname PK
        text name
        date birth_date
        text gender
        text photo_url "optional"
    }
    players {
        text nickname PK
        integer rating
        integer peak_rating
        integer wins
        integer draws
        integer losses
    }
    results {
        text match_id PK
    }
    matches {
        text id PK
        text game_id
        text white
        text black "empty while waiting"
        timestamptz created_at
        text result "empty while in progress"
    }
    games {
        text id PK
        jsonb game "list of moves"
    }
```

| Concept of the assignment | Where it is stored |
|---|---|
| User | `accounts` (credentials), `users` (profile) and `players` (rating) |
| Room | `matches`: id, players, date and result |
| Game | `games`, joined to its room by `game_id` |
| Moves | The list of moves of `games.game`, in order |
| Status | Not stored: it is calculated by replaying the moves |

Each table is in the database of its own service, so the lines are not foreign keys: each service checks them before saving, asking the owner over HTTP. Nicknames use a case-insensitive collation, so `Ana` and `ana` are the same player everywhere.

**A game is only its list of moves.** The board, the turn, castling rights, the square *en passant*, the status and the notation are calculated by replaying it with `GameReplay`. This way there is a single truth, and any past position can be shown again. A move is never changed or deleted.

**Closing an account does not erase the games.** The account is marked as closed and the profile is deleted, but the player keeps its rating and the rooms keep its name, so the history and the ratings of its opponents do not change.

**Passwords and tokens are never stored as they are.** Passwords are hashed with PBKDF2-SHA256, 600,000 iterations and a random salt, the value recommended by [OWASP](https://cheatsheetseries.owasp.org/cheatsheets/Password_Storage_Cheat_Sheet.html). Session tokens have 256 random bits and only their SHA-256 is stored.

## Own contribution: algebraic notation, PGN and Lichess

A game that cannot be read is a list of squares. This contribution turns the moves into the language of chess players, and the stored games into files that any chess program understands.

**Algebraic notation.** `game-service` writes each move in standard algebraic notation, as in the [FIDE Laws of Chess, appendix C](https://handbook.fide.com/chapter/E012023): `Nf3`, `exd5`, `O-O-O`, `e8=Q+`, `Qh4#`. The scoresheet next to the board and the replay use it. Each part of the notation is a small class in `domain/notation`:

| Part | Class |
|---|---|
| Letter of the piece (none for pawns) | `AbbreviatedPieceName` |
| Column, row or square of origin when two equal pieces can reach the same square | `Disambiguation` |
| Column of a pawn that captures | `CapturingPawnOriginFile` |
| `x` for a capture, including *en passant* | `CaptureIndicator` |
| `=Q` for a promotion | `PromotionIndicator` |
| `+` or `#` | `CheckOrCheckmateIndicator` |
| `O-O` and `O-O-O` | `CastlingNotation` |
| All of them, in order | `AlgebraicMoveFormatter` |

**PGN export.** Any game can be downloaded as a [PGN](https://www.saremba.de/chessgml/standards/pgn/pgn-complete.htm) file, the standard format of chess programs and databases: the seven required tags, the moves split in lines of less than 80 characters and the result. The adapter `PgnScoresheetSerializer` writes it from the `Scoresheet` of the model, so the format is infrastructure and could be replaced without touching the notation. This is the game of the [verification](#results-of-the-manual-checks):

```text
[Event "?"]
[Site "?"]
[Date "2026.12.28"]
[Round "-"]
[White "ana"]
[Black "ben"]
[Result "0-1"]

1. f3 e5 2. g4 Qh4# 0-1
```

**Open in Lichess.** The button *Lichess* sends that PGN to the [import API of Lichess](https://lichess.org/api#tag/Import), which answers with the address of the game, and opens it. There the player can analyse it with an engine, which this project does not have.

**Why it fits.** The assignment asks for games registered so that they can be consulted and reproduced. Notation and PGN are how chess players do exactly that, and they make the stored games useful outside this application. It also tested the domain hard: writing `Nbd2` or `e8=Q+` correctly needs the legal moves of the other pieces and the status after the move. The [Opera Game](https://en.wikipedia.org/wiki/Opera_Game) of Morphy, with castling, captures, check and checkmate, is a test that compares every move with its published notation, and the generated files were validated with [python-chess](https://python-chess.readthedocs.io/).

**Also beyond the assignment**, though smaller: accounts with password and sessions, Elo ratings with the FIDE rules, a ranking, the history of each player, replay of finished games, automatic draws and the 15 pictures above.

## Verification

### Automated tests

```bash
./mvnw test
```

It needs Java 27 and Docker running: the PostgreSQL adapters are tested against a real PostgreSQL that Testcontainers starts. There are 1,054 tests, all passing on a clean copy on 28 December 2026. GitHub Actions runs them on every push to `develop` and `master` ([workflow](.github/workflows/tests-and-release.yaml)), and a version tag also publishes the release with the JARs.

| Module | Tests |
|---|---|
| `game-service` | 422 |
| `match-service` | 141 |
| `user-service` | 95 |
| `authentication-service` | 158 |
| `player-service` | 107 |
| `web-app` | 131 |
| **Total** | **1,054** |

What they cover:

- **Rules:** each rule on its own, the perft counts of six positions, pins, castling through check, *en passant* that would leave the king in check, promotions, and every way a game can end.
- **Use cases with test doubles:** the ports are replaced by `InMemory…Store`, `Fake…Gateway` and `FakePasswordHasher`, so the use cases are tested without database or network. This is the substitution of adapters that the assignment asks for. `SlowMatchStore` makes two moves of the same room arrive at the same time, and the test fails if the lock of `MatchLocks` is removed.
- **Adapters:** the `Postgres…Store` classes against a real PostgreSQL, the HTTP gateways against a small Javalin server, and the PGN against published games.
- **Routes:** `MainTest` of each module starts Javalin with the real routes and checks status codes and bodies, errors included.
- **Frontend:** its use cases with `FakeBackend`, the texts shown for each error, and the pages.

### Results of the manual checks

Done on 28 December 2026 with the five services and the web application started from a clean copy, with curl and with two browsers:

| Check | Result |
|---|---|
| Create two accounts and their profiles | 201, and both appear in `player-service` with the rating of their level |
| Create a room | 201, and it appears in `GET /v1/matches/waiting` |
| Move while waiting for an opponent | 409 `Match is awaiting opponent` |
| Join your own room | 409 `Cannot join your own match` |
| The other player joins | 204 |
| A third player joins | 409 `Match already has an opponent` |
| A third player moves | 403 `Not a player of this match` |
| Black moves first | 409 `Not your turn` |
| Fool's mate: `f3 e5 g4 Qh4` | `Ongoing` three times, then `Checkmate`; the room ends with `BlackWins` |
| Move after the checkmate | 409 `Game is over` |
| Ratings after the game | ana 1200 → 1164, ben 800 → 836 |
| History of a player and PGN of the room | The finished room, and the PGN above |
| Illegal move, `e2` to `e5` | 400 `Illegal move` |
| Square that does not exist | 400 `Invalid square: z9` |
| Move without a destination | 400 `Missing square` |
| Broken JSON | 400 `Invalid JSON` |
| Room that does not exist | 404 `Match not found: no-existe` |
| No session, or an invented token | 401 `Invalid or expired session` |
| Wrong password | 401 `Invalid credentials` |
| Short password | 400 `Password must be 15 to 64 characters` |
| Account `ANA` when `ana` exists | 409 `Account already exists: ANA` |
| Create a game in `game-service` without the key | 401 `Invalid service key` |
| `game-service` stopped, then a move | 503 `Game service unavailable`; the web shows *Sin conexión* |
| Restart every service and PostgreSQL | The room in progress and its moves are still there, and the game goes on |
| Two browsers on the same room | Each one sees the move of the other within a second |

### Repeating them

With the application started by Docker Compose, in Bash (on Windows, Git Bash). The first block creates two players and a room, and keeps the tokens in variables:

```bash
api() { curl -s -X "$1" "localhost:$2$3" ${4:+-H "Authorization: Bearer $4"} ${5:+-d "$5"}; }
token() { api POST 8083 /v1/sessions "" "{\"login\":\"$1\",\"password\":\"$1-has-a-long-password\"}" | sed 's/.*"token":"\([^"]*\)".*/\1/'; }
for p in ana ben; do api POST 8083 /v1/accounts "" "{\"nickname\":\"$p\",\"email\":\"$p@example.com\",\"password\":\"$p-has-a-long-password\"}"; echo; done
A=$(token ana); B=$(token ben)
api POST 8082 /v1/users "$A" '{"name":"Ana","birthDate":"2001-04-12","gender":"Female","skillLevel":"Intermediate"}'; echo
api POST 8082 /v1/users "$B" '{"name":"Ben","birthDate":"2000-01-30","gender":"Male","skillLevel":"Beginner"}'; echo
M=$(api POST 8081 /v1/matches "$A" | sed 's/.*"id":"\([^"]*\)".*/\1/'); echo "$M"
api POST 8081 /v1/matches/$M/join "$B"
```

Then each check is one line:

```bash
# Black moves first: 409 Not your turn
curl -i -X POST localhost:8081/v1/matches/$M/moves -H "Authorization: Bearer $B" -d '{"from":"e7","to":"e5"}'

# Illegal move: 400 Illegal move
curl -i -X POST localhost:8081/v1/matches/$M/moves -H "Authorization: Bearer $A" -d '{"from":"e2","to":"e5"}'

# Incomplete data: 400 Missing square
curl -i -X POST localhost:8081/v1/matches/$M/moves -H "Authorization: Bearer $A" -d '{"from":"e2"}'

# Room that does not exist: 404
curl -i localhost:8081/v1/matches/no-existe

# No session: 401
curl -i -X POST localhost:8081/v1/matches/$M/moves -d '{"from":"e2","to":"e4"}'

# Fool's mate, then the state of the room, the PGN and the ratings
for m in "$A f2 f3" "$B e7 e5" "$A g2 g4" "$B d8 h4"; do set -- $m; api POST 8081 /v1/matches/$M/moves "$1" "{\"from\":\"$2\",\"to\":\"$3\"}"; echo; done
curl localhost:8081/v1/matches/$M
curl localhost:8081/v1/matches/$M/scoresheet
curl localhost:8084/v1/players

# A user who disconnects: stop game-service and move. 503, and the web shows "Sin conexión"
docker compose stop game-service
curl -i -X POST localhost:8081/v1/matches/$M/moves -H "Authorization: Bearer $A" -d '{"from":"e2","to":"e4"}'
docker compose start game-service

# Persistence: restart everything and look at the room again
docker compose restart && sleep 10 && curl localhost:8081/v1/matches/$M
```

## How it was built

The history of commits and version tags shows the work step by step, from 9 November 2026: the rules first, then one service per version, the connections between them, the own contribution, the database, and the web application. Each version was merged from `develop` into `master` with its tag.

| Version | Main change |
|---|---|
| 0.1.0 | `game-service`: board, every rule of movement, check, checkmate and stalemate |
| 0.2.0 to 0.5.0 | One service per version: `match-service`, `user-service`, `authentication-service` and `player-service` |
| 0.6.0 | Versioned routes `/v1`, own exceptions with their status codes, editing the profile, changing the password and the e-mail, resigning, waiting rooms and history |
| 0.7.0 | The services connected: session tokens, results sent to `player-service` once, and the service key |
| 0.8.0 | Algebraic notation and PGN export |
| 0.8.1 | Review of the whole backend |
| 0.9.0 | SQLite replaced by PostgreSQL in Docker. Only the persistence adapters and `Main` changed, not the domain |
| 0.10.0 | Legal moves in the API, automatic draws, perft, positions for the replay and the ranking |
| 0.11.0 | The web application, and tests and releases in GitHub Actions |
| 1.0.0 | Every action of the frontend through a use case, offline warnings, a lock per room, and this document |

Reviewing and using the finished application brought out errors that the tests had not covered. These are some of them, each one corrected with its test:

- The lock of each room was kept forever, so the memory of `match-service` grew with every room. Now there is a fixed set of 64 locks.
- If creating the profile failed, the account was closed, and its nickname stayed blocked forever. Now a second attempt with the same password completes it.
- A check given while only kings and minor pieces were left was written without `+`.
- Lichess answered with a web page instead of the address of the game until the request asked for JSON.
- The history of a player without a name answered an empty list instead of an error.

**Simple and immutable code.** There are no setters and no field is reassigned: the model is made of records that check their data when they are created. The 355 classes of `src/main` have 25 lines on average, and their 917 methods a cyclomatic complexity of 1.3.

## Known limits

**Rules**

- Threefold repetition and the 50-move rule are not checked, because in chess they need a claim by a player. The automatic versions, fivefold repetition and 75 moves, are.
- There is no clock, and a draw cannot be offered or agreed.

**Players who leave**

- If a player closes the browser in the middle of a game, the game stays in progress: it does not count for the rating and both can go on later from their history. The opponent has no way to claim the victory; the next step would be to allow it after some time without a move.
- The page learns of the moves of the opponent by asking every second, not by WebSocket, so there can be up to one second of delay.

**Concurrency and failures**

- Each service is meant to run as a single instance: the order of the moves of a room is protected inside `match-service`, and there is no pool of database connections.
- If `player-service` is down when a game ends, the move is stored but the room answers 503. The result is recorded the next time somebody looks at the room, and never twice.
- `init.sh` only runs when the volume of PostgreSQL is empty. To change a database password afterwards, `docker compose down -v` deletes the data.

**Security**

- There is no limit of attempts when signing in.
- The application is served over HTTP, not HTTPS: it is meant to be run locally.
- The profile page does not show the current e-mail, because `authentication-service` does not expose it.
- Lichess limits the imports of anonymous users to a few per minute.

## Design decisions

| Decision | Reason | Cost accepted |
|---|---|---|
| Five services instead of one backend | They follow the services the course used, and each one changes for a different reason: the rules, the rooms, the profile, the credentials and the ratings | More pieces to start, and failures between them to handle |
| The game is its list of moves | One truth; any position, the notation and the replay come from it | Each request replays the game from the start |
| `game-service` does not know players | The rules of chess do not depend on who plays; turns and identities are in `match-service` | Two calls per move |
| A list of rules with `allMatch` | Each rule is a short class that can be tested alone; a new one does not change the others | The order of the list matters for speed, not for the result |
| A lock per room, not a global one | Two moves of the same room cannot both pass the turn check, and different rooms do not wait for each other | It works inside one instance only |
| Polling every second instead of WebSocket | The same HTTP contract serves the browser, curl and the tests | Up to one second of delay |
| Pages generated on the server | The frontend has the same language and layers as the backend, with very little JavaScript | Each action loads a page, except the game |
| Optional fields as `Optional` in the model | No `null` in the domain | Some `orElse` in the adapters |

## Credits

- Pieces: [Staunty](https://github.com/lichess-org/lila/tree/master/public/piece/staunty) by sadsnake1, under [CC BY-NC-SA 4.0](https://creativecommons.org/licenses/by-nc-sa/4.0/).
- Fonts: Spectral, Archivo and Spline Sans Mono, under the [SIL Open Font License](https://openfontlicense.org/).
