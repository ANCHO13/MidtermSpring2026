# Rules Supported

This document lists which rules from `Final_Project_UNO_rules_reference.md` are implemented, and which variants or simplifications were chosen.

## Deck Composition — Implemented As Specified

Classic 108-card deck: 4 colors x (one `0`, two each of `1`-`9`, two Skip, two Reverse, two Draw Two) + 4 Wild + 4 Wild Draw Four. Verified by `DeckCompositionTest` (exact count of every card type).

## Basic Turn Flow — Implemented, With A Documented Starting-Card Choice

If the first card flipped to start a round is a Wild or Wild Draw Four, it is **redrawn**: the wild card is discarded and a new card is drawn, repeating until a non-wild card is on top. (The reference's other option — applying the wild's effect immediately — is not used.)

## Legal Play Validation — Implemented As Specified

A card is legal if its color matches the active color, its number matches the top card's number, its action type matches the top card's action type, or it is a Wild/Wild Draw Four. The active color is the called color after a wild, or the up card's own color otherwise. See `CardRules.isLegal` and `CardRulesTest`.

## Skip — Implemented As Specified

The next player loses their turn; play continues with the player after that. See `GameEngine.applyCardEffect` and `GameEngineTest`.

## Reverse — Implemented, With The Documented 2-Player Variant

With 3+ players, direction simply flips. **With exactly 2 players, Reverse behaves like Skip** — a direct, intentional consequence of flipping direction and then advancing once, which lands back on the same player who played it, passing the effective turn to nobody else. This is the reference's suggested 2-player handling, and it is unit-tested explicitly (`reverseWithTwoPlayersActsLikeSkip`).

## Draw Two — Implemented As Specified

The next player draws two cards and loses their turn; play continues with the following player.

## Wild — Implemented As Specified

The player who plays a Wild chooses the next active color (a human is prompted; a bot picks the color it holds the most of — `BotStrategy.chooseColor`). That color is used for all subsequent legal-play checks until the next wild is played. Note that the up card display itself still shows `"W"` (the literal wild card) — the active color is tracked and shown separately (`"Up card: W called Y"`), not substituted into the up card slot. This was true before the final project and is preserved here.

## Wild Draw Four — Implemented As Specified

Same color-choice behavior as Wild, plus: the next player draws four cards and loses their turn; play continues with the following player. **No challenge rule** is implemented (explicitly listed as an acceptable simplification in the reference) — a Wild Draw Four is always legal to play regardless of whether the player secretly held a card matching the previous color, matching this project's existing "wilds are always legal" rule.

## Draw/Pass Behavior — Implemented Using The "Draw, Then Play If Legal" Variant

When a player has no legal card to play (or a human chooses to draw anyway, see below), they draw exactly one card. If that card is legal:

- **Bots always play it immediately.**
- **A human is prompted** (`Play drawn card X? y/n:`) and may decline, in which case the card is kept and the turn passes.

If the drawn card is not legal, it is kept and the turn passes without playing — no stacking, no second draw.

**A human may also choose to draw even while holding a legal card** — there is no must-play rule. This is an intentional, pre-existing quirk of this implementation (documented previously in `docs/rules.html`), preserved unchanged and covered by `humanCanDrawEvenWhileHoldingALegalCard`.

## UNO Call And Missed-UNO Penalty — Implemented, With A Documented Timing Rule

- **One-card detection**: checked immediately after a play leaves a player with exactly one card.
- **Calling**: at that exact moment, a human is prompted (`You have one card left. Type UNO to call it:`); typing `uno` (case-insensitive) calls it. **Bots always call automatically** — a deliberate simplification ("simple bot behavior" is explicitly listed as acceptable in the reference); only a human player can ever be penalized.
- **Missed-call penalty timing rule**: the check happens at the very start of that same player's *next* turn. If they still hold exactly one card at that point and never successfully called, they draw two penalty cards before doing anything else that turn. If anything changed their hand size in the meantime (e.g. a Draw Two/Wild Draw Four forced them to draw), the check naturally does not apply, since it requires the hand to still be exactly one card.
- See `GameEngine.checkMissedUnoCall`/`handleUnoCallOpportunity` and `UnoCallTest` (6 tests covering: bot auto-call, successful human call, missed human call, the penalty firing, and the two cases where it correctly does *not* fire).

## Round End And Scoring — Implemented As Specified

A round ends when a player empties their hand; that player scores the sum of every other player's remaining hand, using the reference's point values (number = face value; Skip/Reverse/Draw Two = 20; Wild/Wild Draw Four = 50).

## Multi-Round Game To Target Score — Implemented As An Additive Mode

Two play modes, selected by CLI flag:

- **Fixed-count mode** (default, unchanged from the midterm): `--games N` plays exactly `N` rounds regardless of score.
- **Target-score mode** (new): `--target [N]` (default `500` if no number is given) plays rounds repeatedly until some player's cumulative score reaches or exceeds the target, then stops and announces that player as the final winner. A safety cap of 1,000 rounds guards against a misconfigured target that's never reachable (mirroring the existing per-round 3,000-turn safety guard) — in that case the game simply stops after the cap with no declared winner, rather than running forever.
- See `Main.playToTarget` and `MultiRoundGameTest`.

## Not Implemented

- Wild Draw Four challenge rule (acceptable simplification, per reference).
- Draw-card stacking (acceptable simplification, per reference).
- Jump-in.
- 7-0 rule.
- Saved match configuration between process runs.
