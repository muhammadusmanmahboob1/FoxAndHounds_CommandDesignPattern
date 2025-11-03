package foxandhounds.model;


import java.util.Collections;
import java.util.List;

public class Board {
    private final int boardSize;
    private final Position foxPosition;
    private final List<Position> houndsPositions;
    private final boolean isFoxOnMove;

    public Board(int boardSize, Position foxPosition, List<Position> houndsPositions, boolean isFoxOnMove) {
        this.boardSize = boardSize;
        this.foxPosition = foxPosition;
        this.houndsPositions = (houndsPositions == null)
                                    ?null
                                    :Collections.unmodifiableList(List.copyOf(houndsPositions));
        this.isFoxOnMove = isFoxOnMove;
    }

    public int getBoardSize() {
        return boardSize;
    }

    public Position getFoxPosition() {
        return foxPosition;
    }

    public List<Position> getHoundsPositions() {
        return houndsPositions;
    }

    public boolean isFoxOnMove() {
        return isFoxOnMove;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int row = 0; row < boardSize; row++) {
            for (int col = 0; col < boardSize; col++) {
                Position pos = new Position(row, col);

                if (foxPosition != null && foxPosition.equals(pos)) {
                    sb.append("f");
                } else if (houndsPositions != null && houndsPositions.contains(pos)) {
                    sb.append("h");
                } else {
                    sb.append(".");
                }
            }
            sb.append("\n");
        }
        return sb.toString();
    }

}
