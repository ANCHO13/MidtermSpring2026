# Database & Persistence (Assignment 5)

## Stack

- **Database**: [H2](https://www.h2database.com/) — file-based for normal runs, in-memory for tests. No external server required.
- **ORM**: [Hibernate ORM](https://hibernate.org/orm/) via the standard JPA (`jakarta.persistence`) API. Game logic never issues raw SQL — all access goes through repository classes in `com.uno.persistence.repository`.

## Schema

| Table     | Purpose                                              |
|-----------|-------------------------------------------------------|
| `players` | One row per distinct player name (`Bot1`, `You`, ...) |
| `games`   | One row per `main()` invocation (a full session of `--games N` rounds); has `started_at`, `ended_at`, and `winner_id` (the player with the highest cumulative score) |
| `rounds`  | One row per `playGame()` call (one hand played to completion); belongs to a `game`, has `round_number`, `winner_id` (nullable if the safety limit was hit with no winner), `ended_at` |
| `scores`  | One row per player per round, recording the points that player was awarded in that round (0 for everyone except the round winner) |

Entities live in `src/main/java/com/uno/persistence/entity/`:
`PlayerEntity`, `GameEntity`, `RoundEntity`, `ScoreEntity`.

The schema is created/updated automatically by Hibernate (`hibernate.hbm2ddl.auto=update`) — no manual SQL setup is required.

## Configuration

Persistence units are declared in `src/main/resources/META-INF/persistence.xml`:

- `uno-pu` — runtime unit. Defaults to `jdbc:h2:file:./data/uno` with user `sa` and no password (standard H2 local-dev convention, not a real credential). Override at runtime with system properties or environment variables, no code or config-file changes needed:

  ```bash
  java -Duno.db.path=/var/uno/data -Duno.db.user=myuser -Duno.db.password=mypass -jar target/uno.jar
  # or
  UNO_DB_PATH=/var/uno/data UNO_DB_USER=myuser UNO_DB_PASSWORD=mypass java -jar target/uno.jar
  ```

- `uno-test-pu` — test unit. Always `jdbc:h2:mem:unotest` (in-memory, schema created and dropped per test run). Never touches the developer's machine state or the runtime `./data/uno` file.

Both units are wired up in `com.uno.persistence.EntityManagerFactoryProvider`.

## Persisting Game Results

`Main.main()` collects, per round, the winner index and points awarded (captured from the existing win-detection block in `Main.playGame()` via the `lastRoundWinner`/`lastRoundPoints` fields — no game rule was changed to do this). After the final scores print, it calls `UnoPersistenceService.recordGameSession(...)`, which persists the whole `Game` → `Round` → `Score` graph in one transaction. Persistence failures are caught and logged as a warning (`uno.log`) rather than crashing the game.

## Query / Report Features

Three read paths, exposed as a CLI flag:

```bash
java -jar target/uno.jar --report recent       # most recent games: start/end time, round count, winner
java -jar target/uno.jar --report wins         # win count per player, descending
java -jar target/uno.jar --report highscores   # highest single-round scores, descending
```

These are implemented in `GameRepository` (`findRecentGames`, `winCountsByPlayer`, `highestScores`) and `Main.printReport(String)`.

## Running Persistence Tests

```bash
mvn test
```

`src/test/java/com/uno/persistence/GameRepositoryTest.java` runs entirely against the in-memory `uno-test-pu` unit — it creates and tears down its own `EntityManagerFactory` per test (`@BeforeEach`/`@AfterEach`), so it never depends on a developer's local `./data/uno` file or any pre-existing database state.

## Viewing Game History / Statistics

- Via CLI: the `--report` commands above.
- Directly: the H2 file database lives at `./data/uno.mv.db` (or wherever `uno.db.path` points). It can be opened with the H2 console (`org.h2.tools.Console`) or any standard SQL client using the same JDBC URL from `persistence.xml`.
