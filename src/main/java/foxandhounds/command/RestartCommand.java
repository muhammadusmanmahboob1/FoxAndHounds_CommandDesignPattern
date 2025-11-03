package foxandhounds.command;

import foxandhounds.model.GamePhase;
import foxandhounds.model.GameState;

import java.util.EnumSet;
import java.util.regex.Matcher;

/**
 * Command: RESTART
 * Returns the game flow to the START-ed phase after a save.
 * Used to start a new session without shutting down the H2 server.
 */
public class RestartCommand extends Command {

    public RestartCommand() {
        super("Restart","^RESTART$", EnumSet.of(GamePhase.SAVED_GAME,
                GamePhase.GAME_ENDED));
    }

    @Override
    public void apply(GameState state, Matcher matcher) {

        // Reset game state (but keep DB running)
        state.setBoardService(null);
        state.setHumanPlaysWithFox(null);
        state.setFoxIsOnMove(null);
        state.setLoadedAGame(false);
        state.setSize(-1);

        // Move the flow back to DB_INITED
        state.setPhase(GamePhase.EDIT);

        System.out.println("Game restarted. Returning to main menu (EDIT phase).");
    }
}
