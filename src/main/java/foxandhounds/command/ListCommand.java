package foxandhounds.command;

import foxandhounds.db.DbInit;
import foxandhounds.model.Board;
import foxandhounds.model.GamePhase;
import foxandhounds.model.GameState;
import foxandhounds.model.Position;
import foxandhounds.businesslogic.BoardService;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Command: LIST or LIST <id>
 * Lists all saved games in the H2 in-memory database, or loads a specific saved game by ID.
 * Allowed in DB_INITED, POSSIBLE_LOADED, NOT_LOADED and SAVED_GAME phases.
 */
public class ListCommand extends Command {

    // Regex: LIST  OR  LIST <id>
    private static final String REGEX = "^LIST(?:\\s+(\\d+))?$";

    private static final Set<GamePhase> ALLOWED = Set.of(
            GamePhase.EDIT,
            GamePhase.SAVED_GAME
    );

    private static final Pattern PATTERN = Pattern.compile(REGEX, Pattern.CASE_INSENSITIVE);

    public ListCommand() {
        super("List", REGEX, ALLOWED);
    }

    @Override
    public void apply(GameState state, Matcher matcher) {
        // If group(1) present => try to load that ID; otherwise list all saved games
        String idGroup = null;
        try {
            idGroup = matcher.group(1);
        } catch (Exception ignored) {
        }

        if (idGroup == null) {
            // List saved games
            System.out.println("Saved games in database:");
            System.out.println("--------------------------------");
            String query = "SELECT ID, NAME FROM SavedGameFoxAndHounds ORDER BY ID";
            try (Connection conn = DriverManager.getConnection(DbInit.getInMemoryUrl(), "sa", "");
                 Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(query)) {

                boolean foundAny = false;
                while (rs.next()) {
                    foundAny = true;
                    int id = rs.getInt("ID");
                    String name = rs.getString("NAME");
                    System.out.printf("%3d  %s%n", id, name);
                }
                if (!foundAny) {
                    System.out.println("(no saved games)");
                }
            } catch (Exception e) {
                System.err.println("ERROR while listing saved games: " + e.getMessage());
            }
            System.out.println("--------------------------------");
            // phase unchanged
            return;
        }

        // If we get here, an ID was provided — attempt to load it
        int idToLoad;
        try {
            idToLoad = Integer.parseInt(idGroup);
        } catch (NumberFormatException ex) {
            System.out.println("Invalid id: " + idGroup);
            return;
        }

        final String queryById = "SELECT SIZE, TABLEDESCRIPTION, IS_FOX_ON_MOVE, IS_HUMAN_WITH_FOX " +
                "FROM SavedGameFoxAndHounds WHERE ID = ?";

        try (Connection conn = DriverManager.getConnection(DbInit.getInMemoryUrl(), "sa", "");
             PreparedStatement pst = conn.prepareStatement(queryById)) {

            pst.setInt(1, idToLoad);
            try (ResultSet rs = pst.executeQuery()) {
                if (!rs.next()) {
                    System.out.printf("No saved game with ID %d%n", idToLoad);
                    return;
                }

                int size = rs.getInt("SIZE");
                String tableDescription = rs.getString("TABLEDESCRIPTION");
                boolean foxOnMove = rs.getInt("IS_FOX_ON_MOVE") == 1;
                boolean humanWithFox = rs.getInt("IS_HUMAN_WITH_FOX") == 1;

                Position foxPos = null;
                List<Position> hounds = new ArrayList<>();
                if (tableDescription != null) {
                    int max = Math.min(tableDescription.length(), size * size);
                    for (int i = 0; i < max; i++) {
                        int row = i / size;
                        int col = i % size;
                        char ch = tableDescription.charAt(i);
                        if (ch == 'f') foxPos = new Position(row, col);
                        else if (ch == 'h') hounds.add(new Position(row, col));
                    }
                }

                Board loadedBoard = new Board(size, foxPos, hounds, foxOnMove);
                state.setBoardService(new BoardService(loadedBoard));
                state.setSize(size);
                state.setLoadedAGame(true);
                state.setHumanPlaysWithFox(humanWithFox);
                state.setFoxIsOnMove(foxOnMove);
                // After loading we transition to HAVE_BOARD phase
                state.setPhase(GamePhase.HAVE_BOARD);

                System.out.printf("Loaded saved game ID %d (size=%d).%n", idToLoad, size);
                System.out.println("Board:\n" + state.getBoardService().getBoard());
            }

        } catch (Exception e) {
            System.err.println("ERROR while loading saved game: " + e.getMessage());
        }
    }

    @Override
    public Matcher match(String input) {
        Matcher m = PATTERN.matcher(input.trim());
        return m.matches() ? m : null;
    }

}
