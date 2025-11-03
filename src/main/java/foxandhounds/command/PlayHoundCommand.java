package foxandhounds.command;

import foxandhounds.model.*;
import foxandhounds.businesslogic.BoardService;

import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Command: PLAY_HOUND
 * The player chooses to play as the hounds.
 * Immediately switches to PLAYING phase.
 */
public class PlayHoundCommand extends Command {

    private static final String REGEX = "^PLAY_HOUND$";
    private static final Pattern PATTERN = Pattern.compile(REGEX, Pattern.CASE_INSENSITIVE);

    private static final Set<GamePhase> ALLOWED = Set.of(
            GamePhase.HAVE_BOARD
    );

    public PlayHoundCommand() {
        super("PlayHound", REGEX, ALLOWED);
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

        // Human plays with hounds
        state.setHumanPlaysWithFox(false);

        // Fox always starts at the beginning of a real game
        state.setFoxIsOnMove(true);

        // Enter playing phase
        state.setPhase(GamePhase.PLAYING);

        System.out.println("You will play as the HOUNDS.");
        System.out.println("Game is now in PLAYING phase.");
        System.out.println("Current board:\n" + service.getBoard());
    }
}
