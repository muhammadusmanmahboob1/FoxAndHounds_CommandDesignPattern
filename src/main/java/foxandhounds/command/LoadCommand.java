package foxandhounds.command;

import foxandhounds.model.*;
import foxandhounds.businesslogic.BoardService;
import foxandhounds.db.DbInit;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Command: LOAD <id>
 * Loads a saved game from the H2 in-memory database.
 */
public class LoadCommand extends Command {

    private static final String REGEX = "^LOAD\\s+(\\d+)$";
    private static final Pattern PATTERN = Pattern.compile(REGEX, Pattern.CASE_INSENSITIVE);

    private static final Set<GamePhase> ALLOWED = Set.of(
            GamePhase.EDIT,
            GamePhase.HAVE_BOARD,
            GamePhase.HAVE_SIDE
            // PLAYING, GAME_ENDED, SAVED_GAME → intentionally excluded
    );

    public LoadCommand() {
        super("Load", REGEX, ALLOWED);
    }

    @Override
    public Matcher match(String input) {
        Matcher m = PATTERN.matcher(input.trim());
        return m.matches() ? m : null;
    }

    @Override
    public void apply(GameState state, Matcher matcher) {

        int id = Integer.parseInt(matcher.group(1));

        String sql = """
            SELECT SIZE, TABLEDESCRIPTION, IS_FOX_ON_MOVE, IS_HUMAN_WITH_FOX
            FROM SavedGameFoxAndHounds
            WHERE ID = ?
        """;

        try (Connection conn = DriverManager.getConnection(DbInit.getInMemoryUrl(), "sa", "");
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (!rs.next()) {
                System.out.println("No saved game found with ID " + id);
                return;
            }

            int size = rs.getInt("SIZE");
            boolean foxOnMove = rs.getInt("IS_FOX_ON_MOVE") == 1;
            String table = rs.getString("TABLEDESCRIPTION");

            // parse positions
            Position foxPos = null;
            List<Position> hounds = new ArrayList<>();

            for (int r = 0; r < size; r++) {
                for (int c = 0; c < size; c++) {
                    char ch = table.charAt(r * size + c);
                    switch (ch) {
                        case 'f' -> foxPos = new Position(r, c);
                        case 'h' -> hounds.add(new Position(r, c));
                        default -> {}
                    }
                }
            }

            // build the new board
            Board board = new Board(size, foxPos, hounds, foxOnMove);

            // reset entire state
            state.setSize(size);
            state.setBoardService(new BoardService(board));
            state.setHumanPlaysWithFox(null); // side unchosen
            state.setPhase(GamePhase.HAVE_BOARD);

            System.out.println("Loaded game with ID: " + id);
            System.out.println("Board state:\n" + board);

        } catch (SQLException ex) {
            System.out.println("Database error while loading game: " + ex.getMessage());
        }
    }
}
