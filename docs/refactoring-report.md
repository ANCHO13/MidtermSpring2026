# Refactoring Report

## What I Characterized Before Refactoring

Before touching `Main.java`'s structure, I locked down the actual current behavior with tests, not the behavior I wished it had:

- Card legality by color, by number, by action type, and by called color after a wild (`CardRulesTest`).
- Bot card and color choice priority: draw-two over skip over a plain number over a fallback wild (`BotStrategyTest`).
- Deck mechanics: drawing from a non-empty deck, reshuffling the discard pile back in when the deck empties, and the `"W"` fallback when both piles are empty (`GameStateTest`).
- Turn order: forward advancement and wraparound, and direction reversal and its own wraparound (`GameStateTest`).
- Card effects in isolation: skip, reverse (both the 3+-player case and the 2-player case, which is a quirk, not a bug — see below), draw two, and wild draw four, including exactly which player is forced to draw and how many cards (`GameEngineTest`).
- Two specific documented quirks from `docs/rules.html`: typing a hand **index** for an illegal card causes a penalty draw and turn loss (typing the **card code** for an illegal card instead just re-prompts — these are different code paths, and I characterized the index one specifically, since that's the one with a turn-loss consequence); and a human player can type `draw` on their turn even while holding a legal play, because nothing checks for that.
- Bot players auto-playing a legal card they just drew, and keeping (not discarding) a drawn card that isn't playable.
- End-to-end scoring: the exact worked example from `docs/rules.html` (a hand of `R5, B9, GS, W` scoring the winner `5 + 9 + 20 + 50 = 84`), reproduced as a real game-flow test, not just a unit test of `points()`.
- A full round played to completion with a real shuffled deck, asserting the win/scoring invariant holds regardless of who happens to win.

This is a meaningfully larger set than my first submission, which only characterized the isolated rule helpers (`color`, `rank`, `points`, `isLegal`) and two bot-decision unit tests. None of the turn loop, card effects, or quirks were under test before this pass.

## Worst Design Problems I Found

- **`Main` held everything.** Three parallel lists (`playerNames`, `humanPlayers`, `hands`) plus a fixed-size `scores[10]` array stood in for what should have been one `Player` object per player. Losing track of which index belonged to which player was a real risk every time a new field was added.
- **Global mutable state everywhere.** `upCard`, `calledColor`, `direction`, `currentPlayer`, `deck`, `discard` were all static fields on `Main`, readable and writable from anywhere, with no single place that owned "what state is the round in."
- **A circular, backwards dependency.** `CardRules.isLegal` called back into `Main.color`/`Main.rank`/`Main.number` — the supposedly-extracted rules class depended on the very class it was extracted from for its own card-parsing logic.
- **One 500-line method doing six jobs.** `playGame()` mixed deck setup, dealing, turn-loop control, human/bot dispatch, console output, and win/scoring detection in a single method, making any single piece hard to test or change without running the whole game.
- **Bot decision-making had a hidden dependency on global state.** `chooseBotCard`/`chooseBotColor` read `Main.upCard`/`Main.calledColor` directly instead of taking them as parameters, which made them harder to test and impossible to reuse against a different state object.

## Refactorings I Performed

1. **Move Method**: moved `color`, `rank`, `number`, `points` from `Main` into `CardRules`, alongside `isLegal`. This removed the circular dependency — `CardRules` is now fully self-contained, and `Main`/`GameEngine` call into it instead of the other way around.
2. **Introduce Parameter Object / Extract Class — `Player`**: replaced the three parallel lists and the `scores[]` array with a `Player` (name, human flag, hand, score). One object per player, not three correlated indices.
3. **Extract Class — `GameState`**: replaced the global static `deck`/`discard`/`upCard`/`calledColor`/`direction`/`currentPlayer` fields with one state object, owning `draw()` (deck/discard reshuffle) and `advanceTurn()` (the old `next()`).
4. **Extract Class — `BotStrategy`**: moved `chooseBotCard`/`chooseBotColor` out of `Main`, with `upCard`/`calledColor` now explicit parameters instead of hidden statics.
5. **Extract Class — `GameEngine`**: moved the turn loop, `applyCardEffect`, and deck setup/dealing out of `Main`, operating on `GameState`/`Player` and returning a `RoundResult` value object instead of writing to global fields.
6. **Move Method — `ConsoleUI`**: every `System.out.println` that was previously inline in the turn loop, plus `askHuman`/`askColor` (now taking an injected `Scanner` instead of a hardcoded one), moved into `ConsoleUI`. `Main` no longer contains any game-state-aware print statements.
7. **Introduce Value Object — `RoundResult`**: replaced the `lastRoundWinner`/`lastRoundPoints` static fields that `Main` and the round logic were coordinating through.
8. **Reduced `Main` to a composition root**: argument parsing, wiring `GameState`/`GameEngine`/`ConsoleUI`/persistence together, and the `--report`/`--self-test` dispatch. No turn logic remains in it.

Each step was verified independently: `CardRulesTest`/`BotStrategyTest` after step 1, the full suite plus a manual seeded run after each subsequent extraction, comparing console output against the pre-refactor version.

## Behavior I Intentionally Preserved

Everything in `docs/rules.html`, unchanged:

- All hands print to the terminal every turn (nothing hidden).
- A human can type `draw` even while holding a legal play.
- Typing a hand index for an illegal card causes a penalty draw and turn loss; typing a card code for an illegal card just re-prompts.
- Bots always auto-play a legal card they just drew.
- Reverse with exactly 2 players behaves like a skip (a direct consequence of reversing direction then advancing once, landing back on the same player) — I kept this exactly as it was rather than "fixing" it into a no-op, since it's documented, real behavior, not a bug.
- Scoring values, the safety-limit guard at 3000 turns, and the `"W"` fallback when both piles are empty.
- I verified this with more than tests: I ran `--quiet --bots 3 --games 2 --seed 7` before and after the full refactor and got byte-identical final scores (`Bot1: 69, Bot2: 87, Bot3: 0`).

## What I Found, But Did Not Change

While characterizing behavior, I noticed the `chosen >= hand.size()` branch in the turn loop (the one that prints "selected an invalid index") appears to be unreachable given how `askHuman` and `BotStrategy.chooseCard` are actually implemented — both only ever return `-1` or an index that is valid at the time it's returned, and the only place `chosen` is raised afterward (`hand.size() - 1` following a draw) is also always in range. I did not delete this branch. It may be dead defensive code, or it may be reachable through a path I didn't find; removing it without being sure felt exactly like the kind of "delete behavior because it looks awkward" the assignment says not to do.

## Risks That Remain

- `GameEngine.playRound()` is still a fairly large method (deck setup + the turn loop), even though it's much smaller than the original `Main.playGame()` and no longer entangled with console code. It would be the next thing I'd split further (e.g. extracting dealing into its own step) if I continued.
- The CLI argument-parsing loop in `Main.main()` is still a long `if`/`else if` chain. It's small and low-risk, but it would not scale gracefully if many more flags were added.
- Test coverage for the human-input path is narrower than for the bot path, since most of the new game-flow tests use bot players to avoid needing canned `Scanner` input for every scenario. The `askHuman`/`askColor` prompts themselves are covered, but a full human-driven round end-to-end is not.
