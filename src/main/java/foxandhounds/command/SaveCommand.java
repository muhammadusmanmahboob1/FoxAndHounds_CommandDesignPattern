package foxandhounds.command;

import foxandhounds.db.DbInit;
import foxandhounds.model.*;
import foxandhounds.businesslogic.BoardService;

import java.sql.*;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Command: SAVE <name>
 *
 * Saves the current board state into the H2 database.
 * Behaviour:
 *  - Allowed in EDIT, HAVE_BOARD, HAVE_SIDE, PLAYING and GAME_ENDED phases.
 *  - Only in GAME_ENDED does SAVE transition the game into SAVED_GAME phase.
 *  - In all other phases, SAVE keeps the phase unchanged.
 */
public class SaveCommand extends Command {

    private static final String REGEX = "^SAVE(?:\\s+(\\S+))?$";
    private static final Pattern PATTERN = Pattern.compile(REGEX, Pattern.CASE_INSENSITIVE);

    private static final Set<GamePhase> ALLOWED = Set.of(
            GamePhase.EDIT,
            GamePhase.HAVE_BOARD,
            GamePhase.HAVE_SIDE,
            GamePhase.PLAYING,
            GamePhase.GAME_ENDED
    );

    public SaveCommand() {
        super("Save", REGEX, ALLOWED);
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
            System.out.println("ERROR: Cannot save, no board exists yet.");
            return;
        }

        String name = null;
        try { name = matcher.group(1); } catch (Exception ignored) {}

        if (name == null || name.isBlank()) {
            System.out.println("No name given → save skipped.");
            return;
        }

        int size = state.getSize();
        Board board = service.getBoard();

        StringBuilder sb = new StringBuilder();
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                Position p = new Position(r, c);
                if (board.getFoxPosition() != null && board.getFoxPosition().equals(p)) sb.append('f');
                else if (board.getHoundsPositions().contains(p)) sb.append('h');
                else sb.append('.');
            }
        }

        String tableDesc = sb.toString();

        String query = """
            INSERT INTO SavedGameFoxAndHounds (SIZE,NAME,TABLEDESCRIPTION,IS_FOX_ON_MOVE,IS_HUMAN_WITH_FOX)
            VALUES (?, ?, ?, ?, ?)
        """;

        try (Connection conn = DriverManager.getConnection(DbInit.getInMemoryUrl(), "sa", "");
             PreparedStatement pst = conn.prepareStatement(query)) {

            pst.setInt(1, size);
            pst.setString(2, name);
            pst.setString(3, tableDesc);
            pst.setInt(4, board.isFoxOnMove() ? 1 : 0);
            pst.setInt(5, state.getHumanPlaysWithFox() != null && state.getHumanPlaysWithFox() ? 1 : 0);

            pst.executeUpdate();
            System.out.println("Game saved successfully as: " + name);

        } catch (SQLException ex) {
            System.out.println("ERROR: Saving to DB failed: " + ex.getMessage());
            return;
        }

        // Phase transitions
        if (state.getPhase() == GamePhase.GAME_ENDED) {
            state.setPhase(GamePhase.SAVED_GAME);
            System.out.println("Game ended → SAVE completed → phase changed to SAVED_GAME.");
        } else {
            System.out.println("SAVE completed (phase unchanged).");
        }
    }
}
