package foxandhounds.business_logic;

import foxandhounds.model.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class BoardService {
    private  Board board;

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
                        foxPos = new Position(  fig.getPosition().getRow() + dir.getRowStep(),
                                     fig.getPosition().getCol() + dir.getColStep()
                                );

        } else  { // fig instanceOf Hound
            Position houndPos = fig.getPosition();
            for (int i = 0; i < houndPositions.size(); i++) {

                if (houndPos.equals(houndPositions.get(i))) {
                    houndPositions.set(i, new Position(  houndPos.getRow() + dir.getRowStep(),
                                                        houndPos.getCol() + dir.getColStep()
                                                        )
                                        );
                    break;
                }
            }
        }
        board = new Board(board.getBoardSize(), foxPos, houndPositions, !board.isFoxOnMove());
    }

    /** Determine possible fox moves */
    public List<Move> determineFoxPossibleMoves() {
        List<Move> moves = new ArrayList<>();
        Position foxPos = board.getFoxPosition();
        if (foxPos == null) return moves;

        for (Direction dir : Direction.values()) {
            int newRow = foxPos.getRow() + dir.getRowStep();
            int newCol = foxPos.getCol() + dir.getColStep();
            if (fits(newRow) && fits(newCol) && isEmpty(newRow, newCol)) {
                moves.add(new Move(new Fox(new Position(newRow,newCol)), dir));
            }
        }
        return moves;
    }

    /** Determine possible hound moves */
    public List<Move> determineHoundsPossibleMoves() {
        List<Move> moves = new ArrayList<>();
        for (Position hpos : board.getHoundsPositions()) {
            for (Direction dir : List.of(Direction.SOUTHEAST, Direction.SOUTHWEST)) {
                int newRow = hpos.getRow() + dir.getRowStep();
                int newCol = hpos.getCol() + dir.getColStep();
                if (fits(newRow) && fits(newCol) && isEmpty(newRow, newCol)) {
                    moves.add(new Move(new Hound(new Position(newRow,newCol)), dir));
                }
            }
        }
        return moves;
    }

    /** Win conditions */
    public boolean winFox() {
        return board.getFoxPosition().getRow() <= 0;
    }

    public boolean winHounds() {
        return  !winFox()
                    &&
                determineFoxPossibleMoves().isEmpty();
    }

    /** Random moves */
    public void doARandomFoxMove() {
        List<Move> moves = determineFoxPossibleMoves();
        if (!moves.isEmpty()) {
            Move move = moves.get(new Random().nextInt(moves.size()));
            doMove(move);
        }
    }

    public void doARandomHoundMove() {
        List<Move> moves = determineHoundsPossibleMoves();
        if (!moves.isEmpty()) {
            Move move = moves.get(new Random().nextInt(moves.size()));
            doMove(move);
        }
    }

    /** Helpers */
    private boolean fits(int n) {
        return n >= 0 && n < board.getBoardSize();
    }

    private boolean isEmpty(int row, int col) {
        Position foxPos = board.getFoxPosition();
        if (foxPos != null && foxPos.getRow() == row && foxPos.getCol() == col) return false;
        for (Position hpos : board.getHoundsPositions()) {
            if (hpos.getRow() == row && hpos.getCol() == col) return false;
        }
        return true;
    }

    public static Board getEmptyBoard(int n) {
        return new Board(n, null, null, false);
    }

}
