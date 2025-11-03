package foxandhounds.command;

import foxandhounds.model.*;
import foxandhounds.businesslogic.BoardService;

import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * MOVE_FOX <direction>
 * Lets the human move the fox one step in the given direction.
 * Allowed only if human plays fox and phase is PLAYING.
 */
public class MoveFoxCommand extends Command {

    // Accepted syntax: MOVE_FOX a|d|q|e
    private static final String REGEX = "^MOVE_FOX\\s+([adqeADQE])$";
    private static final Pattern PATTERN = Pattern.compile(REGEX);

    private static final Set<GamePhase> ALLOWED = Set.of(GamePhase.PLAYING);

    public MoveFoxCommand() {
        super("MOVE_FOX", REGEX, ALLOWED);
    }

    @Override
    public Matcher match(String input) {
        Matcher m = PATTERN.matcher(input.trim());
        return m.matches() ? m : null;
    }

    private Direction parseDir(char c) {
        return switch (Character.toLowerCase(c)) {
            case 'a' -> Direction.SOUTHWEST;
            case 'd' -> Direction.SOUTHEAST;
            case 'q' -> Direction.NORTHWEST;
            case 'e' -> Direction.NORTHEAST;
            default -> null;
        };
    }

    @Override
    public void apply(GameState state, Matcher matcher) {

        if (!Boolean.TRUE.equals(state.getHumanPlaysWithFox())) {
            System.out.println("You cannot MOVE_FOX because you do not play as FOX.");
            return;
        }

        BoardService bs = state.getBoardService();
        if (bs == null || bs.getBoard() == null) {
            System.out.println("Error: board not initialized.");
            return;
        }

        char code = matcher.group(1).charAt(0);
        Direction dir = parseDir(code);

        if (dir == null) {
            System.out.println("Unknown direction code.");
            return;
        }

        Position foxPos = bs.getBoard().getFoxPosition();
        if (foxPos == null) {
            System.out.println("There is no fox on the board.");
            return;
        }

        Position target = new Position(
                foxPos.getRow() + dir.getRowStep(),
                foxPos.getCol() + dir.getColStep()
        );

        // Check legality
        List<Move> possible = bs.determineFoxPossibleMoves();
        boolean ok = possible.stream().anyMatch(mv -> mv.getDirection() == dir);

        if (!ok) {
            System.out.printf("Illegal fox move (%s). Fox cannot move to (%d,%d).\n",
                    dir, target.getRow(), target.getCol());
            return;
        }

        bs.doMove(new Move(new Fox(foxPos), dir));

        System.out.printf("FOX moves from (%d,%d) to (%d,%d).\n",
                foxPos.getRow(), foxPos.getCol(),
                target.getRow(), target.getCol());

        System.out.println("Board after your move:");
        System.out.println(bs.getBoard());
    }
}
