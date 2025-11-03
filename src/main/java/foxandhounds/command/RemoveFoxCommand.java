package foxandhounds.command;

import foxandhounds.model.*;
import foxandhounds.businesslogic.BoardService;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Command: REMOVE_FOX
 * Removes the fox from the board (sets foxPosition to null).
 * Allowed only in EDIT and HAVE_BOARD phases.
 */
public class RemoveFoxCommand extends Command {

    private static final String REGEX = "^REMOVE_FOX$";
    private static final Pattern PATTERN = Pattern.compile(REGEX, Pattern.CASE_INSENSITIVE);

    private static final Set<GamePhase> ALLOWED = Set.of(
            GamePhase.EDIT,
            GamePhase.HAVE_BOARD
    );

    public RemoveFoxCommand() {
        super("RemoveFox", REGEX, ALLOWED);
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
            System.out.println("Error: No board exists yet. Use EDIT or create a board first.");
            return;
        }

        Board board = service.getBoard();

        if (board.getFoxPosition() == null) {
            System.out.println("There is no fox on the board to remove.");
            return;
        }

        int size = state.getSize();
        if (size <= 0) {
            System.out.println("Error: board size is not set.");
            return;
        }

        // Keep hounds unchanged
        List<Position> houndsCopy = new ArrayList<>(board.getHoundsPositions());

        // New board with fox removed (fox = null)
        Board newBoard = new Board(
                size,
                null,              // <--- fox removed
                houndsCopy,
                board.isFoxOnMove()
        );

        state.setBoardService(new BoardService(newBoard));
        state.setPhase(GamePhase.HAVE_BOARD);

        System.out.println("Fox removed from the board.");
        System.out.println("Updated board:\n" + newBoard);
    }
}
