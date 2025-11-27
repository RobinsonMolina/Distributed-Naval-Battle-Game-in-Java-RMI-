package client;

import common.*;
import utils.Constants;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.rmi.Naming;
import java.util.List;

public class ClientGUI extends JFrame {
    private GameInterface server;
    private String playerId;
    private String playerName;
    private GameBoard myBoard;
    private GameBoard enemyBoard;
    private ShipPlacementPanel shipPlacement;
    private JPanel gamePanel;
    private JPanel setupPanel;
    private JLabel statusLabel;
    private JLabel turnLabel;
    private Timer gameTimer;

    public ClientGUI() {
        initializeGUI();
        connectToServer();
    }

    private void initializeGUI() {
        setTitle("Batalla Naval - Cliente");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLayout(new BorderLayout());

        // Panel de estado
        JPanel statusPanel = new JPanel(new GridLayout(2, 1));
        statusPanel.setBackground(new Color(25, 25, 40));
        statusLabel = new JLabel("Conectando al servidor...", SwingConstants.CENTER);
        statusLabel.setForeground(Color.WHITE);
        statusLabel.setFont(new Font("Arial", Font.BOLD, 14));

        turnLabel = new JLabel("", SwingConstants.CENTER);
        turnLabel.setForeground(Color.CYAN);
        turnLabel.setFont(new Font("Arial", Font.ITALIC, 12));

        statusPanel.add(statusLabel);
        statusPanel.add(turnLabel);
        add(statusPanel, BorderLayout.NORTH);

        // Panel de configuración (colocación de barcos)
        setupPanel = new JPanel(new BorderLayout());
        setupPanel.setBackground(new Color(30, 30, 50));

        JLabel setupLabel = new JLabel("Coloca tus barcos", SwingConstants.CENTER);
        setupLabel.setForeground(Color.WHITE);
        setupLabel.setFont(new Font("Arial", Font.BOLD, 16));
        setupPanel.add(setupLabel, BorderLayout.NORTH);

        shipPlacement = new ShipPlacementPanel(this);
        setupPanel.add(shipPlacement, BorderLayout.CENTER);

        add(setupPanel, BorderLayout.CENTER);

        // Configuración de ventana
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                disconnect();
                System.exit(0);
            }
        });

        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void connectToServer() {
        try {
            // 1. Conectar al MatchmakingService
            String matchmakingUrl = "rmi://3.15.205.204:1099/MatchmakingService";
            matchmaking.MatchmakingInterface matchmakingService = (matchmaking.MatchmakingInterface) Naming
                    .lookup(matchmakingUrl);

            // 2. Registro del jugador
            playerName = JOptionPane.showInputDialog(this,
                    "Ingresa tu nombre:", "Batalla Naval", JOptionPane.QUESTION_MESSAGE);

            if (playerName == null || playerName.trim().isEmpty()) {
                System.exit(0);
            }

            // 3. Registrarse en matchmaking
            playerId = matchmakingService.registerAndMatch(playerName);
            statusLabel.setText("Registrado como: " + playerName + ". Buscando oponente...");

            // 4. Esperar asignación de servidor (polling)
            new Thread(() -> {
                try {
                    String gameServerUrl = null;
                    while (gameServerUrl == null) {
                        Thread.sleep(1000);
                        gameServerUrl = matchmakingService.getAssignedGameServer(playerId);
                    }

                    final String serverUrl = gameServerUrl;

                    // 5. Conectar al GameServer asignado
                    SwingUtilities.invokeLater(() -> {
                        try {
                            server = (GameInterface) Naming.lookup(serverUrl);
                            statusLabel.setText("Conectado al servidor: " + serverUrl);

                            // Registrar jugador en el GameServer
                            playerId = server.registerPlayer(playerName);

                            // Unirse al juego
                            if (server.joinGame(playerId)) {
                                statusLabel.setText("Oponente encontrado. Coloca tus barcos.");
                                startGameLoop();
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                            JOptionPane.showMessageDialog(this,
                                    "Error conectando al GameServer: " + e.getMessage(),
                                    "Error", JOptionPane.ERROR_MESSAGE);
                            System.exit(1);
                        }
                    });

                } catch (Exception e) {
                    e.printStackTrace();
                }
            }).start();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Error conectando al servidor de matchmaking: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }

    public void onShipsPlaced(List<Ship> ships) {
        try {
            if (server.placeShips(playerId, ships)) {
                statusLabel.setText("Barcos colocados. Esperando al oponente...");
                shipPlacement.setEnabled(false);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Error al colocar barcos. Verifica la configuración.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Error de comunicación: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void startGameLoop() {
        gameTimer = new Timer(1000, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                updateGameState();
            }
        });
        gameTimer.start();
    }

    private void updateGameState() {
        try {
            if (server.isGameReady(playerId) && gamePanel == null) {
                initializeGameBoard();
                statusLabel.setText("¡Juego iniciado!");
            }

            if (server.isGameReady(playerId)) {
                boolean isMyTurn = server.isPlayerTurn(playerId);
                turnLabel.setText(isMyTurn ? "¡TU TURNO!" : "Turno del oponente");
                turnLabel.setForeground(isMyTurn ? Color.GREEN : Color.RED);

                if (enemyBoard != null) {
                    enemyBoard.setEnabled(isMyTurn);
                }

                System.out.println("Jugador " + playerName + " - Es mi turno: " + isMyTurn + " - ID: " + playerId);
            }

            if (server.isGameFinished(playerId)) {
                gameTimer.stop();
                String winner = server.getWinner(playerId);
                boolean won = winner.equals(playerId);

                String message = won ? "¡GANASTE!" : "Perdiste";
                Color color = won ? Color.GREEN : Color.RED;

                statusLabel.setText(message);
                statusLabel.setForeground(color);

                // Mostrar diálogo con opciones
                String[] options = { "Volver a Jugar", "Salir" };
                int choice = JOptionPane.showOptionDialog(this,
                        message + "\n\n¿Qué quieres hacer?",
                        "Fin del juego",
                        JOptionPane.YES_NO_OPTION,
                        won ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE,
                        null, options, options[0]);

                if (choice == 0) { // Volver a jugar
                    restartCompleteGame();
                } else { // Salir o cerrar diálogo
                    disconnect();
                    System.exit(0);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void initializeGameBoard() {
        remove(setupPanel);

        gamePanel = new JPanel(new GridLayout(1, 2, 10, 0));
        gamePanel.setBackground(new Color(25, 25, 40));

        // Tablero propio
        JPanel myBoardPanel = new JPanel(new BorderLayout());
        myBoardPanel.setBackground(new Color(30, 30, 50));
        JLabel myLabel = new JLabel("Tu Tablero", SwingConstants.CENTER);
        myLabel.setForeground(Color.WHITE);
        myLabel.setFont(new Font("Arial", Font.BOLD, 14));
        myBoardPanel.add(myLabel, BorderLayout.NORTH);

        myBoard = new GameBoard(false);
        myBoard.setShips(getCurrentPlayerShips());
        myBoardPanel.add(myBoard, BorderLayout.CENTER);

        // Tablero enemigo
        JPanel enemyBoardPanel = new JPanel(new BorderLayout());
        enemyBoardPanel.setBackground(new Color(30, 30, 50));
        JLabel enemyLabel = new JLabel("Tablero Enemigo", SwingConstants.CENTER);
        enemyLabel.setForeground(Color.WHITE);
        enemyLabel.setFont(new Font("Arial", Font.BOLD, 14));
        enemyBoardPanel.add(enemyLabel, BorderLayout.NORTH);

        enemyBoard = new GameBoard(true);
        enemyBoard.setMoveListener(this::makeMove);
        enemyBoardPanel.add(enemyBoard, BorderLayout.CENTER);

        gamePanel.add(myBoardPanel);
        gamePanel.add(enemyBoardPanel);

        add(gamePanel, BorderLayout.CENTER);
        statusLabel.setText("¡Juego iniciado!");

        revalidate();
        repaint();
    }

    private List<Ship> getCurrentPlayerShips() {
        return shipPlacement.getPlacedShips();
    }

    private void makeMove(int x, int y) {
        try {
            GameResult result = server.makeMove(playerId, new Position(x, y));

            switch (result.getType()) {
                case HIT:
                    enemyBoard.markHit(x, y, true);
                    statusLabel.setText("¡Impacto!");
                    statusLabel.setForeground(Color.GREEN);
                    break;
                case MISS:
                    enemyBoard.markHit(x, y, false);
                    statusLabel.setText("Agua");
                    statusLabel.setForeground(Color.BLUE);
                    break;
                case SUNK:
                    enemyBoard.markHit(x, y, true);
                    statusLabel.setText("¡Barco hundido!");
                    statusLabel.setForeground(Color.ORANGE);
                    break;
                case WIN:
                    enemyBoard.markHit(x, y, true);
                    statusLabel.setText("¡GANASTE!");
                    statusLabel.setForeground(Color.YELLOW);
                    break;
                case ALREADY_SHOT:
                    statusLabel.setText("Ya disparaste ahí");
                    statusLabel.setForeground(Color.GRAY);
                    break;
                case INVALID_MOVE:
                    statusLabel.setText(result.getMessage());
                    statusLabel.setForeground(Color.RED);
                    break;
            }

        } catch (Exception e) {
            e.printStackTrace();
            statusLabel.setText("Error al hacer movimiento");
            statusLabel.setForeground(Color.RED);
        }
    }

    private void disconnect() {
        try {
            if (gameTimer != null) {
                gameTimer.stop();
            }
            if (server != null && playerId != null) {
                server.disconnectPlayer(playerId);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void restartGame() {
        try {
            if (server.restartGame(playerId)) {
                // Reiniciar interfaz del cliente
                remove(gamePanel);
                gamePanel = null;
                myBoard = null;
                enemyBoard = null;

                // Volver al panel de colocación de barcos
                shipPlacement = new ShipPlacementPanel(this);
                setupPanel = new JPanel(new BorderLayout());
                setupPanel.setBackground(new Color(30, 30, 50));

                JLabel setupLabel = new JLabel("Coloca tus barcos - Nueva Partida", SwingConstants.CENTER);
                setupLabel.setForeground(Color.WHITE);
                setupLabel.setFont(new Font("Arial", Font.BOLD, 16));
                setupPanel.add(setupLabel, BorderLayout.NORTH);
                setupPanel.add(shipPlacement, BorderLayout.CENTER);

                add(setupPanel, BorderLayout.CENTER);

                statusLabel.setText("Nueva partida - Coloca tus barcos");
                statusLabel.setForeground(Color.WHITE);
                turnLabel.setText("");

                revalidate();
                repaint();

                // Reiniciar el timer
                startGameLoop();
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Error al reiniciar: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void restartCompleteGame() {
        try {
            // Desconectar del servidor actual
            disconnect();

            // Limpiar completamente la interfaz
            getContentPane().removeAll();

            // Reinicializar variables
            server = null;
            playerId = null;
            playerName = null;
            myBoard = null;
            enemyBoard = null;
            shipPlacement = null;
            gamePanel = null;
            setupPanel = null;

            if (gameTimer != null) {
                gameTimer.stop();
                gameTimer = null;
            }

            // Reinicializar la GUI completa
            initializeGUI();

            // Reconectar al servidor
            Timer reconnectTimer = new Timer(1000, e -> {
                try {
                    connectToServer();
                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(this,
                            "Error al reconectar: " + ex.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            });
            reconnectTimer.setRepeats(false);
            reconnectTimer.start();

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Error al reiniciar: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}