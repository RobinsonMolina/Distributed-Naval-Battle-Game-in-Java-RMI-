package common;

import java.io.Serializable;

public class GameState implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String currentTurn;
    private boolean gameStarted;
    private boolean gameFinished;
    private String winner;
    private Player opponent;
    private boolean[][] opponentHits;
    
    public GameState() {
        this.opponentHits = new boolean[10][10];
    }
    
    // Getters y Setters
    public String getCurrentTurn() { return currentTurn; }
    public void setCurrentTurn(String currentTurn) { this.currentTurn = currentTurn; }
    public boolean isGameStarted() { return gameStarted; }
    public void setGameStarted(boolean gameStarted) { this.gameStarted = gameStarted; }
    public boolean isGameFinished() { return gameFinished; }
    public void setGameFinished(boolean gameFinished) { this.gameFinished = gameFinished; }
    public String getWinner() { return winner; }
    public void setWinner(String winner) { this.winner = winner; }
    public Player getOpponent() { return opponent; }
    public void setOpponent(Player opponent) { this.opponent = opponent; }
    public boolean[][] getOpponentHits() { return opponentHits; }
    public void setOpponentHits(boolean[][] opponentHits) { this.opponentHits = opponentHits; }
}