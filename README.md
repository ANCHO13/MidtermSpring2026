# UNO CLI

This is a standalone CLI UNO-like game, continued across a midterm refactor and a final project.

Game state and rules live in `Player`/`GameState`/`CardRules`/`BotStrategy`/`GameEngine`; all console output and prompts live in `ConsoleUI`; `Main` is just argument parsing and wiring. See [docs/final-report.md](docs/final-report.md) for the architecture writeup and [docs/rules-supported.md](docs/rules-supported.md) for exactly which UNO rules are implemented and which variants/simplifications were chosen.

## Build (Maven)

Compile the project:

```bash
mvn clean compile
```

Run the full test suite (8 test classes, 58 tests covering card rules, bot strategy, deck composition, game state, the turn loop, UNO calls, multi-round target play, and the persistence layer):

```bash
mvn test
```

Build the runnable fat jar (`target/uno.jar`):

```bash
mvn package
```

Run the packaged jar directly:

```bash
java -jar target/uno.jar --bots 3 --games 5 --quiet
java -jar target/uno.jar --human --bots 2 --games 1
java -jar target/uno.jar --self-test
```

Card input examples (for `--human` play):

```text
R5   red 5
YS   yellow skip
BR   blue reverse
G+2  green draw two
W    wild
W4   wild draw four
draw draw a card
```

Game activity is also logged to `uno.log` (created in the working directory) in addition to the normal console output.

### Multi-Round Play To A Target Score

By default (`--games N`), the game plays a fixed number of rounds. Pass `--target` instead to play rounds repeatedly until a player's cumulative score reaches a target (defaults to `500` if no number is given), then stop and announce the final winner:

```bash
java -jar target/uno.jar --bots 3 --target
java -jar target/uno.jar --bots 4 --human --target 200
```

### UNO Call

When a play leaves you with exactly one card, you'll be prompted to type `uno` to call it. If you miss the call, you draw two penalty cards at the start of your next turn (bots always call automatically). See [docs/rules-supported.md](docs/rules-supported.md) for the exact timing rule.

## Persistence & Reports

Each run persists its game/round/score history to an H2 database (`./data/uno.mv.db` by default) via Hibernate. View statistics with:

```bash
java -jar target/uno.jar --report recent
java -jar target/uno.jar --report wins
java -jar target/uno.jar --report highscores
```

See [docs/database.md](docs/database.md) for schema details, configuration overrides, and how persistence tests are isolated from the runtime database.

## Docker

Build the image (multi-stage: builds with Maven, runs on a JRE):

```bash
docker build -t uno .
```

Run the containerized game:

```bash
docker run --rm uno
```

Pass the same CLI flags after the image name:

```bash
docker run --rm uno --bots 3 --games 5 --quiet
docker run --rm uno --self-test
```

## Legacy Scripts

`scripts/compile.sh`/`run.sh`/`test.sh` predate the Maven build introduced in a later assignment and do not compile (their flat `src/main/java/*.java` glob doesn't pick up the `com.uno.persistence` subpackage that `Main` depends on). They are not part of the documented build and are left as-is rather than fixed — `mvn`/`java -jar target/uno.jar` above are the supported path and the one used by Docker, the test suite, and every example in this README.

## Submission

Submit your work through GitHub:

1. Fork this repository to your GitHub account.
2. Clone your fork locally.
3. Complete the work in your fork.
4. Commit your changes with clear commit messages.
5. Push your branch to GitHub.
6. Open a pull request from your fork back to the original repository.

For the final project, your pull request must include:

* source code
* tests
* this `README.md`
* `docs/rules-supported.md`
* `docs/final-report.md`

(The midterm's `docs/refactoring-report.md` and `docs/extension-readiness.md` remain in the repo from that earlier submission.)

Do not submit a zip file instead of a pull request unless the instructor explicitly asks for it.

## Rules

See [docs/rules-supported.md](docs/rules-supported.md) for the current, final-project rule set (this supersedes `docs/rules.html`, which described the midterm-era simplified variant).

## Midterm Materials

* `docs/midterm-exam.md`: midterm brief
* `docs/rubric.md`: grading rubric
* `docs/refactoring-guide.md`: suggested refactoring path
* `docs/refactoring-report.md`, `docs/extension-readiness.md`: midterm deliverables

## Final Project Materials

* `docs/final-report.md`: what's implemented, how it's played, how the architecture separates rules from CLI, what's tested, what's left
* `docs/rules-supported.md`: rule-by-rule implementation status and documented variants/simplifications
