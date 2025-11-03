package foxandhounds.model;

import foxandhounds.businesslogic.BoardService;

/**
 * Represents the entire runtime state of the Fox and Hounds application.
 * This object is mutable and is updated by user commands and the game engine.
 */
public class GameState {

    /** Current phase of the game flow */
    private GamePhase phase = GamePhase.EDIT;

    /** Board size chosen or loaded */
    private int size = -1;

    /** Logic service operating on the immutable Board */
    private BoardService boardService;

    /** True if the user plays with the fox, false for hounds, null before choice */
    private Boolean humanPlaysWithFox = null;

    /** True if a saved game was loaded from the DB */
    private boolean loadedAGame = false;

    /** Indicates who is on move; null until determined */
    private Boolean foxIsOnMove = null;

    /** Set to true when the EXIT command is issued */
    private boolean exitRequested = false;


    // ===== Constructors =====

    public GameState() { }

    // ===== Phase handling =====

    public GamePhase getPhase() {
        return phase;
    }

    public void setPhase(GamePhase phase) {
        this.phase = phase;
    }

    // ===== Board size =====

    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        this.size = size;
    }

    // ===== Board service =====

    public BoardService getBoardService() {
        return boardService;
    }

    public void setBoardService(BoardService boardService) {
        this.boardService = boardService;
    }

    // ===== User side choice =====

    public Boolean getHumanPlaysWithFox() {
        return humanPlaysWithFox;
    }

    public void setHumanPlaysWithFox(Boolean humanPlaysWithFox) {
        this.humanPlaysWithFox = humanPlaysWithFox;
    }

    // ===== Game loaded? =====

    public boolean isLoadedAGame() {
        return loadedAGame;
    }

    public void setLoadedAGame(boolean loadedAGame) {
        this.loadedAGame = loadedAGame;
    }

    // ===== Who is on move =====

    public Boolean getFoxIsOnMove() {
        return foxIsOnMove;
    }

    public void setFoxIsOnMove(Boolean foxIsOnMove) {

        this.foxIsOnMove = foxIsOnMove;
    }

    // ===== Exit handling =====

    public boolean isExitRequested() {
        return exitRequested;
    }

    public void setExitRequested(boolean exitRequested) {
        this.exitRequested = exitRequested;
    }

    public void setFoxOnMove(boolean b) {
        foxIsOnMove = b;
    }
}
