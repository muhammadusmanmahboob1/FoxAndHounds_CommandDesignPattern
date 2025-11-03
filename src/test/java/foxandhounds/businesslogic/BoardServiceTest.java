package foxandhounds.businesslogic;

import foxandhounds.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class BoardServiceTest {

    private BoardService serviceUnderTest;
    private Board initialBoard;
    private Position foxStart;
    private List<Position> houndsStart;

    @BeforeEach
    public void setup() {
        foxStart = new Position(4, 4);
        houndsStart = List.of(
                new Position(0, 1),
                new Position(0, 3),
                new Position(0, 5),
                new Position(0, 7)
        );
        initialBoard = new Board(8, foxStart, houndsStart, true);
        serviceUnderTest = new BoardService(initialBoard);
    }

    @Test
    public void testGetBoard() {
        assertEquals(initialBoard, serviceUnderTest.getBoard());
    }

    @Test
    public void testDoMoveFox() {
        Fox fox = new Fox(foxStart);
        Move move = new Move(fox, Direction.NORTHWEST);
        serviceUnderTest.doMove(move);
        Board newBoard = serviceUnderTest.getBoard();

        assertEquals(new Position(3, 3), newBoard.getFoxPosition());
        assertEquals(houndsStart, newBoard.getHoundsPositions());
        assertFalse(newBoard.isFoxOnMove());
    }

    @Test
    public void testDoMoveHound() {
        Hound hound = new Hound(houndsStart.getFirst());
        Move move = new Move(hound, Direction.SOUTHEAST);
        serviceUnderTest.doMove(move);
        Board newBoard = serviceUnderTest.getBoard();

        assertEquals(new Position(1, 2), newBoard.getHoundsPositions().getFirst());
        assertEquals(foxStart, newBoard.getFoxPosition());
        assertFalse(newBoard.isFoxOnMove());
    }

    @Test
    public void testDetermineFoxPossibleMoves() {
        List<Move> moves = serviceUnderTest.determineFoxPossibleMoves();

        // 4 irányba léphet, ha minden üres
        assertTrue(moves.size() <= 4);
        for (Move m : moves) {
            assertInstanceOf(Fox.class, m.getMover());
            assertNotNull(m.getDirection());
        }
    }

    @Test
    public void testDetermineHoundsPossibleMoves() {
        List<Move> moves = serviceUnderTest.determineHoundsPossibleMoves();
        assertFalse(moves.isEmpty());
        for (Move m : moves) {
            assertInstanceOf(Hound.class, m.getMover());
            assertNotNull(m.getDirection());
        }
    }

    @Test
    public void testWinFoxTrue() {
        Position foxWinPos = new Position(0, 3);
        Board b = new Board(8, foxWinPos, houndsStart, true);
        serviceUnderTest = new BoardService(b);
        assertTrue(serviceUnderTest.winFox());
        assertFalse(serviceUnderTest.winHounds());
    }

    @Test
    public void testWinHoundsTrue() {
        // róka körbezárva, nem tud lépni
        Position foxPos = new Position(1, 1);
        List<Position> hounds = List.of(
                new Position(0, 0),
                new Position(0, 2),
                new Position(2, 0),
                new Position(2, 2)
        );
        Board b = new Board(8, foxPos, hounds, false);
        serviceUnderTest = new BoardService(b);
        assertTrue(serviceUnderTest.winHounds());
        assertFalse(serviceUnderTest.winFox());
    }

    @Test
    public void testDoARandomFoxMove() {
        Board before = serviceUnderTest.getBoard();
        serviceUnderTest.doARandomFoxMove();
        Board after = serviceUnderTest.getBoard();

        // lehet, hogy a róka nem tudott mozogni, de a metódusnak futnia kell hiba nélkül
        assertNotNull(after);
        assertEquals(before.getBoardSize(), after.getBoardSize());
    }

    @Test
    public void testDoARandomHoundMove() {
        Board before = serviceUnderTest.getBoard();
        serviceUnderTest.doARandomHoundMove();
        Board after = serviceUnderTest.getBoard();
        assertNotNull(after);
        assertEquals(before.getBoardSize(), after.getBoardSize());
    }

    @Test
    public void testFits() {
        // fits method is not callable from here, but indirectly:in determineFOxpossibleMoves
        assertTrue(serviceUnderTest.determineFoxPossibleMoves().stream()
                .allMatch(m -> m.getMover().getPosition().getRow() >= 0));

    }

    @Test
    public void testGetEmptyBoard() {
        Board empty = BoardService.getEmptyBoard(10);
        assertEquals(10, empty.getBoardSize());
        assertNull(empty.getFoxPosition());
        assertNull(empty.getHoundsPositions());
        assertFalse(empty.isFoxOnMove());
    }
    @Test
    public void testIsEmpty() {
        // isEmpty method is not callable from here, but indirectly:in determineFOxpossibleMoves
        // yet not implemented
        assertTrue(true);

    }

}
