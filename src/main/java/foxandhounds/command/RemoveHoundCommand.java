package foxandhounds.command;

import foxandhounds.model.*;
import foxandhounds.businesslogic.BoardService;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Command: REMOVE_HOUND r c
 * Removes a hound at the given coordinates.
 * Allowed in EDIT and HAVE_BOARD phases.
 */
public class RemoveHoundCommand extends Command {

    private static final String REGEX = "^REMOVE_HOUND\\s+(\\d+)\\s+(\\d+)$";
    private static final Pattern PATTERN = Pattern.compile(REGEX, Pattern.CASE_INSENSITIVE);

    private static final Set<GamePhase> ALLOWED = Set.of(
            GamePhase.EDIT,
            GamePhase.HAVE_BOARD
    );

    public RemoveHoundCommand() {
        super("RemoveHound", REGEX, ALLOWED);
    }

    @Override
    public Matcher match(String input) {
        Matcher m = PATTERN.matcher(input.trim());
        return m.matches() ? m : null;
    }

    @Override
    public void apply(GameState state, Matcher matcher) {

        int row = Integer.parseInt(matcher.group(1));
        int col = Integer.parseInt(matcher.group(2));

        BoardService service = state.getBoardService();

        if (service == null) {
            System.out.println("Error: No board exists yet. Use EDIT or create a board first.");
            return;
        }

        Board board = service.getBoard();
        int size = state.getSize();

        if (size <= 0) {
            System.out.println("Error: board size is not set.");
            return;
        }

        // Validate coordinates
        if (row < 0 || col < 0 || row >= size || col >= size) {
            System.out.printf(
                    "Invalid position (%d,%d). Must be between 0 and %d.%n",
                    row, col, size - 1
            );
            return;
        }

        Position posToRemove = new Position(row, col);

        // Copy list of hounds
        List<Position> houndsCopy = new ArrayList<>(board.getHoundsPositions());

        if (!houndsCopy.remove(posToRemove)) {
            System.out.printf("No hound found at (%d,%d).%n", row, col);
            return;
        }

        // Create new immutable board
        Board newBoard = new Board(
                size,
                board.getFoxPosition(),
                houndsCopy,
                board.isFoxOnMove()
        );

        state.setBoardService(new BoardService(newBoard));
        state.setPhase(GamePhase.HAVE_BOARD);

        System.out.printf("Hound removed from (%d,%d).%n", row, col);
        System.out.println("Updated board:\n" + newBoard);
    }
}
