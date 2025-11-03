package foxandhounds.command;

import foxandhounds.model.GamePhase;
import foxandhounds.model.GameState;

import java.util.EnumSet;
import java.util.regex.Matcher;

/**
 * Command: EXIT
 * Terminates the game. Available in all phases.
 */
public class ExitCommand extends Command {

    public ExitCommand() {
        super("Exit","^EXIT$", EnumSet.allOf(GamePhase.class));
    }

    @Override
    public void apply(GameState state, Matcher matcher) {
        state.setExitRequested(true);
        System.out.println("Exiting game...");

    }
}
