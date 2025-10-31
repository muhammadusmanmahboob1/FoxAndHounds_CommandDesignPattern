package foxandhounds.businesslogic;

import foxandhounds.model.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class BoardService {
    private Board board;
    private final Random random = new Random();

    public BoardService(Board board) {
        this.board = board;
    }

    public Board getBoard() {
        return board;
    }

    /** Move a figure: it sets a new Board instance */
    public void doMove(Move move) {
        Figure fig = move.getMover();
        Direction dir = move.getDirection();
        Position foxPos = board.getFoxPosition();
        List<Position> houndPositions = new ArrayList<>(board.getHoundsPositions());

        if (fig instanceof Fox) {
            foxPos = new Position(fig.getPosition().getRow() + dir.getRowStep(), fig.getPosition().getCol() + dir.getColStep());
        } else if (fig instanceof Hound) {
            Position from = fig.getPosition();
            for (int i = 0; i < houndPositions.size(); i++) {
                if (houndPositions.get(i).equals(from)) {
                    houndPositions.set(i, new Position(from.getRow() + dir.getRowStep(), from.getCol() + dir.getColStep()));
                    break;
                }
            }
        }

        // new Board instance bacause Board is immutable
        board = new Board(board.getBoardSize(), foxPos, houndPositions, !board.isFoxOnMove());
    }

    /** Determine possible fox moves */
    public List<Move> determineFoxPossibleMoves() {
        List<Move> moves = new ArrayList<>();
        Position foxPos = board.getFoxPosition();
        if (foxPos == null) return moves;

        for (Direction dir : Direction.values()) {
            Position newPos = new Position(foxPos.getRow() + dir.getRowStep(), foxPos.getCol() + dir.getColStep());
            if (fits(newPos) && isEmpty(newPos)) {
                // a Move a jelenlegi Fox példányból indul
                moves.add(new Move(new Fox(foxPos), dir));
            }
        }
        return moves;
    }

    /** Determine possible hound moves */
    public List<Move> determineHoundsPossibleMoves() {
        List<Move> moves = new ArrayList<>();
        for (Position hpos : board.getHoundsPositions()) {
            for (Direction dir : List.of(Direction.SOUTHEAST, Direction.SOUTHWEST)) {
                Position newPos = new Position(hpos,dir);
                if (fits(newPos) && isEmpty(newPos)) {
                    moves.add(new Move(new Hound(hpos), dir));
                }
            }
        }
        return moves;
    }

    /** Win conditions */
    public boolean winFox() {
        return board.getFoxPosition().getRow() == 0;
    }

    public boolean winHounds() {
        return !winFox() && determineFoxPossibleMoves().isEmpty();
    }

    /** Random moves */
    public void doARandomFoxMove() {
        List<Move> moves = determineFoxPossibleMoves();
        if (!moves.isEmpty()) {
            Move move = moves.get(random.nextInt(moves.size()));
            doMove(move);
        }
    }

    public void doARandomHoundMove() {
        List<Move> moves = determineHoundsPossibleMoves();
        if (!moves.isEmpty()) {
            Move move = moves.get(random.nextInt(moves.size()));
            doMove(move);
        }
    }

    /** Helpers */
    private boolean fits(Position p) {
        int n = board.getBoardSize();
        return p.getRow() >= 0 && p.getCol() >= 0 && p.getRow() < n && p.getCol() < n;
    }

    private boolean isEmpty(Position p) {
        if (board.getFoxPosition() != null && board.getFoxPosition().equals(p)) return false;
        for (Position hpos : board.getHoundsPositions()) {
            if (hpos.equals(p)) return false;
        }
        return true;
    }

    public static Board getEmptyBoard(int n) {
        return new Board(n, null, new ArrayList<>(), false);
    }

    public static Board getStarterBoard(int n) {
        List<Position> hpos = new ArrayList<>();
        for (int i = 0; i < n; i++) { if(n%2 == 0) hpos.add(new Position(0,i)); }
        return new Board(n, new Position(n-1,n-1), hpos, false);
    }


}
