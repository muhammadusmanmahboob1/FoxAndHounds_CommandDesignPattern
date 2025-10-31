package foxandhounds.ui;

import foxandhounds.businesslogic.BoardService;
import foxandhounds.db.DbInit;
import foxandhounds.model.*;

import java.sql.*;
import java.util.*;
import java.util.logging.Logger;

/**
 * Terminal-based play interface for the Fox and Hounds game.
 * Refactored to use GameState and dynamic methods.
 */
public class PlayOnTerminal {

    private static final Logger logger = Logger.getLogger(PlayOnTerminal.class.getName());

    private final GameState state = new GameState();
    private final Scanner scanner = new Scanner(System.in);

    public void run() {
        DbInit.initDb();
        state.setLoadedAGame(questionForLoading());
        if (!state.isLoadedAGame()) {
            readInSize();
            editing();
        }
        System.out.println("The board to play is: \n" + state.getBoardService().getBoard());
        readInSide();
        playing();
        saveThePlayedGame();
        DbInit.stopWebServer();
    }

    private boolean questionForLoading() {
        System.out.println("Do you want to load a saved game from the database? ");
        char answer = ' ';
        while (!(answer == 'y' || answer == 'n')) {
            System.out.print("Give 'y' or 'n' as answer: \n ");
            String read = scanner.nextLine();
            answer = read.toLowerCase().charAt(0);
        }
        if (answer == 'n') return false;

        try {
            Class.forName("org.h2.Driver");
        } catch (ClassNotFoundException e) {
            logger.severe("H2 database not found");
        }
        loadAGame();
        return true;
    }

    private void loadAGame() {
        String queryAll = "SELECT * FROM SavedGameFoxAndHounds ORDER BY ID;";
        String queryOne = "SELECT SIZE,NAME,TABLEDESCRIPTION,IS_FOX_ON_MOVE,IS_HUMAN_WITH_FOX FROM SavedGameFoxAndHounds WHERE ID = ?;";

        try (Connection connection = DriverManager.getConnection(DbInit.getInMemoryUrl(), "sa", "")) {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery(queryAll);
            int maxId = -1;
            System.out.println("Saved games:");
            while (rs.next()) {
                int id = rs.getInt("ID");
                maxId = Math.max(maxId, id);
                String name = rs.getString("NAME");
                System.out.println(id + ": " + name);
            }
            rs.close();
            stmt.close();

            int selectedId = -1;
            while (selectedId < 1 || selectedId > maxId) {
                System.out.println("Select an existing ID to load (1-" + maxId + "): ");
                try {
                    selectedId = Integer.parseInt(scanner.nextLine());
                } catch (NumberFormatException ex) {
                    logger.warning("Invalid number format");
                }
            }

            PreparedStatement ps = connection.prepareStatement(queryOne);
            ps.setInt(1, selectedId);
            ResultSet rs2 = ps.executeQuery();
            if (rs2.next()) {
                int size = rs2.getInt("SIZE");
                boolean humanFox = rs2.getInt("IS_HUMAN_WITH_FOX") == 1;
                boolean foxMove = rs2.getInt("IS_FOX_ON_MOVE") == 1;
                String desc = rs2.getString("TABLEDESCRIPTION");

                Position foxPos = null;
                List<Position> hounds = new ArrayList<>();
                for (int r = 0; r < size; r++) {
                    for (int c = 0; c < size; c++) {
                        char ch = desc.charAt(r * size + c);
                        if (ch == 'f') foxPos = new Position(r, c);
                        else if (ch == 'h') hounds.add(new Position(r, c));
                    }
                }
                state.setSize(size);
                state.setBoardService(new BoardService(new Board(size, foxPos, hounds, foxMove)));
                state.setHumanPlaysWithFox(humanFox);
                state.setFoxIsOnMove(foxMove);
                state.setLoadedAGame(true);
            }
            rs2.close();
            ps.close();

        } catch (SQLException ex) {
            logger.severe("Failed to load saved game: " + ex.getMessage());
        }
    }

    private void readInSize() {
        int size = -1;
        System.out.print("Give the size of the table (even 4-12): ");
        while (!(size >= 4 && size <= 12 && size % 2 == 0)) {
            try {
                size = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException ex) {
                logger.warning("Invalid size input");
            }
        }
        state.setSize(size);
    }

    private void readInSide() {
        if (state.getHumanPlaysWithFox() != null) return;

        System.out.print("Do you play fox (f) or hounds (h)? exit: x ");
        while (true) {
            char c = scanner.nextLine().charAt(0);
            switch (Character.toLowerCase(c)) {
                case 'f' -> {
                    state.setHumanPlaysWithFox(true);
                    System.out.println("You play fox");
                    return;
                }
                case 'h' -> {
                    state.setHumanPlaysWithFox(false);
                    System.out.println("You play hounds");
                    return;
                }
                case 'x' -> System.exit(0);
            }
            System.out.print("Try again: f/h/x ");
        }
    }

