package foxandhounds.play_on_terminal;

import foxandhounds.business_logic.BoardService;
import foxandhounds.db.DbInit;
import foxandhounds.model.*;

import java.sql.*;
import java.util.*;
import java.util.logging.Logger;

import static java.lang.System.in;

/**
 * Terminal-based play interface for the Fox and Hounds game.
 * Adapted to use immutable Board and BoardService.
 * @author valyis
 */
public class PlayOnTerminal {

    static final Logger logger = Logger.getLogger(PlayOnTerminal.class.getName());
    static int size = -1;
    static BoardService boardService = null;
    static Boolean humanPlaysWithFox = null;
    static Scanner scanner = null;
    static boolean isLoadedAGame = false;
    static Boolean foxIsOnMove = null;

    public static void main(String[] args) {
        DbInit.initDb();
        isLoadedAGame = questionForLoading();
        if (!isLoadedAGame) {
            readInSize();
            editing();
        }
        System.out.println("The board to play is: \n" + boardService.getBoard());
        readInSide();
        playing();
        saveThePlayedGame();
    }

    /** Ask if user wants to load from DB */
    public static boolean questionForLoading() {
        scanner = new Scanner(in);
        System.out.println("Do you want to load a saved game from the database? ");
        String read = null;
        char answer = ' ';
        while (!(answer == 'y' || answer == 'n')) {
            System.out.print("Give 'y' or 'n' as answer: \n ");
            read = scanner.nextLine();
            answer = read.toLowerCase().charAt(0);
        }
        if (answer == 'n') {
            return false;
        } else {
            try {
                Class.forName("org.h2.Driver");
            } catch (ClassNotFoundException e) {
                logger.severe("H2 database not found");
            }
            loadAGame();
            return true;
        }
    }

    private static void loadAGame() {
        String queryForAllSavedGames = "SELECT * FROM  SavedGameFoxAndHounds ORDER BY ID;";
        String queryForOneSavedGameByID =
                "SELECT SIZE,NAME,TABLEDESCRIPTION,IS_FOX_ON_MOVE,IS_HUMAN_WITH_FOX " +
                        "FROM  SavedGameFoxAndHounds WHERE ID = ?;";
        int ID = -1;
        int IDMAX = -1;
        try (Connection connection = DriverManager.getConnection(
                DbInit.getInMemoryUrl(), "sa", ""))
                    {
            Statement statement = connection.createStatement();
            ResultSet resultSet = statement.executeQuery(queryForAllSavedGames);
            System.out.println("Here come the names of the saved games:");
            while (resultSet.next()) {
                ID = resultSet.getInt("ID");
                String name = resultSet.getString("NAME");
                System.out.println(ID + " " + name);
            }
            resultSet.close();
            statement.close();
            IDMAX = ID;
            scanner = new Scanner(in);
            ID = -1;
            while (!(1 <= ID && ID <= IDMAX)) {
                System.out.println("Please select an existing ID (the max is: " + IDMAX + ") of a saved game which you will play: ");
                String readLine = scanner.nextLine();
                try {
                    ID = Integer.parseInt(readLine);
                } catch (NumberFormatException nfex) {
                    logger.warning("wrong format for a number");
                }
            }
        } catch (SQLException sqlex) {
            logger.severe("loading of names of saved games from db failed");
        }

        try (Connection connection = DriverManager.getConnection(
                DbInit.getInMemoryUrl(), "sa", "")) {

            PreparedStatement preparedStatement = connection.prepareStatement(queryForOneSavedGameByID);
            preparedStatement.setInt(1, ID);
            ResultSet resultSet2 = preparedStatement.executeQuery();
            resultSet2.next();
            size = resultSet2.getInt("SIZE");
            humanPlaysWithFox = (resultSet2.getInt("IS_HUMAN_WITH_FOX") == 1);
            foxIsOnMove = (resultSet2.getInt("IS_FOX_ON_MOVE") == 1);
            String tableDescription = resultSet2.getString("TABLEDESCRIPTION");

            Position foxPos = null;
            List<Position> houndPositions = new ArrayList<>();
            for (int row = 0; row < size; row++) {
                for (int col = 0; col < size; col++) {
                    char ch = tableDescription.charAt(row * size + col);
                    if (ch == 'f') foxPos = new Position(row, col);
                    if (ch == 'h') houndPositions.add(new Position(row, col));
                }
            }
            boardService = new BoardService(new Board(size, foxPos, houndPositions, foxIsOnMove));
            isLoadedAGame = true;

        } catch (SQLException ex) {
            logger.severe("There is a problem with the chosen ID: " + ex.getSQLState());
        }
    }

    public static void readInSize() {
        scanner = new Scanner(in);
        System.out.print("Give the size of the table as an even integer between 4 and 12: ");
        while (!(size <= 12 && size >= 4 && size % 2 == 0)) {
            try {
                size = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException ex) {
                logger.warning("not integer is given as size");
                System.out.print("Give integer as size \n ");
            }
            if (!(size <= 12 && size >= 4 && size % 2 == 0)) {
                System.out.print("\nGive the size of the table as an even integer between 4 and 12: ");
            } else System.out.print("Ok, the size of the table: " + size + "\n");
        }
    }

