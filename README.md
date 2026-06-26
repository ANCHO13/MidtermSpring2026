# Midterm UNO CLI

This is a standalone CLI UNO-like game.

The code is written as plausible feature-grown Java: almost everything lives in one procedural `Main` class. It works, but it has mixed responsibilities, duplicated rule logic, primitive-heavy card handling, global state, and condition-heavy gameplay code. The goal is to refactor it safely, not rewrite it.

## Compile

```bash
scripts/compile.sh
```

## Run Bot Games

```bash
scripts/run.sh --bots 3 --games 5 --quiet
```

## Run Interactive Game

```bash
scripts/run.sh --human --bots 2 --games 1
```

Card input examples:

```text
R5   red 5
YS   yellow skip
BR   blue reverse
G+2  green draw two
W    wild
W4   wild draw four
draw draw a card
```

## Characterization Checks

```bash
scripts/test.sh
```

## Maven Build

Compile the project:

```bash
mvn clean compile
```

Run the JUnit test suite (`CardRulesTest`, ported from `Main.selfTest()`):

```bash
mvn test
```

Build the runnable fat jar (`target/uno.jar`):

```bash
mvn package
```

Run the packaged jar directly:

```bash
java -jar target/uno.jar
```

Same CLI flags as `scripts/run.sh` apply, e.g.:

```bash
java -jar target/uno.jar --bots 3 --games 5 --quiet
java -jar target/uno.jar --human --bots 2 --games 1
java -jar target/uno.jar --self-test
```

Game activity is also logged to `uno.log` (created in the working directory) in addition to the normal console output.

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

## Submission

Submit your work through GitHub:

1. Fork this repository to your GitHub account.
2. Clone your fork locally.
3. Complete the midterm work in your fork.
4. Commit your changes with clear commit messages.
5. Push your branch to GitHub.
6. Open a pull request from your fork back to the original repository.

Your pull request must include:

* refactored source code
* characterization tests
* `docs/refactoring-report.md`
* `docs/extension-readiness.md`

Do not submit a zip file instead of a pull request unless the instructor explicitly asks for it.

## Rules

See `docs/rules.html` for the implemented game rules.

## Midterm Materials

* `docs/midterm-exam.md`: midterm brief
* `docs/rubric.md`: grading rubric
* `docs/refactoring-guide.md`: suggested refactoring path
