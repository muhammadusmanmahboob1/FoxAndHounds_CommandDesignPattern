package foxandhounds.model;

/**
 * Represents the different phases of the Fox and Hounds game.
 * These phases are the logical states the game can be in.
 */
public enum GamePhase {

    EDIT,               // Board is being edited
    HAVE_BOARD,         // Board is prepared but side not yet chosen
    HAVE_SIDE,          // Player side chosen (fox or hounds)
    PLAYING,            // Game in progress
    GAME_ENDED,         // Someone won the game
    SAVED_GAME,         // Game was saved (after GAME_ENDED)
    SERVER_STOPPED      // H2 server has been shut down
}
