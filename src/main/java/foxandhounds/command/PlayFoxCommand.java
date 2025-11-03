package foxandhounds.command;

import foxandhounds.model.*;
import foxandhounds.businesslogic.BoardService;

import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Command: PLAY_FOX
 * The player chooses to play as the fox.
 * Switches the game to HAVE_SIDE phase.
 */
public class PlayFoxCommand extends Command {

    private static final String REGEX = "^PLAY_FOX$";
    private static final Pattern PATTERN = Pattern.compile(REGEX, Pattern.CASE_INSENSITIVE);

    private static final Set<GamePhase> ALLOWED = Set.of(
            GamePhase.HAVE_BOARD
    );

    public PlayFoxCommand() {
        super("PlayFox", REGEX, ALLOWED);
    }

    @Override
    public Matcher match(String input) {
        Matcher m = PATTERN.matcher(input.trim());
        return m.matches() ? m : null;
    }

    @Override
    public void apply(GameState state, Matcher matcher) {

        BoardService service = state.getBoardService();
        if (service == null) {
            System.out.println("Error: There is no board loaded or created.");
            return;
        }

        // Set human side
        state.setHumanPlaysWithFox(true);

        // Fox starts
        state.setFoxIsOnMove(true);

        // Transition
        state.setPhase(GamePhase.PLAYING);

        System.out.println("You will play as the FOX.");
        System.out.println("Game is now in PLAYING phase.");
        System.out.println("Current board:\n" + service.getBoard());
    }
}
