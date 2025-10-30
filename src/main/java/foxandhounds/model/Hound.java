
package foxandhounds.model;

public class Hound implements Figure {
    private final Position position;

    public Hound(Position position) {
        this.position = position;
    }

    @Override
    public Position getPosition() { return position; }


    public Hound move(Direction dir) {
        return new Hound(
                new Position(  getPosition().getRow() + dir.getRowStep(),
                        getPosition().getCol() + dir.getColStep()
                )
        );
    }

    @Override
    public String toString() {
        return "Hound{" + "row=" + getPosition().getRow() + ", col=" + getPosition().getCol() + '}';
    }
}