    private void editing() {
        System.out.println("Editing from empty board.");
        System.out.print("Fox row col (0-indexed): ");
        int foxRow = scanner.nextInt();
        int foxCol = scanner.nextInt();
        Position foxPos = new Position(foxRow, foxCol);
        List<Position> hounds = new ArrayList<>();
        for (int i = 1; i <= state.getSize() / 2; i++) {
            System.out.print("Hound " + i + " row col: ");
            int r = scanner.nextInt();
            int c = scanner.nextInt();
            hounds.add(new Position(r, c));
        }
        scanner.nextLine(); // consume newline
        state.setBoardService(new BoardService(new Board(state.getSize(), foxPos, hounds, true)));
        state.setFoxIsOnMove(true);
    }

    private void playing() {
        System.out.println("Starting board:\n" + state.getBoardService().getBoard());
        if (state.getHumanPlaysWithFox()) playWithFox();
        else playWithHounds();
    }

    private Direction directionByChar(char c) {
        return switch (Character.toLowerCase(c)) {
            case 'a' -> Direction.SOUTHWEST;
            case 'q' -> Direction.NORTHWEST;
            case 'd' -> Direction.SOUTHEAST;
            case 'e' -> Direction.NORTHEAST;
            default -> null;
        };
    }

    private void playWithFox() {
        if (state.getFoxIsOnMove() == null) state.setFoxIsOnMove(true);
        while (true) {
            BoardService bs = state.getBoardService();
            if (bs.winFox()) { System.out.println("You won!"); return; }
            if (bs.winHounds()) { System.out.println("You lose!"); return; }

            if (state.getFoxIsOnMove()) {
                System.out.print("Your move (a/d/q/e), exit: x ");
                char c = scanner.nextLine().charAt(0);
                if (c == 'x') return;
                Move move = new Move(new Fox(bs.getBoard().getFoxPosition()), directionByChar(c));
                bs.doMove(move);
                state.setFoxIsOnMove(false);
            } else {
                bs.doARandomHoundMove();
                state.setFoxIsOnMove(true);
            }
            System.out.println("Board:\n" + bs.getBoard());
        }
    }

    private void playWithHounds() {
        if (state.getFoxIsOnMove() == null) state.setFoxIsOnMove(false);
        while (true) {
            BoardService bs = state.getBoardService();
            if (bs.winFox()) { System.out.println("You lose!"); return; }
            if (bs.winHounds()) { System.out.println("You win!"); return; }

            if (!state.getFoxIsOnMove()) {
                System.out.print("Which hound (row col, -1 to exit): ");
                int row = scanner.nextInt();
                if (row == -1) return;
                int col = scanner.nextInt();
                scanner.nextLine(); // consume newline
                System.out.print("Step direction (a/d): ");
                char c = scanner.nextLine().charAt(0);
                Move move = new Move(new Hound(new Position(row, col)), directionByChar(c));
                bs.doMove(move);
                state.setFoxIsOnMove(true);
            } else {
                bs.doARandomFoxMove();
                state.setFoxIsOnMove(false);
            }
            System.out.println("Board:\n" + bs.getBoard());
        }
    }

    private void saveThePlayedGame() {
        System.out.println("Save game? (enter name or leave blank to skip): ");
        String name = scanner.nextLine();
        if (name == null || name.isBlank()) { System.out.println("No save."); return; }

        StringBuilder sb = new StringBuilder();
        int n = state.getSize();
        Board b = state.getBoardService().getBoard();
        for (int r = 0; r < n; r++) {
            for (int c = 0; c < n; c++) {
                Position p = new Position(r, c);
                if (b.getFoxPosition() != null && b.getFoxPosition().equals(p)) sb.append('f');
                else if (b.getHoundsPositions().contains(p)) sb.append('h');
                else sb.append('.');
            }
        }

        String desc = sb.toString();
        String query = "INSERT INTO SavedGameFoxAndHounds (SIZE,NAME,TABLEDESCRIPTION,IS_FOX_ON_MOVE,IS_HUMAN_WITH_FOX) " +
                "VALUES (" + n + ",'" + name + "','" + desc + "'," +
                (state.getFoxIsOnMove() ? 1 : 0) + "," +
                (state.getHumanPlaysWithFox() ? 1 : 0) + ");";

        try (Connection conn = DriverManager.getConnection(DbInit.getInMemoryUrl(), "sa", "")) {
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.executeUpdate();
            System.out.println("Game saved as " + name);
        } catch (SQLException ex) {
            logger.severe("Save failed: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        new PlayOnTerminal().run();
    }
}
