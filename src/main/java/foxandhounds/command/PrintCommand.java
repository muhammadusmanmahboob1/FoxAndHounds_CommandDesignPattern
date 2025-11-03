package foxandhounds.command;

import foxandhounds.model.GamePhase;
import foxandhounds.model.GameState;
import foxandhounds.model.Board;
import foxandhounds.businesslogic.BoardService;

import java.util.EnumSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Command: PRINT
 * Prints the current board, side selection, and who is on move.
 * If something is not known / not set yet, it reports so explicitly.
 */
public class PrintCommand extends Command {

    private static final String REGEX = "^PRINT$";
    private static final Pattern PATTERN = Pattern.compile(REGEX, Pattern.CASE_INSENSITIVE);

    /**
     * PRINT is allowed in all phases.
     * (If you want to restrict this later, simply replace EnumSet.allOf)
     */
    private static final EnumSet<GamePhase> ALLOWED =
            EnumSet.allOf(GamePhase.class);

    public PrintCommand() {
        super("Print", REGEX, ALLOWED);
    }

    @Override
    public Matcher match(String input) {
        Matcher m = PATTERN.matcher(input.trim());
        return m.matches() ? m : null;
    }

    @Override
    public void apply(GameState state, Matcher matcher) {

        System.out.println("=== GAME STATE ===");
        System.out.println("Phase: " + state.getPhase());
        System.out.println();


        // ---- Print side selection ----
        Boolean humanFox = state.getHumanPlaysWithFox();
        if (humanFox == null) {
            System.out.println("Player side: (not chosen yet)");
        } else if (humanFox) {
            System.out.println("Player side: FOX");
        } else {
            System.out.println("Player side: HOUNDS");
        }
        System.out.println();

        // ---- Print who is on move ----
        Boolean foxOnMove = state.getFoxIsOnMove();
        if (foxOnMove == null) {
            System.out.println("Next on move: (unknown yet)");
        } else if (foxOnMove) {
            System.out.println("Next on move: FOX");
        } else {
            System.out.println("Next on move: HOUNDS");
        }
        // ---- Print board ----
        BoardService bs = state.getBoardService();
        if (bs == null) {
            System.out.println("Board: (no board defined)");
        } else {
            Board board = bs.getBoard();
            if (board == null) {
                System.out.println("Board: (board service exists but board is null)");
            } else {
                System.out.println("Board:");
                System.out.println(board);
            }
        }
        System.out.println();
        System.out.println("===================");
    }
}
