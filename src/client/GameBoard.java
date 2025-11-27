package client;

import common.Position;
import common.Ship;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class GameBoard extends JPanel {
    private static final int BOARD_SIZE = 10;
    private static final int CELL_SIZE = 40;
    
    private JButton[][] cells;
    private boolean isEnemyBoard;
    private boolean[][] ships;
    private boolean[][] hits;
    private boolean[][] misses;
    private MoveListener moveListener;
    
    public interface MoveListener {
        void onMove(int x, int y);
    }
    
    public GameBoard(boolean isEnemyBoard) {
        this.isEnemyBoard = isEnemyBoard;
        this.ships = new boolean[BOARD_SIZE][BOARD_SIZE];
        this.hits = new boolean[BOARD_SIZE][BOARD_SIZE];
        this.misses = new boolean[BOARD_SIZE][BOARD_SIZE];
        
        initializeBoard();
    }
    
    private void initializeBoard() {
        setLayout(new GridLayout(BOARD_SIZE + 1, BOARD_SIZE + 1, 1, 1));
        setBackground(new Color(20, 20, 35));
        cells = new JButton[BOARD_SIZE][BOARD_SIZE];
        
        // Empty upper left corner
        JLabel corner = new JLabel("");
        corner.setOpaque(true);
        corner.setBackground(new Color(40, 40, 60));
        add(corner);
        
        // Column numbers
        for (int j = 0; j < BOARD_SIZE; j++) {
            JLabel colLabel = new JLabel(String.valueOf(j + 1), SwingConstants.CENTER);
            colLabel.setForeground(Color.WHITE);
            colLabel.setFont(new Font("Arial", Font.BOLD, 12));
            colLabel.setOpaque(true);
            colLabel.setBackground(new Color(40, 40, 60));
            add(colLabel);
        }
        
        // Rows with letters and cells
        for (int i = 0; i < BOARD_SIZE; i++) {
            // Letra de fila
            JLabel rowLabel = new JLabel(String.valueOf((char)('A' + i)), SwingConstants.CENTER);
            rowLabel.setForeground(Color.WHITE);
            rowLabel.setFont(new Font("Arial", Font.BOLD, 12));
            rowLabel.setOpaque(true);
            rowLabel.setBackground(new Color(40, 40, 60));
            add(rowLabel);
            
            // Row cells
            for (int j = 0; j < BOARD_SIZE; j++) {
                JButton cell = new JButton();
                cell.setPreferredSize(new Dimension(CELL_SIZE, CELL_SIZE));
                cell.setBackground(new Color(70, 130, 180)); // Ocean blue
                cell.setBorder(BorderFactory.createLineBorder(new Color(30, 60, 90), 1));
                cell.setFocusPainted(false);
                
                final int row = i;
                final int col = j;
                
                if (isEnemyBoard) {
                    cell.addMouseListener(new MouseAdapter() {
                        @Override
                        public void mouseEntered(MouseEvent e) {
                            if (cell.isEnabled() && !hits[row][col] && !misses[row][col]) {
                                cell.setBackground(new Color(100, 150, 200));
                            }
                        }
                        
                        @Override
                        public void mouseExited(MouseEvent e) {
                            if (cell.isEnabled() && !hits[row][col] && !misses[row][col]) {
                                cell.setBackground(new Color(70, 130, 180));
                            }
                        }
                        
                        @Override
                        public void mouseClicked(MouseEvent e) {
                            if (cell.isEnabled() && moveListener != null && 
                                !hits[row][col] && !misses[row][col]) {
                                moveListener.onMove(row, col);
                            }
                        }
                    });
                }
                
                cells[i][j] = cell;
                add(cell);
            }
        }
    }
    
    public void setShips(List<Ship> shipList) {
        if (shipList == null) return;
        
        // Clean previous boats
        for (int i = 0; i < BOARD_SIZE; i++) {
            for (int j = 0; j < BOARD_SIZE; j++) {
                ships[i][j] = false;
            }
        }
        
        // Marking new vessel positions
        for (Ship ship : shipList) {
            for (Position pos : ship.getPositions()) {
                if (pos.getX() >= 0 && pos.getX() < BOARD_SIZE && 
                    pos.getY() >= 0 && pos.getY() < BOARD_SIZE) {
                    ships[pos.getX()][pos.getY()] = true;
                }
            }
        }
        
        updateDisplay();
    }
    
    public void markHit(int x, int y, boolean isHit) {
        if (x >= 0 && x < BOARD_SIZE && y >= 0 && y < BOARD_SIZE) {
            if (isHit) {
                hits[x][y] = true;
            } else {
                misses[x][y] = true;
            }
            updateCell(x, y);
        }
    }
    
    private void updateDisplay() {
        for (int i = 0; i < BOARD_SIZE; i++) {
            for (int j = 0; j < BOARD_SIZE; j++) {
                updateCell(i, j);
            }
        }
    }
    
    private void updateCell(int i, int j) {
        JButton cell = cells[i][j];
        
        if (hits[i][j]) {
            cell.setBackground(Color.RED);
            cell.setText("X");
            cell.setForeground(Color.WHITE);
            cell.setFont(new Font("Arial", Font.BOLD, 16));
        } else if (misses[i][j]) {
            cell.setBackground(new Color(100, 100, 100));
            cell.setText("•");
            cell.setForeground(Color.WHITE);
            cell.setFont(new Font("Arial", Font.BOLD, 16));
        } else if (!isEnemyBoard && ships[i][j]) {
            cell.setBackground(new Color(60, 60, 60)); // Barco propio
            cell.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));
        } else {
            cell.setBackground(new Color(70, 130, 180));
            cell.setText("");
            cell.setBorder(BorderFactory.createLineBorder(new Color(30, 60, 90), 1));
        }
    }
    
    public void setMoveListener(MoveListener listener) {
        this.moveListener = listener;
    }
    
    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        for (int i = 0; i < BOARD_SIZE; i++) {
            for (int j = 0; j < BOARD_SIZE; j++) {
                cells[i][j].setEnabled(enabled);
            }
        }
    }
}