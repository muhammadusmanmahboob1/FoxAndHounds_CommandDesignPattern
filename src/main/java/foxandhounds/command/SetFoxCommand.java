package foxandhounds.command;

import foxandhounds.model.*;
import foxandhounds.businesslogic.BoardService;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Command: SET_FOX r c
 * Sets the fox position during EDIT or HAVE_BOARD phase.
 * Replaces the fox on the board with a new one at the given coordinates.
 */
public class SetFoxCommand extends Command {

    // Syntax: SET_FOX <row> <col>
    private static final String REGEX = "^SET_FOX\\s+(\\d+)\\s+(\\d+)$";

    private static final Pattern PATTERN = Pattern.compile(REGEX, Pattern.CASE_INSENSITIVE);

    private static final Set<GamePhase> ALLOWED = Set.of(
            GamePhase.EDIT,
            GamePhase.HAVE_BOARD
    );

    public SetFoxCommand() {
        super("Set_Fox", REGEX, ALLOWED);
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

        int size = state.getSize();
        if (size <= 0) {
            System.out.println("Error: board size is not set.");
            return;
        }

        // Validate coordinates
        if (row < 0 || col < 0 || row >= size || col >= size) {
            System.out.printf("Invalid fox position (%d,%d). Must be between 0 and %d.%n",
                    row, col, size - 1);
            return;
        }

        // Check if a hound occupies that square
        if (service.getBoard().getHoundsPositions().contains(new Position(row, col))) {
            System.out.println("Invalid move: A hound is already on that square.");
            return;
        }

        // Build new board
        Position foxPos = new Position(row, col);
        List<Position> houndsCopy = new ArrayList<>(service.getBoard().getHoundsPositions());

        Board newBoard = new Board(
                size,
                foxPos,
                houndsCopy,
                service.getBoard().isFoxOnMove()
        );

        // Update state
        state.setBoardService(new BoardService(newBoard));
        state.setPhase(GamePhase.HAVE_BOARD);

        System.out.printf("Fox position set to (%d,%d).%n", row, col);
        System.out.println("Updated board:\n" + newBoard);
    }
}
