package foxandhounds.command;

import foxandhounds.model.*;
import foxandhounds.businesslogic.BoardService;

import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * MACHINE
 * Lets the computer play one move with the opposite side of the human.
 * Works only in PLAYING phase.
 */
public class MachineMoveCommand extends Command {

    private static final String REGEX = "^MACHINE$";
    private static final Pattern PATTERN = Pattern.compile(REGEX, Pattern.CASE_INSENSITIVE);

    private static final Set<GamePhase> ALLOWED = Set.of(
            GamePhase.PLAYING
    );

    public MachineMoveCommand() {
        super("MACHINE", REGEX, ALLOWED);
    }

    @Override
    public Matcher match(String input) {
        Matcher m = PATTERN.matcher(input.trim());
        return m.matches() ? m : null;
    }

    @Override
    public void apply(GameState state, Matcher matcher) {

        if (state.getBoardService() == null) {
            System.out.println("Error: No board available.");
            return;
        }

        if (state.getHumanPlaysWithFox() == null) {
            System.out.println("Error: Human side not chosen yet.");
            return;
        }

        BoardService bs = state.getBoardService();

        boolean machinePlaysFox = !state.getHumanPlaysWithFox();

        System.out.println(machinePlaysFox ? "Machine plays FOX." : "Machine plays HOUNDS.");

        Move chosenMove = null;

        if (machinePlaysFox) {
            List<Move> foxMoves = bs.determineFoxPossibleMoves();
            if (foxMoves.isEmpty()) {
                System.out.println("Machine (fox) has no legal moves.");
                return;
            }
            chosenMove = foxMoves.get( new java.util.Random().nextInt(foxMoves.size()) );

        } else {
            List<Move> houndMoves = bs.determineHoundsPossibleMoves();
            if (houndMoves.isEmpty()) {
                System.out.println("Machine (hounds) has no legal moves.");
                return;
            }
            chosenMove = houndMoves.get( new java.util.Random().nextInt(houndMoves.size()) );
        }

        Position from = chosenMove.getMover().getPosition();
        Direction d = chosenMove.getDirection();
        Position to = new Position(from.getRow() + d.getRowStep(), from.getCol() + d.getColStep());

        System.out.printf(
                "Machine moves %s: (%d,%d) -> (%d,%d)\n",
                machinePlaysFox ? "FOX" : "HOUND",
                from.getRow(), from.getCol(), to.getRow(), to.getCol()
        );

        bs.doMove(chosenMove);
        System.out.println("Board after machine move:");
        System.out.println(bs.getBoard());

        // GameEngine will detect GAME_ENDED automatically.
    }
}
