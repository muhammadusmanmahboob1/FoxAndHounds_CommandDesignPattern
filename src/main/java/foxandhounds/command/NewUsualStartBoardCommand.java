package foxandhounds.command;

import foxandhounds.businesslogic.BoardService;
import foxandhounds.model.*;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Command: NEW_USUAL_START_BOARD n
 * Creates a new standard fox-and-hounds board with size n.
 * Allowed in EDIT phase.
 */
public class NewUsualStartBoardCommand extends Command {

    private static final String REGEX = "^NEW_USUAL_START_BOARD\\s+(\\d+)$";
    private static final Pattern PATTERN = Pattern.compile(REGEX, Pattern.CASE_INSENSITIVE);

    private static final Set<GamePhase> ALLOWED = Set.of(
            GamePhase.EDIT
    );

    public NewUsualStartBoardCommand() {
        super("New_Usual_Start_Board", REGEX, ALLOWED);
    }

    @Override
    public Matcher match(String input) {
        Matcher m = PATTERN.matcher(input.trim());
        return m.matches() ? m : null;
    }

    @Override
    public void apply(GameState state, Matcher matcher) {

        int size = Integer.parseInt(matcher.group(1));

        if (size < 6 || size > 20 || size % 2 != 0) {
            System.out.println("Invalid size. Allowed: even number between 6 and 20.");
            return;
        }

        // Create board
        state.setSize(size);
        Board starter = BoardService.getStarterBoard(size);
        state.setBoardService(new BoardService(starter));
        state.setPhase(GamePhase.HAVE_BOARD);

        System.out.printf("Created usual starter board of size %d.%n", size);
        System.out.println(starter);
    }
}