    public static void readInSide() {
        if (humanPlaysWithFox == null) {
            scanner = new Scanner(in);
            System.out.print("\nWould you lead fox (f) or hounds (h) or will you exit (x)?: ");
            while (true) {
                String line = scanner.nextLine();
                char c = line.charAt(0);
                if (Arrays.asList('f', 'h', 'x', 'F', 'H', 'X').contains(c)) {
                    switch (Character.toLowerCase(c)) {
                        case 'f':
                            humanPlaysWithFox = true;
                            System.out.println("You will play with the fox");
                            return;
                        case 'h':
                            humanPlaysWithFox = false;
                            System.out.println("You will play with the hounds");
                            return;
                        case 'x':
                            System.exit(0);
                            return;
                    }
                }
                System.out.println("Once again, would you lead fox (f) or hounds (h) or will you exit (x)?: ");
            }
        }
    }

    public static void editing() {
        System.out.println("Editing from empty table.");
        System.out.println("Input row and column coordinates of the fox (0-indexed): ");
        scanner = new Scanner(in);
        int foxRow = scanner.nextInt();
        int foxCol = scanner.nextInt();
        Position foxPos = new Position(foxRow, foxCol);
        List<Position> houndPositions = new ArrayList<>();
        for (int i = 1; i <= size / 2; i++) {
            System.out.println("Input the " + i + ". hound's row and column positions (0-indexed): ");
            int row = scanner.nextInt();
            int col = scanner.nextInt();
            houndPositions.add(new Position(row, col));
        }
        boardService = new BoardService(new Board(size, foxPos, houndPositions, true));
    }

    public static void playing() {
        System.out.println("The starting board: \n" + boardService.getBoard());
        if (humanPlaysWithFox) playWithFox();
        else playWithHounds();
    }

    private static Direction directionByChar(char c) {
        return switch (Character.toLowerCase(c)) {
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
                System.out.print("\nYour move (a/d/q/e), exit: x ");
                char c = scanner.nextLine().charAt(0);
                if (c == 'x') return;
                Move move = new Move(new Fox(boardService.getBoard().getFoxPosition()), directionByChar(c));
                boardService.doMove(move);
                foxIsOnMove = false;
            } else {
                boardService.doARandomHoundMove();
                foxIsOnMove = true;
            }
            System.out.println("The board is now: \n" + boardService.getBoard());
        }
    }

    public static void playWithHounds() {
        if (foxIsOnMove == null) foxIsOnMove = false;
        scanner = new Scanner(in);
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
                System.out.println("Which hound is to move? (row col, -1 to exit)");
                int row = scanner.nextInt();
                if (row == -1) return;
                int col = scanner.nextInt();
                scanner.nextLine();
                System.out.print("Give step direction (a/d): ");
                char c = scanner.nextLine().charAt(0);
                Move move = new Move(new Hound(new Position(row, col)), directionByChar(c));
                boardService.doMove(move);
                foxIsOnMove = true;
            } else {
                boardService.doARandomFoxMove();
                foxIsOnMove = false;
            }
            System.out.println("The board is now: \n" + boardService.getBoard());
        }
    }

    private static void saveThePlayedGame() {
        System.out.println("Saving the played game (if you wish)...");
        try (Connection connection =
                     DriverManager.getConnection(DbInit.getInMemoryUrl(), "sa", "")) {
            System.out.println("Please type in a new name (no spaces) or just press enter to skip:");
            scanner = new Scanner(in);
            String read = scanner.nextLine();
            if (read == null || read.isEmpty()) {
                System.out.println("No saving happened.");
                return;
            }
            String askedName = read.split(" ")[0];
            StringBuilder sb = new StringBuilder();
            for (int r = 0; r < size; r++) {
                for (int c = 0; c < size; c++) {
                    Position foxPos = boardService.getBoard().getFoxPosition();
                    if (foxPos != null && foxPos.getRow() == r && foxPos.getCol() == c) sb.append('f');
                    else if (boardService.getBoard().getHoundsPositions().contains(new Position(r, c))) sb.append('h');
                    else sb.append('.');
                }
            }
            String tableDesc = sb.toString();
            String query = "INSERT INTO SavedGameFoxAndHounds (SIZE,NAME,TABLEDESCRIPTION,IS_FOX_ON_MOVE,IS_HUMAN_WITH_FOX) " +
                    "VALUES (" + size + ",'" + askedName + "','" + tableDesc + "'," +
                    (foxIsOnMove ? 1 : 0) + "," + (humanPlaysWithFox ? 1 : 0) + ");";
            PreparedStatement stmt = connection.prepareStatement(query);
            stmt.executeUpdate();
            System.out.println("Game saved successfully as " + askedName);
        } catch (SQLException sqlex) {
            logger.severe("Saving failed: " + sqlex.getMessage());
        }
    }
}
