package foxandhounds.command;

import foxandhounds.model.*;
import foxandhounds.businesslogic.BoardService;

import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * MOVE_HOUND <row> <col> <direction>
 * Lets the human move a selected hound one step.
 */
public class MoveHoundCommand extends Command {

    // Syntax: MOVE_HOUND r c a|d   (only SW or SE allowed)
    private static final String REGEX = "^MOVE_HOUND\\s+(\\d+)\\s+(\\d+)\\s+([adAD])$";
    private static final Pattern PATTERN = Pattern.compile(REGEX);

    private static final Set<GamePhase> ALLOWED = Set.of(GamePhase.PLAYING);

    public MoveHoundCommand() {
        super("MOVE_HOUND", REGEX, ALLOWED);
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
            default -> null;
        };
    }

    @Override
    public void apply(GameState state, Matcher matcher) {

        if (!Boolean.FALSE.equals(state.getHumanPlaysWithFox())) {
            System.out.println("You cannot MOVE_HOUND because you do not play as HOUNDS.");
            return;
        }

        BoardService bs = state.getBoardService();
        if (bs == null) {
            System.out.println("Board is not initialized.");
            return;
        }

        int r = Integer.parseInt(matcher.group(1));
        int c = Integer.parseInt(matcher.group(2));
        char dirCode = matcher.group(3).charAt(0);

        Direction dir = parseDir(dirCode);

        if (dir == null) {
            System.out.println("Hounds can only move SW (a) or SE (d).");
            return;
        }

        Position from = new Position(r, c);

        if (!bs.getBoard().getHoundsPositions().contains(from)) {
            System.out.printf("No hound at (%d,%d).\n", r, c);
            return;
        }

        Position to = new Position(r + dir.getRowStep(), c + dir.getColStep());

        // check legality
        List<Move> possible = bs.determineHoundsPossibleMoves();

        boolean ok = possible.stream().anyMatch(mv ->
                mv.getMover().getPosition().equals(from)
                        && mv.getDirection() == dir);

        if (!ok) {
            System.out.printf("Illegal hound move from (%d,%d) to (%d,%d).\n",
                    r, c, to.getRow(), to.getCol());
            return;
        }

        bs.doMove(new Move(new Hound(from), dir));

        System.out.printf("HOUND moves from (%d,%d) -> (%d,%d).\n",
                r, c, to.getRow(), to.getCol());

        System.out.println("Board after your move:");
        System.out.println(bs.getBoard());
    }
}
