package foxandhounds.model;

public class Fox implements Figure {
    private final Position position;

    public Fox(Position position) {
        this.position = position;
    }

    @Override
    public Position getPosition() { return position; }


    public Fox move(Direction dir) {
        return new Fox(
                    new Position(  getPosition().getRow() + dir.getRowStep(),
                                    getPosition().getCol() + dir.getColStep()
                    )
            );
    }

    @Override
    public String toString() {
        return "Fox{" + "row=" + getPosition().getRow() + ", col=" + getPosition().getCol() + '}';
    }
}
