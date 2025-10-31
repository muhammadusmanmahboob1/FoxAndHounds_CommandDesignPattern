package foxandhounds.ui;

import foxandhounds.businesslogic.BoardService;
import foxandhounds.db.DbInit;
import foxandhounds.model.*;

import java.sql.*;
import java.util.*;
import java.util.logging.Logger;

import static java.lang.System.in;

/**
 * Refaktorált, hibakezeléssel kiegészített PlayOnTerminal.
 * Maradt static felépítés, ugyanakkor:
 * - egy Scanner van (egységes input kezelés)
 * - input validációk
 * - PreparedStatement mentés
 * - loadAGame: egyszerűsített, robosztus
 *
 * Feltételek: DbInit.initDb() meghívható, és DbInit.getInMemoryUrl() adja a JDBC URL-t.
 */
public class PlayOnTerminalStatic {

    static final Logger logger = Logger.getLogger(PlayOnTerminalStatic.class.getName());
    static final Scanner SCANNER = new Scanner(in);

    static int size = -1;
    static BoardService boardService = null;
    static Boolean humanPlaysWithFox = null;
    static boolean isLoadedAGame = false;
    static Boolean foxIsOnMove = null;

    public static void main(String[] args) {
        // Inicializáljuk az in-memory DB-t (DbInit felel a script lefuttatásáért)
        try {
            DbInit.initDb();
            System.out.println("In-memory DB initialized.");
        } catch (Exception e) {
            logger.severe("Database initialization failed: " + e.getMessage());
            e.printStackTrace();
            return;
        }

        isLoadedAGame = questionForLoading();
        if (!isLoadedAGame) {
            readInSize();
            editing();
        }

        System.out.println("The board to play is:\n" + boardService.getBoard());
        readInSide();
        playing();
        saveThePlayedGame();
    }

    /* -------------------- Loading / DB interaction -------------------- */

    public static boolean questionForLoading() {
        while (true) {
            System.out.print("Do you want to load a saved game from the database? (y/n): ");
            String line = nextLineTrim();
            if (line.isEmpty()) continue;
            char c = Character.toLowerCase(line.charAt(0));
            if (c == 'n') return false;
            if (c == 'y') {
                // Driver próbája (nem kritikus, de hasznos log)
                try {
                    Class.forName("org.h2.Driver");
                } catch (ClassNotFoundException e) {
                    logger.severe("H2 driver not found: " + e.getMessage());
                }
                loadAGame();
                return true;
            }
            System.out.println("Please answer 'y' or 'n'.");
        }
    }

