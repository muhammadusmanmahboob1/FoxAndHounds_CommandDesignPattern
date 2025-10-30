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
}
