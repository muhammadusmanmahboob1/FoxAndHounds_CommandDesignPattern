package foxandhounds.model;

/** A Move is an operator. It is determined by a figure and a direction.
 * 
 * @author valyis
 */
public class Move {

    private final Figure mover;
    private final Direction direction;


    public Move(Figure p_mover, Direction p_direction) {
        mover = p_mover;
        direction = p_direction;
    }

    public Direction getDirection() {
        return direction;
    }

       public Figure getMover() {
        return mover;
    }

       @Override
    public String toString() {
        return "Move{" + "direction=" + direction + ", mover=" + mover + '}';
    }
    
}