    private static void loadAGame() {
        final String listQuery = "SELECT ID, NAME FROM SavedGameFoxAndHounds ORDER BY ID;";
        final String oneQuery = "SELECT SIZE, TABLEDESCRIPTION, IS_FOX_ON_MOVE, IS_HUMAN_WITH_FOX " +
                "FROM SavedGameFoxAndHounds WHERE ID = ?;";

        String jdbc = DbInit.getInMemoryUrl();
        try (Connection conn = DriverManager.getConnection(jdbc, "sa", "")) {
            // list saved games
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery(listQuery)) {

                List<Integer> ids = new ArrayList<>();
                System.out.println("Saved games:");
                while (rs.next()) {
                    int id = rs.getInt("ID");
                    String name = rs.getString("NAME");
                    ids.add(id);
                    System.out.printf("%d : %s%n", id, name);
                }

                if (ids.isEmpty()) {
                    System.out.println("No saved games found. Continuing with a new game.");
                    return;
                }
            }

            // ask user for ID
            int chosenId = -1;
            while (chosenId < 1) {
                System.out.print("Enter ID of saved game to load (or 'c' to cancel): ");
                String line = nextLineTrim();
                if (line.isEmpty()) continue;
                if (line.equalsIgnoreCase("c")) return;
                try {
                    chosenId = Integer.parseInt(line);
                } catch (NumberFormatException ex) {
                    System.out.println("Invalid number, try again.");
                    chosenId = -1;
                }
            }

            // load chosen
            try (PreparedStatement pst = conn.prepareStatement(oneQuery)) {
                pst.setInt(1, chosenId);
                try (ResultSet rs2 = pst.executeQuery()) {
                    if (!rs2.next()) {
                        System.out.println("Chosen ID not found - continuing with new game.");
                        return;
                    }
                    size = rs2.getInt("SIZE");
                    String tableDescription = rs2.getString("TABLEDESCRIPTION");
                    foxIsOnMove = rs2.getInt("IS_FOX_ON_MOVE") == 1;
                    humanPlaysWithFox = rs2.getInt("IS_HUMAN_WITH_FOX") == 1;

                    // parse tableDescription string into positions
                    Position foxPos = null;
                    List<Position> hounds = new ArrayList<>();
                    if (tableDescription != null) {
                        if (tableDescription.length() != size * size) {
                            logger.warning("Table description length mismatch; attempting best-effort parse.");
                        }
                        int minLen = Math.min(tableDescription.length(), size * size);
                        for (int i = 0; i < minLen; i++) {
                            int row = i / size;
                            int col = i % size;
                            char ch = tableDescription.charAt(i);
                            if (ch == 'f') foxPos = new Position(row, col);
                            else if (ch == 'h') hounds.add(new Position(row, col));
                        }
                    }

                    boardService = new BoardService(new Board(size, foxPos, hounds, foxIsOnMove != null ? foxIsOnMove : false));
                    isLoadedAGame = true;
                    System.out.println("Loaded game. Board:\n" + boardService.getBoard());
                }
            }

        } catch (SQLException e) {
            logger.severe("Error while loading games: " + e.getMessage());
            e.printStackTrace();
            // fallthrough: continue without loaded game
        }
    }

    /* -------------------- Input helpers -------------------- */

    private static String nextLineTrim() {
        String s = SCANNER.nextLine();
        return s == null ? "" : s.trim();
    }

    private static int promptInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String line = nextLineTrim();
            try {
                int v = Integer.parseInt(line);
                if (v < min || v > max) {
                    System.out.printf("Value must be between %d and %d.%n", min, max);
                    continue;
                }
                return v;
            } catch (NumberFormatException ex) {
                System.out.println("Not a number, try again.");
            }
        }
    }

    private static char promptChar(String prompt, Set<Character> allowed, boolean allowExit) {
        while (true) {
            System.out.print(prompt);
            String line = nextLineTrim();
            if (line.isEmpty()) {
                System.out.println("Empty input, try again.");
                continue;
            }
            char c = Character.toLowerCase(line.charAt(0));
            if (allowExit && (c == 'x')) return 'x';
            if (allowed.contains(c)) return c;
            System.out.println("Invalid choice, try again.");
        }
    }

    private static Position promptPosition(String promptRow, String promptCol, int sizeLimit) {
        int r = promptInt(promptRow, 0, sizeLimit - 1);
        int c = promptInt(promptCol, 0, sizeLimit - 1);
        return new Position(r, c);
    }

    /* -------------------- Setup / Editing -------------------- */

    public static void readInSize() {
        size = promptInt("Give the size of the table as an even integer between 4 and 12: ", 4, 12);
        while (size % 2 != 0) {
            System.out.println("Size must be even.");
            size = promptInt("Give the size of the table as an even integer between 4 and 12: ", 4, 12);
        }
        System.out.println("Ok, the size of the table: " + size);
    }

    public static void readInSide() {
        if (humanPlaysWithFox != null) return;
        Set<Character> allowed = new HashSet<>(Arrays.asList('f', 'h'));
        char c = promptChar("\nWould you lead fox (f) or hounds (h) or will you exit (x)?: ", allowed, true);
        if (c == 'x') {
            System.exit(0);
        }
        humanPlaysWithFox = (c == 'f');
        System.out.println("You will play with the " + (humanPlaysWithFox ? "fox" : "hounds"));
    }

    public static void editing() {
        System.out.println("Create starting position: (s) starter default or (e) empty custom");
        char choice = promptChar("Choose (s/e): ", new HashSet<>(Arrays.asList('s', 'e')), false);
        if (choice == 's') {
            // starter board via BoardService factory
            Board starter = BoardService.getStarterBoard(size);
            boardService = new BoardService(starter);
            foxIsOnMove = starter.isFoxOnMove();
            System.out.println("Starter board created.");
            return;
        }

        // empty custom board
        System.out.println("Editing from empty table. Input fox position:");
        Position foxPos = promptPosition("Row (0.." + (size - 1) + "): ", "Col (0.." + (size - 1) + "): ", size);
        List<Position> hounds = new ArrayList<>();
        int houndCount = size / 2;
        for (int i = 1; i <= houndCount; i++) {
            System.out.printf("Input hound %d position:%n", i);
            Position p = promptPosition("Row: ", "Col: ", size);
            hounds.add(p);
        }
        boardService = new BoardService(new Board(size, foxPos, hounds, true));
    }

    /* -------------------- Playing -------------------- */

    public static void playing() {
        System.out.println("The starting board:\n" + boardService.getBoard());
        if (Boolean.TRUE.equals(humanPlaysWithFox)) playWithFox();
        else playWithHounds();
    }

    private static Direction directionByCharSafe(char c) {
        c = Character.toLowerCase(c);
        return switch (c) {
            case 'a' -> Direction.SOUTHWEST;
            case 'q' -> Direction.NORTHWEST;
            case 'd' -> Direction.SOUTHEAST;
            case 'e' -> Direction.NORTHEAST;
            default -> null;
        };
    }

    public static void playWithFox() {
        if (foxIsOnMove == null) foxIsOnMove = true;

        while (true) {
            if (boardService.winFox()) {
                System.out.println("You won!");
                return;
            }
            if (boardService.winHounds()) {
                System.out.println("You lose!");
                return;
            }

            if (foxIsOnMove) {
                // human fox move
                char c = promptChar("\nYour move (a=SW, d=SE, q=NW, e=NE), exit: x : ",
                        new HashSet<>(Arrays.asList('a', 'd', 'q', 'e')), true);
                if (c == 'x') return;
                Direction dir = directionByCharSafe(c);
                if (dir == null) {
                    System.out.println("Invalid direction.");
                    continue;
                }
                // validate move is legal
                List<Move> legal = boardService.determineFoxPossibleMoves();
                boolean allowed = legal.stream().anyMatch(m -> m.getDirection() == dir);
                if (!allowed) {
                    System.out.println("This move is not allowed. Choose another.");
                    continue;
                }
                // create move from current fox position
                Move move = new Move(new Fox(boardService.getBoard().getFoxPosition()), dir);
                boardService.doMove(move);
                foxIsOnMove = false;
            } else {
                // computer hound move
                boardService.doARandomHoundMove();
                foxIsOnMove = true;
            }
            System.out.println("Board now:\n" + boardService.getBoard());
        }
    }

    public static void playWithHounds() {
        if (foxIsOnMove == null) foxIsOnMove = false;

        while (true) {
            if (boardService.winFox()) {
                System.out.println("You lose!");
                return;
            }
            if (boardService.winHounds()) {
                System.out.println("You win!");
                return;
            }

            if (!foxIsOnMove) {
                System.out.println("Which hound is to move? (enter row col, or -1 to exit)");
                int row = promptInt("Row: ", -1, size - 1);
                if (row == -1) return;
                int col = promptInt("Col: ", 0, size - 1);
                Position chosen = new Position(row, col);

                // find whether a hound exists at chosen
                boolean exists = boardService.getBoard().getHoundsPositions().stream()
                        .anyMatch(p -> p.equals(chosen));
                if (!exists) {
                    System.out.println("No hound at that position. Try again.");
                    continue;
                }

                char c = promptChar("Give step direction (a=SW, d=SE), or x to cancel: ",
                        new HashSet<>(Arrays.asList('a', 'd')), true);
                if (c == 'x') continue;
                Direction dir = directionByCharSafe(c);
                if (dir == null) {
                    System.out.println("Invalid direction.");
                    continue;
                }

                // validate move is legal for the chosen hound
                List<Move> legal = boardService.determineHoundsPossibleMoves();
                boolean allowed = legal.stream()
                        .anyMatch(m -> m.getMover().getPosition().equals(chosen) && m.getDirection() == dir);

                if (!allowed) {
                    System.out.println("This hound cannot move in that direction. Try another.");
                    continue;
                }

                Move move = new Move(new Hound(chosen), dir);
                boardService.doMove(move);
                foxIsOnMove = true;
            } else {
                // computer fox move
                boardService.doARandomFoxMove();
                foxIsOnMove = false;
            }

            System.out.println("Board now:\n" + boardService.getBoard());
        }
    }

    /* -------------------- Saving -------------------- */

    private static void saveThePlayedGame() {
        System.out.println("Saving the played game (optional).");
        System.out.print("Please type in a new name (no spaces) or press Enter to skip: ");
        String read = nextLineTrim();
        if (read.isEmpty()) {
            System.out.println("No saving happened.");
            return;
        }
        String name = read.split("\\s+")[0];

        // build table description string
        Board b = boardService.getBoard();
        StringBuilder sb = new StringBuilder();
        for (int r = 0; r < b.getBoardSize(); r++) {
            for (int c = 0; c < b.getBoardSize(); c++) {
                Position foxPos = b.getFoxPosition();
                if (foxPos != null && foxPos.getRow() == r && foxPos.getCol() == c) sb.append('f');
                else if (b.getHoundsPositions().contains(new Position(r, c))) sb.append('h');
                else sb.append('.');
            }
        }
        String tableDesc = sb.toString();

        String insert = "INSERT INTO SavedGameFoxAndHounds (SIZE, NAME, TABLEDESCRIPTION, IS_FOX_ON_MOVE, IS_HUMAN_WITH_FOX) " +
                "VALUES (?, ?, ?, ?, ?);";

        try (Connection conn = DriverManager.getConnection(DbInit.getInMemoryUrl(), "sa", "");
             PreparedStatement pst = conn.prepareStatement(insert)) {

            pst.setInt(1, b.getBoardSize());
            pst.setString(2, name);
            pst.setString(3, tableDesc);
            pst.setInt(4, foxIsOnMove != null && foxIsOnMove ? 1 : 0);
            pst.setInt(5, humanPlaysWithFox != null && humanPlaysWithFox ? 1 : 0);

            int rows = pst.executeUpdate();
            System.out.println("Saved. Rows affected: " + rows);
        } catch (SQLException ex) {
            logger.severe("Saving failed: " + ex.getMessage());
            ex.printStackTrace();
        }
    }
}
