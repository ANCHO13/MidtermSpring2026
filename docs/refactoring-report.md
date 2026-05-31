# Refactoring Report

## What I Started With

The project was working, but most of the code was inside the Main class. Some logic was repeated in different places and the game loop was becoming difficult to read.

## Changes I Made

I moved the card validation logic into a separate CardRules class. This reduced duplicated code and made the rules easier to manage.

I extracted the card effect logic into the applyCardEffect() method. This made the main game loop shorter and easier to understand.

I also created a ConsoleUI class and moved some console output there. This separated part of the user interface from the game logic.

## Testing

After each change I compiled the project and ran the characterization tests to make sure the behaviour stayed the same.

I also added additional characterization tests for scoring, action cards and wild cards.

## Conclusion

The program still behaves the same as before, but the code is cleaner and easier to maintain. Future changes should also be easier to implement because responsibilities are separated more clearly.