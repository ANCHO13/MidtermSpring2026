# Extension Readiness

## Possible Extension

One possible extension would be adding new card types or special game rules.

## Before Refactoring

Before the refactoring, adding new rules would have been difficult because most of the logic was located inside the Main class. The game loop contained large conditional blocks and some rule checking logic was duplicated.

## After Refactoring

The code is now better prepared for future changes.

The CardRules class contains the card validation logic in a single place. This means rule changes can be made without searching through multiple sections of the code.

The applyCardEffect() method isolates card behaviour from the main game loop. Adding a new card effect would be simpler because the related logic is grouped together.

The ConsoleUI class separates part of the user interface from the game logic. This makes future interface changes easier.

## Remaining Limitations

The project still relies heavily on static methods and global state stored in the Main class.

If the project continued to grow, I would consider introducing dedicated classes for players, cards and game state to further improve maintainability.

## Conclusion

The refactoring did not completely redesign the application, but it reduced coupling and improved separation of responsibilities. The project is now in a better position for future extensions than the original version.