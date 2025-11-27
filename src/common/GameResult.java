package common;

import java.io.Serializable;

public class GameResult implements Serializable {
    private static final long serialVersionUID = 1L;
    
    public enum ResultType {
        HIT, MISS, SUNK, WIN, INVALID_MOVE, ALREADY_SHOT
    }
    
    private ResultType type;
    private String message;
    private Position position;
    private Ship sunkShip;
    
    public GameResult(ResultType type, String message) {
        this.type = type;
        this.message = message;
    }
    
    public GameResult(ResultType type, String message, Position position) {
        this.type = type;
        this.message = message;
        this.position = position;
    }
    
    // Getters y Setters
    public ResultType getType() { return type; }
    public String getMessage() { return message; }
    public Position getPosition() { return position; }
    public Ship getSunkShip() { return sunkShip; }
    public void setSunkShip(Ship sunkShip) { this.sunkShip = sunkShip; }
}