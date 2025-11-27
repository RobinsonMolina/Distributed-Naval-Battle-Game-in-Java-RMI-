package client;

import common.Position;
import common.Ship;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

public class ShipPlacementPanel extends JPanel {
    private static final int BOARD_SIZE = 10;
    private static final int CELL_SIZE = 35;

    private JButton[][] cells;
    private boolean[][] occupied;
    private ClientGUI parent;
    private List<Ship> ships;
    private Ship currentShip;
    private boolean isHorizontal = true;
    private JLabel instructionLabel;
    private JButton rotateButton;
    private JButton confirmButton;
    private JList<String> shipList;
    private DefaultListModel<String> shipListModel;

    // Vessel configuration
    private String[] shipNames = { "Portaaviones", "Acorazado", "Crucero", "Submarino", "Destructor" };
    private int[] shipSizes = { 5, 4, 3, 2, 2 };
    private int currentShipIndex = 0;

    public ShipPlacementPanel(ClientGUI parent) {
        this.parent = parent;
        this.occupied = new boolean[BOARD_SIZE][BOARD_SIZE];
        this.ships = new ArrayList<>();

        initializePanel();
    }

    private void initializePanel() {
        setLayout(new BorderLayout());
        setBackground(new Color(30, 30, 50));

        // Instruction panel and controls
        JPanel controlPanel = new JPanel(new BorderLayout());
        controlPanel.setBackground(new Color(30, 30, 50));

        // Instructions
        instructionLabel = new JLabel(
                "Coloca tu " + shipNames[currentShipIndex] + " (" + shipSizes[currentShipIndex] + " celdas)",
                SwingConstants.CENTER);
        instructionLabel.setForeground(Color.WHITE);
        instructionLabel.setFont(new Font("Arial", Font.BOLD, 14));
        controlPanel.add(instructionLabel, BorderLayout.NORTH);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setBackground(new Color(30, 30, 50));

        rotateButton = new JButton("Rotar (Horizontal)");
        rotateButton.setBackground(new Color(70, 130, 180));
        rotateButton.setForeground(Color.WHITE);
        rotateButton.setFocusPainted(false);
        rotateButton.addActionListener(e -> {
            isHorizontal = !isHorizontal;
            rotateButton.setText("Rotar (" + (isHorizontal ? "Horizontal" : "Vertical") + ")");
        });

        confirmButton = new JButton("Confirmar Posición");
        confirmButton.setBackground(new Color(50, 150, 50));
        confirmButton.setForeground(Color.WHITE);
        confirmButton.setFocusPainted(false);
        confirmButton.setEnabled(false);
        confirmButton.addActionListener(this::confirmShipPlacement);

        buttonPanel.add(rotateButton);
        buttonPanel.add(confirmButton);
        controlPanel.add(buttonPanel, BorderLayout.CENTER);

        // List of vessels
        shipListModel = new DefaultListModel<>();
        for (int i = 0; i < shipNames.length; i++) {
            shipListModel.addElement((i == 0 ? "► " : "   ") + shipNames[i] + " (" + shipSizes[i] + ")");
        }

        shipList = new JList<>(shipListModel);
        shipList.setBackground(new Color(40, 40, 60));
        shipList.setForeground(Color.WHITE);
        shipList.setSelectionBackground(new Color(70, 130, 180));

        JScrollPane shipListScroll = new JScrollPane(shipList);
        shipListScroll.setPreferredSize(new Dimension(200, 150));
        controlPanel.add(shipListScroll, BorderLayout.SOUTH);

        add(controlPanel, BorderLayout.WEST);

        // Placement board
        JPanel boardPanel = new JPanel();
        boardPanel.setLayout(new GridLayout(BOARD_SIZE + 1, BOARD_SIZE + 1, 1, 1));
        boardPanel.setBackground(new Color(20, 20, 35));

        cells = new JButton[BOARD_SIZE][BOARD_SIZE];

        // Empty upper left corner
        JLabel corner = new JLabel("");
        corner.setOpaque(true);
        corner.setBackground(new Color(40, 40, 60));
        boardPanel.add(corner);

        // Column numbers
        for (int j = 0; j < BOARD_SIZE; j++) {
            JLabel colLabel = new JLabel(String.valueOf(j + 1), SwingConstants.CENTER);
            colLabel.setForeground(Color.WHITE);
            colLabel.setFont(new Font("Arial", Font.BOLD, 10));
            colLabel.setOpaque(true);
            colLabel.setBackground(new Color(40, 40, 60));
            boardPanel.add(colLabel);
        }

        // Rows with letters and cells
        for (int i = 0; i < BOARD_SIZE; i++) {
            // Letra de fila
            JLabel rowLabel = new JLabel(String.valueOf((char) ('A' + i)), SwingConstants.CENTER);
            rowLabel.setForeground(Color.WHITE);
            rowLabel.setFont(new Font("Arial", Font.BOLD, 10));
            rowLabel.setOpaque(true);
            rowLabel.setBackground(new Color(40, 40, 60));
            boardPanel.add(rowLabel);

            // Row cells
            for (int j = 0; j < BOARD_SIZE; j++) {
                JButton cell = new JButton();
                cell.setPreferredSize(new Dimension(CELL_SIZE, CELL_SIZE));
                cell.setBackground(new Color(70, 130, 180));
                cell.setBorder(BorderFactory.createLineBorder(new Color(30, 60, 90), 1));
                cell.setFocusPainted(false);

                final int row = i;
                final int col = j;

                cell.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        if (currentShipIndex < shipNames.length) {
                            highlightShipPlacement(row, col, true);
                        }
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        if (currentShipIndex < shipNames.length) {
                            clearHighlight();
                        }
                    }

                    @Override
                    public void mouseClicked(MouseEvent e) {
                        if (currentShipIndex < shipNames.length) {
                            selectShipPosition(row, col);
                        }
                    }
                });

