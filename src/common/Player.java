package common;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Player implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String id;
    private String name;
    private List<Ship> ships;
    private boolean[][] board; // true = boat, false = water
    private boolean[][] hits;  // true = impact, false = water
    private boolean ready;
    
    public Player(String id, String name) {
        this.id = id;
        this.name = name;
        this.ships = new ArrayList<>();
        this.board = new boolean[10][10];
        this.hits = new boolean[10][10];
        this.ready = false;
    }
    
    // Getters y Setters
    public String getId() { return id; }
    public String getName() { return name; }
    public List<Ship> getShips() { return ships; }
    public void setShips(List<Ship> ships) { this.ships = ships; }
    public boolean[][] getBoard() { return board; }
    public void setBoard(boolean[][] board) { this.board = board; }
    public boolean[][] getHits() { return hits; }
    public void setHits(boolean[][] hits) { this.hits = hits; }
    public boolean isReady() { return ready; }
    public void setReady(boolean ready) { this.ready = ready; }
    
    public boolean hasShipAt(int x, int y) {
        return x >= 0 && x < 10 && y >= 0 && y < 10 && board[x][y];
    }
    
    public void markHit(int x, int y) {
        if (x >= 0 && x < 10 && y >= 0 && y < 10) {
            hits[x][y] = true;
        }
    }
    
    public boolean areAllShipsSunk() {
        for (Ship ship : ships) {
            if (!ship.isSunk()) {
                return false;
            }
        }
        return true;
    }
}