package matchmaking;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface MatchmakingInterface extends Remote {
    String registerAndMatch(String playerName) throws RemoteException;
    String getAssignedGameServer(String playerId) throws RemoteException;
}