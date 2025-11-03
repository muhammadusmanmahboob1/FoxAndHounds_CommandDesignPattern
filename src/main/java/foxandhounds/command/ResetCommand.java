package foxandhounds.command;

import foxandhounds.businesslogic.BoardService;
import foxandhounds.model.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Command: RESET <n>
 * Resets the entire game board to a clean empty board of size n.
 * Allowed only in EDIT phase.
 *
 * Effects:
 *  - Board size set to n
 *  - Fox removed
 *  - All hounds removed
 *  - humanPlaysWithFox reset
 *  - foxIsOnMove reset
 *  - loadedAGame = false
 *  - Phase remains EDIT
 */
public class ResetCommand extends Command {

    private static final String REGEX = "^RESET\\s+(\\d+)$";
    private static final Pattern PATTERN = Pattern.compile(REGEX, Pattern.CASE_INSENSITIVE);

    private static final Set<GamePhase> ALLOWED = Set.of(
            GamePhase.EDIT
    );

    public ResetCommand() {
        super("Reset", REGEX, ALLOWED);
    }

    @Override
    public Matcher match(String input) {
        Matcher m = PATTERN.matcher(input.trim());
        return m.matches() ? m : null;
    }

    @Override
    public void apply(GameState state, Matcher matcher) {

        int newSize;
        try {
            newSize = Integer.parseInt(matcher.group(1));
        } catch (NumberFormatException ex) {
            System.out.println("Invalid size format.");
            return;
        }

        // validate size
        if (newSize < 6 || newSize > 20 || (newSize % 2 != 0)) {
            System.out.println("Invalid size. Must be an EVEN number between 6 and 20.");
            return;
        }

        // create empty board
        List<Position> emptyHounds = new ArrayList<>();
        Board newBoard = new Board(newSize, null, emptyHounds, false);

        // update state
        state.setSize(newSize);
        state.setBoardService(new BoardService(newBoard));
        state.setHumanPlaysWithFox(null);
        state.setFoxIsOnMove(null);
        state.setLoadedAGame(false);
        state.setPhase(GamePhase.EDIT);

        System.out.printf("Board reset to empty %dx%d board.%n", newSize, newSize);
        System.out.println(newBoard);
    }
}
