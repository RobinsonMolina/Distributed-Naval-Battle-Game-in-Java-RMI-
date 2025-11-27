package matchmaking;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class MatchmakingService extends UnicastRemoteObject implements MatchmakingInterface {
    
    private final List<String> gameServers = Arrays.asList(
    "rmi://3.143.251.124:1099/BatallaNaval",
    "rmi://18.216.91.165:1099/BatallaNaval"
    );
    
    private final Queue<String> waitingPlayers = new LinkedList<>();
    private final Map<String, String> playerToServer = new ConcurrentHashMap<>();
    private int serverIndex = 0;
    
    public MatchmakingService() throws RemoteException {
        super(1099);
    }
    
    @Override
    public synchronized String registerAndMatch(String playerName) throws RemoteException {
        String playerId = UUID.randomUUID().toString();
        
        if (waitingPlayers.isEmpty()) {
            waitingPlayers.add(playerId);
            System.out.println("Jugador " + playerName + " esperando oponente...");
            return playerId;
        } else {
            String player1Id = waitingPlayers.poll();
            String player2Id = playerId;
            
            String assignedServer = gameServers.get(serverIndex);
            serverIndex = (serverIndex + 1) % gameServers.size();
            
            playerToServer.put(player1Id, assignedServer);
            playerToServer.put(player2Id, assignedServer);
            
            System.out.println("Partida creada. Servidor asignado: " + assignedServer);
            return playerId;
        }
    }
    
    @Override
    public String getAssignedGameServer(String playerId) throws RemoteException {
        return playerToServer.get(playerId);
    }
}