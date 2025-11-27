package server;

import common.*;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class GameServerImpl extends UnicastRemoteObject implements GameInterface {
    private static final long serialVersionUID = 1L;

    private Map<String, Player> players;
    private Map<String, GameSession> sessions;
    private List<String> waitingPlayers;

    public GameServerImpl() throws RemoteException {
        super(1099);
        this.players = new ConcurrentHashMap<>();
        this.sessions = new ConcurrentHashMap<>();
        this.waitingPlayers = new ArrayList<>();
    }

    @Override
    public synchronized String registerPlayer(String playerName) throws RemoteException {
        String playerId = UUID.randomUUID().toString();
        Player player = new Player(playerId, playerName);
        players.put(playerId, player);
        System.out.println("Jugador registrado: " + playerName + " (ID: " + playerId + ")");
        return playerId;
    }

    @Override
    public synchronized boolean joinGame(String playerId) throws RemoteException {
        if (!players.containsKey(playerId)) {
            return false;
        }

        if (waitingPlayers.contains(playerId)) {
            return true;
        }

        if (waitingPlayers.isEmpty()) {
            waitingPlayers.add(playerId);
            System.out.println("Jugador " + players.get(playerId).getName() + " esperando oponente...");
            return true;
        } else {
            String player1Id = waitingPlayers.remove(0);
            String player2Id = playerId;

            GameSession session = new GameSession(players.get(player1Id), players.get(player2Id));
            sessions.put(player1Id, session);
            sessions.put(player2Id, session);

            System.out.println("Partida creada entre " + players.get(player1Id).getName() +
                    " y " + players.get(player2Id).getName());
            return true;
        }
    }

    @Override
    public GameState getGameState(String playerId) throws RemoteException {
        GameSession session = sessions.get(playerId);
        if (session == null) {
            return new GameState();
        }
        return session.getGameState(playerId);
    }

    @Override
    public boolean placeShips(String playerId, List<Ship> ships) throws RemoteException {
        Player player = players.get(playerId);
        if (player == null)
            return false;

        // Validate vessel positioning
        if (!validateShipPlacement(ships)) {
            return false;
        }

        // Update player's board
        boolean[][] board = new boolean[10][10];
        for (Ship ship : ships) {
            for (Position pos : ship.getPositions()) {
                board[pos.getX()][pos.getY()] = true;
            }
        }

        player.setShips(ships);
        player.setBoard(board);
        player.setReady(true);

        System.out.println("Barcos colocados para: " + player.getName());
        return true;
    }

    private boolean validateShipPlacement(List<Ship> ships) {
        // Validate that there are exactly 5 boats
        if (ships.size() != 5)
            return false;

        // Validate sizes: 1 out of 5, 1 out of 4, 1 out of 3, 2 out of 2
        int[] sizes = { 0, 0, 0, 0, 0, 0 }; // index = size, value = quantity
        for (Ship ship : ships) {
            if (ship.getSize() < 2 || ship.getSize() > 5)
                return false;
            sizes[ship.getSize()]++;
        }

        if (sizes[5] != 1 || sizes[4] != 1 || sizes[3] != 1 || sizes[2] != 2) {
            return false;
        }

        // Validate that they do not overlap
        boolean[][] occupied = new boolean[10][10];
        for (Ship ship : ships) {
            for (Position pos : ship.getPositions()) {
                if (pos.getX() < 0 || pos.getX() >= 10 || pos.getY() < 0 || pos.getY() >= 10) {
                    return false;
                }
                if (occupied[pos.getX()][pos.getY()]) {
                    return false;
                }
                occupied[pos.getX()][pos.getY()] = true;
            }
        }

        return true;
    }

    @Override
    public boolean areShipsPlaced(String playerId) throws RemoteException {
        Player player = players.get(playerId);
        return player != null && player.isReady();
    }

    @Override
    public GameResult makeMove(String playerId, Position position) throws RemoteException {
        GameSession session = sessions.get(playerId);
        if (session == null) {
            return new GameResult(GameResult.ResultType.INVALID_MOVE, "No hay sesión activa");
        }

        return session.processMove(playerId, position);
    }

    @Override
    public boolean isGameReady(String playerId) throws RemoteException {
        GameSession session = sessions.get(playerId);
        return session != null && session.isGameReady();
    }

    @Override
    public boolean isPlayerTurn(String playerId) throws RemoteException {
        GameSession session = sessions.get(playerId);
        return session != null && session.isPlayerTurn(playerId);
    }

    @Override
    public boolean isGameFinished(String playerId) throws RemoteException {
        GameSession session = sessions.get(playerId);
        return session != null && session.isGameFinished();
    }

    @Override
    public String getWinner(String playerId) throws RemoteException {
        GameSession session = sessions.get(playerId);
        return session != null ? session.getWinner() : null;
    }

    @Override
    public void disconnectPlayer(String playerId) throws RemoteException {
        players.remove(playerId);
        sessions.remove(playerId);
        waitingPlayers.remove(playerId);
        System.out.println("Jugador desconectado: " + playerId);
    }

    @Override
    public boolean restartGame(String playerId) throws RemoteException {
        GameSession session = sessions.get(playerId);
        if (session != null) {
            return session.restartGame();
        }
        return false;
    }
}