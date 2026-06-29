# Final Project Report

## What UNO Rules Are Implemented

Full classic 108-card deck, legal-play validation (color/number/action/wild), Skip, Reverse (with the documented 2-player-acts-like-skip variant), Draw Two, Wild, Wild Draw Four, draw-then-play-if-legal behavior, UNO call with a missed-call penalty, round scoring, and multi-round play to a target score. See `docs/rules-supported.md` for the rule-by-rule breakdown, including every documented variant/simplification. This builds directly on the midterm's already-implemented deck/legality/action-card behavior; the new work for the final project was the UNO call/penalty and the multi-round target mode.

## How The Game Is Played From The CLI

```bash
mvn package
java -jar target/uno.jar --human --bots 2 --games 1
```

On a human turn, type a hand index (e.g. `2`) or a card code (e.g. `R9`) to play it, or `draw` to draw instead (allowed even with a legal card in hand — no must-play rule). If you draw a legal card, you'll be asked whether to play it immediately. If a play leaves you with exactly one card, you'll be prompted to type `uno` to call it; missing that costs you a two-card penalty at the start of your next turn.

For a multi-round game to a target score instead of a fixed count:

```bash
java -jar target/uno.jar --bots 3 --target 500
```

Bots play automatically with no input needed. `--quiet` suppresses per-turn output (useful for fast bot-only runs); `--seed N` makes a run reproducible. See `README.md` for the full flag list.

## How The Architecture Separates Game Logic From CLI Interaction

- **`CardRules`** — card parsing and legality (`color`, `rank`, `number`, `points`, `isLegal`). No console, no game state.
- **`Player`** / **`GameState`** — one object per player (name, human flag, hand, score, UNO-called flag) and one object for round state (deck, discard, up card, called color, direction, current player). Both are plain data + small mutators; neither touches the console.
- **`BotStrategy`** — bot card/color choice, taking the data it needs as parameters. No console, no dependency on `GameEngine`.
- **`GameEngine`** — deck setup, dealing, and the turn loop (`playRound`/`playOneTurn`/`applyCardEffect`/`checkMissedUnoCall`). It calls `ConsoleUI` for output and `BotStrategy`/`ConsoleUI` for decisions, but the loop itself, and several of its key methods, are package-visible specifically so they can be called directly from a test with a hand-built `GameState` — no console, no `System.in`, no full round required.
- **`ConsoleUI`** — every `System.out` call and every prompt (`askHuman`, `askColor`, `askUnoCall`, `promptPlayDrawnCard`) in one place, taking an injected `Scanner` rather than reading a hardcoded one.
- **`Main`** — argument parsing, wiring the above together, `--report`/`--self-test` dispatch, and the two round-loop modes (`playFixedRounds`/`playToTarget`) — both package-visible static methods, testable directly with a constructed `GameEngine`, no argument parsing or `System.in` involved.

This is the architecture credit the rubric asks for directly: every rule and every multi-round/turn-loop behavior is exercised by tests that construct objects and call methods, never by piping text through `System.in`/`System.out`.

## What Tests Were Added

58 tests total across 8 test classes. New for the final project:

- `DeckCompositionTest` (2) — the 108-card deck and its exact per-card-type counts.
- `UnoCallTest` (6) — bot auto-call, a human successfully calling, a human missing the call, the penalty firing on the next turn, and the two cases where it correctly does not fire (already called; more than one card).
- `MultiRoundGameTest` (3) — the target-score loop stops exactly on the round that crosses the target (not earlier, not later), respects its safety cap when the target is unreachable, and every round's score is correctly reflected in final cumulative scores.
- Four integration-level tests in `GameEngineTest` (`playingASkipCardSkipsTheNextPlayerInAFullTurn`, `playingAWildAndChoosingAColorAffectsSubsequentLegality`, `playingADrawTwoFromHandForcesNextPlayerToDrawTwoAndLoseTurn`, `playingAWildDrawFourFromHandChoosesColorAndForcesNextPlayerToDrawFour`) exercising Skip, Wild, Draw Two, and Wild Draw Four through a real `playOneTurn()` call each, not just the isolated `applyCardEffect` unit tests that already existed from the midterm.
- A direct `CardRulesTest.isLegalWild()` test (plain `"W"`, alongside the existing `isLegalWildDrawFour()`).
- `BotStrategyTest.prefersReverseOverPlainNumberWhenBothLegal()` — added alongside a real fix: `BotStrategy.chooseCard` never prioritized Reverse cards (inherited unchanged from the pre-midterm implementation), meaning a bot holding a legal Reverse and only illegal/number alternatives would draw instead of playing it. Fixed by adding a Reverse check to the priority chain, in the same position Skip already had.

Existing from the midterm (kept, still passing): the rest of `CardRulesTest`, `BotStrategyTest`, `GameStateTest`, the rest of `GameEngineTest`, and the persistence layer's `GameRepositoryTest`.

## What Limitations Remain

- No Wild Draw Four challenge rule and no draw-card stacking (both explicitly acceptable simplifications in the rules reference).
- The CLI only supports a single human player per game (a pre-existing constraint carried over from the midterm, not changed here).
- `GameEngine.playOneTurn()` still has direct `if (player.isHuman())` branches choosing between `ConsoleUI` and `BotStrategy` — fine at the current scale (one human path, one bot strategy), but adding a genuinely different kind of player (e.g. networked) would mean editing this method rather than just adding a class.
- The missed-UNO penalty is only ever reachable by a human, by construction (bots always auto-call) — this is the documented, intended simplification, not an oversight, but it does mean there's no test coverage for "a bot somehow fails to call," because that path cannot currently happen.
- CLI argument parsing (`--seed`, `--bots`, `--games`) uses `Integer.parseInt`/`Long.parseLong` directly and will throw an uncaught exception on a non-numeric value (e.g. `--seed abc`). This is a launch-configuration error, not an in-game input-handling gap — the in-game prompts (`askHuman`, `askColor`, `askUnoCall`, the drawn-card y/n prompt) all loop or default safely on invalid input and never crash — but it's a real rough edge worth knowing about.
