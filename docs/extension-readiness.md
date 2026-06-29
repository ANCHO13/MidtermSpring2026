# Extension Readiness

## Which Extension My Design Supports Best

**A smarter bot strategy.** `BotStrategy.chooseCard`/`chooseColor` are now plain static methods with explicit parameters (`hand`, `upCard`, `calledColor`) instead of reading hidden statics off `Main`. They take no dependency on `GameEngine`, `ConsoleUI`, or any global state — only the card data needed to decide.

## Where That Change Would Be Implemented

A new strategy would live entirely inside `BotStrategy` (or a sibling class, if multiple strategies need to coexist):

- `chooseCard` currently picks in a fixed priority order (draw-two, then skip, then any legal number, then a fallback wild). A smarter version — e.g. holding wilds until forced, or preferring to deplete the player's most common color — only needs to change this method's body. `GameEngine.playOneTurn()` calls `BotStrategy.chooseCard(hand, state.getUpCard(), state.getCalledColor())` and does nothing else with the result besides treating it as a hand index; it has no opinion on *how* that index was chosen.
- `chooseColor` is equally isolated: it only sees the bot's own hand, not the rest of the table, so even a strategy that reasons about opponents' likely colors would just need a wider parameter list here, not a change anywhere else.
- If different bots needed different strategies simultaneously, the natural next step would be a `BotStrategy` interface with the current logic as a `DefaultBotStrategy` implementation, and `Player` holding a reference to its own strategy. I did not do this now because there's currently only one strategy in use, and introducing the interface before there's a second implementation to justify it would be exactly the "apply a pattern mechanically" the assignment warns against.

## What Still Makes Change Difficult

- **`GameEngine.playOneTurn()` decides who gets called.** The `if (player.isHuman())` branches between `ConsoleUI.askHuman` and `BotStrategy.chooseCard` are still inline in the turn loop. A bot-strategy change doesn't touch this, but adding a genuinely new kind of player (e.g. a network player, or a bot that needs to be told about a just-played card before the next turn starts) would require changing `playOneTurn()` itself, not just adding a class.
- **Card behavior is still represented as a parsed string (`"R+2"`, `"W4"`) rather than a value type.** `CardRules.rank`/`color`/`number`/`points` all re-parse the same string. Adding a genuinely new card type (not just a new bot strategy) would mean extending several string-matching methods in `CardRules` together, which is centralized and consistent, but still string-based rather than a `Card` class with its own fields — a deeper change than this midterm scope justified.
- **`GameEngine.applyCardEffect` is still one method with an if/else chain per rank.** Centralized and testable in isolation (see `GameEngineTest`), but adding a new action card means adding another branch here, not registering a new independent unit — fine at the current scale (4 action types), but would benefit from a different shape (e.g. a small effect-per-rank lookup) if the rule set grew significantly.
