package common;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface GameInterface extends Remote {
    // Player registration
    String registerPlayer(String playerName) throws RemoteException;
    
    // Line item management
    boolean joinGame(String playerId) throws RemoteException;
    GameState getGameState(String playerId) throws RemoteException;
    
    // Placement of ships
    boolean placeShips(String playerId, List<Ship> ships) throws RemoteException;
    boolean areShipsPlaced(String playerId) throws RemoteException;
    
    // Gameplay
    GameResult makeMove(String playerId, Position position) throws RemoteException;
    boolean isGameReady(String playerId) throws RemoteException;
    boolean isPlayerTurn(String playerId) throws RemoteException;
    
    // Game status
    boolean isGameFinished(String playerId) throws RemoteException;
    String getWinner(String playerId) throws RemoteException;
    
    // Disconnection
    void disconnectPlayer(String playerId) throws RemoteException;

    // Game restart
    boolean restartGame(String playerId) throws RemoteException;
}