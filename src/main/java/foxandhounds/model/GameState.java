package foxandhounds.model;

import foxandhounds.businesslogic.BoardService;

public class GameState {
    private int size = -1;
    private BoardService boardService = null;
    private Boolean humanPlaysWithFox = null;
    private Boolean foxIsOnMove = null;
    private boolean isLoadedAGame = false;

    // getterek és setterek
    public int getSize() { return size; }
    public void setSize(int size) { this.size = size; }

    public BoardService getBoardService() { return boardService; }
    public void setBoardService(BoardService boardService) { this.boardService = boardService; }

    public Boolean getHumanPlaysWithFox() { return humanPlaysWithFox; }
    public void setHumanPlaysWithFox(Boolean humanPlaysWithFox) { this.humanPlaysWithFox = humanPlaysWithFox; }

    public Boolean getFoxIsOnMove() { return foxIsOnMove; }
    public void setFoxIsOnMove(Boolean foxIsOnMove) { this.foxIsOnMove = foxIsOnMove; }

    public boolean isLoadedAGame() { return isLoadedAGame; }
    public void setLoadedAGame(boolean loadedAGame) { isLoadedAGame = loadedAGame; }
}
