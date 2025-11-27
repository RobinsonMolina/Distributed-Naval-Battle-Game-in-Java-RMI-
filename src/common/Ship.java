package common;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Ship implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String name;
    private int size;
    private List<Position> positions;
    private List<Position> hits;
    
    public Ship(String name, int size) {
        this.name = name;
        this.size = size;
        this.positions = new ArrayList<>();
        this.hits = new ArrayList<>();
    }
    
    // Getters y Setters
    public String getName() { return name; }
    public int getSize() { return size; }
    public List<Position> getPositions() { return positions; }
    public void setPositions(List<Position> positions) { this.positions = positions; }
    public List<Position> getHits() { return hits; }
    
    public void addHit(Position position) {
        if (positions.contains(position) && !hits.contains(position)) {
            hits.add(position);
        }
    }
    
    public boolean isSunk() {
        return hits.size() == size;
    }
    
    public boolean occupiesPosition(Position position) {
        return positions.contains(position);
    }
}