                cells[i][j] = cell;
                boardPanel.add(cell);
            }
        }

        add(boardPanel, BorderLayout.CENTER);
    }

    private void highlightShipPlacement(int startX, int startY, boolean highlight) {
        if (currentShipIndex >= shipNames.length)
            return;

        int shipSize = shipSizes[currentShipIndex];
        boolean canPlace = canPlaceShip(startX, startY, shipSize, isHorizontal);

        for (int i = 0; i < shipSize; i++) {
            int x = isHorizontal ? startX : startX + i;
            int y = isHorizontal ? startY + i : startY;

            if (x >= 0 && x < BOARD_SIZE && y >= 0 && y < BOARD_SIZE) {
                if (highlight) {
                    cells[x][y].setBackground(canPlace ? new Color(100, 200, 100) : new Color(200, 100, 100));
                } else {
                    cells[x][y].setBackground(occupied[x][y] ? new Color(60, 60, 60) : new Color(70, 130, 180));
                }
            }
        }
    }

    private void clearHighlight() {
        for (int i = 0; i < BOARD_SIZE; i++) {
            for (int j = 0; j < BOARD_SIZE; j++) {
                cells[i][j].setBackground(occupied[i][j] ? new Color(60, 60, 60) : new Color(70, 130, 180));
            }
        }
    }

    private void selectShipPosition(int startX, int startY) {
        if (currentShipIndex >= shipNames.length)
            return;

        int shipSize = shipSizes[currentShipIndex];

        if (canPlaceShip(startX, startY, shipSize, isHorizontal)) {
            // Create the boat
            currentShip = new Ship(shipNames[currentShipIndex], shipSize);
            List<Position> positions = new ArrayList<>();

            for (int i = 0; i < shipSize; i++) {
                int x = isHorizontal ? startX : startX + i;
                int y = isHorizontal ? startY + i : startY;
                positions.add(new Position(x, y));
            }

            currentShip.setPositions(positions);
            confirmButton.setEnabled(true);
        }
    }

    private void confirmShipPlacement(ActionEvent e) {
        if (currentShip == null)
            return;

        // Mark cells as occupied
        for (Position pos : currentShip.getPositions()) {
            occupied[pos.getX()][pos.getY()] = true;
            cells[pos.getX()][pos.getY()].setBackground(new Color(60, 60, 60));
            cells[pos.getX()][pos.getY()].setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));
        }

        ships.add(currentShip);
        currentShip = null;
        currentShipIndex++;
        confirmButton.setEnabled(false);

        // Update vessel list
        updateShipList();

        if (currentShipIndex >= shipNames.length) {
            // All boats positioned
            instructionLabel.setText("¡Todos los barcos colocados!");
            rotateButton.setEnabled(false);

            JButton startButton = new JButton("Iniciar Juego");
            startButton.setBackground(new Color(50, 150, 50));
            startButton.setForeground(Color.WHITE);
            startButton.setFocusPainted(false);
            startButton.addActionListener(ev -> parent.onShipsPlaced(ships));

            JPanel buttonPanel = (JPanel) rotateButton.getParent();
            buttonPanel.removeAll();
            buttonPanel.add(startButton);
            buttonPanel.revalidate();
            buttonPanel.repaint();
        } else {
            instructionLabel.setText(
                    "Coloca tu " + shipNames[currentShipIndex] + " (" + shipSizes[currentShipIndex] + " celdas)");
        }
    }

    private void updateShipList() {
        shipListModel.clear();
        for (int i = 0; i < shipNames.length; i++) {
            String prefix = (i < currentShipIndex) ? "✓ " : (i == currentShipIndex) ? "► " : "   ";
            shipListModel.addElement(prefix + shipNames[i] + " (" + shipSizes[i] + ")");
        }
    }

    private boolean canPlaceShip(int startX, int startY, int size, boolean horizontal) {
        for (int i = 0; i < size; i++) {
            int x = horizontal ? startX : startX + i;
            int y = horizontal ? startY + i : startY;

            if (x < 0 || x >= BOARD_SIZE || y < 0 || y >= BOARD_SIZE || occupied[x][y]) {
                return false;
            }
        }
        return true;
    }

    public List<Ship> getPlacedShips() {
        return new ArrayList<>(ships);
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        rotateButton.setEnabled(enabled);
        confirmButton.setEnabled(enabled);
        for (int i = 0; i < BOARD_SIZE; i++) {
            for (int j = 0; j < BOARD_SIZE; j++) {
                cells[i][j].setEnabled(enabled);
            }
        }
    }
}