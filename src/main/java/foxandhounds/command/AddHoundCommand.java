package foxandhounds.command;

import foxandhounds.model.*;
import foxandhounds.businesslogic.BoardService;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Command: ADD_HOUND r c
 * Adds a new hound at the specified coordinates,
 * but only if the maximum number of hounds is not exceeded.
 *
 * Maximum hounds = boardSize / 2.
 */
public class AddHoundCommand extends Command {

    // Syntax: ADD_HOUND <row> <col>
    private static final String REGEX = "^ADD_HOUND\\s+(\\d+)\\s+(\\d+)$";
    private static final Pattern PATTERN = Pattern.compile(REGEX, Pattern.CASE_INSENSITIVE);

    private static final Set<GamePhase> ALLOWED = Set.of(
            GamePhase.EDIT,
            GamePhase.HAVE_BOARD
    );

    public AddHoundCommand() {
        super("AddHound", REGEX, ALLOWED);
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
            System.out.println("Error: No board exists yet. Use EDIT mode first.");
            return;
        }

        Board board = service.getBoard();
        int size = state.getSize();
        if (size <= 0) {
            System.out.println("Error: board size is not set.");
            return;
        }

        // Check max hounds
        int maxHounds = size / 2;
        if (board.getHoundsPositions().size() >= maxHounds) {
            System.out.printf("Cannot add more hounds: maximum (%d) already placed.%n", maxHounds);
            return;
        }

        // Validate coordinates
        if (row < 0 || col < 0 || row >= size || col >= size) {
            System.out.printf("Invalid hound position (%d,%d). Must be within 0..%d.%n",
                    row, col, size - 1);
            return;
        }

        Position newHoundPos = new Position(row, col);

        // Cannot place on fox
        if (board.getFoxPosition() != null && board.getFoxPosition().equals(newHoundPos)) {
            System.out.println("Invalid: Fox is already on that square.");
            return;
        }

        // Cannot place on existing hound
        if (board.getHoundsPositions().contains(newHoundPos)) {
            System.out.println("Invalid: Another hound already occupies that square.");
            return;
        }

        // Build new hounds list
        List<Position> updatedHounds = new ArrayList<>(board.getHoundsPositions());
        updatedHounds.add(newHoundPos);

        // Create new immutable board
        Board newBoard = new Board(
                size,
                board.getFoxPosition(),
                updatedHounds,
                board.isFoxOnMove()
        );

        // Update state
        state.setBoardService(new BoardService(newBoard));
        state.setPhase(GamePhase.HAVE_BOARD);

        System.out.printf("Hound added at (%d,%d).%n", row, col);
        System.out.println("Updated board:\n" + newBoard);
    }
}

