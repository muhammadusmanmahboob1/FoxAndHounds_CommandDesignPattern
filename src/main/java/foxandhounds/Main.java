package foxandhounds;

import foxandhounds.db.DbInit;
import foxandhounds.engine.GameEngine;
import foxandhounds.model.GameState;
import foxandhounds.model.GamePhase;

/**
 * Entry point for launching the Fox and Hounds game.
 *
 * At this stage the game architecture uses:
 *  - GameState for holding runtime state
 *  - GamePhase enum to represent the engine flow
 *  - GameEngine for executing state transitions and processing commands
 *  - Command-based interaction with the user (CLI)
 *
 * This Main class simply initializes everything and starts the engine.
 */
public class Main {

    public static void main(String[] args) {
        DbInit.initDb();
        // Create an initial GameState
        GameState state = new GameState();
        state.setPhase(GamePhase.EDIT);

        // Create and run the engine
        GameEngine engine = new GameEngine(state);

        // Start the game loop (based on commands and phases)
        engine.run();
        DbInit.stopWebServer();
        // When run() returns, the game is fully finished
        System.out.println("Game terminated.");
    }
}
