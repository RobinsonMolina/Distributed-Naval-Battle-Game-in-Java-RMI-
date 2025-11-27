package matchmaking;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class MatchmakingMain {
    public static void main(String[] args) {
        try {
            // La IP se pasará como argumento al ejecutar
            String serverIp = args.length > 0 ? args[0] : "localhost";
            System.setProperty("java.rmi.server.hostname", serverIp);
            
            Registry registry = LocateRegistry.createRegistry(1099);
            MatchmakingService service = new MatchmakingService();
            registry.rebind("MatchmakingService", service);
            
            System.out.println("MatchmakingService iniciado en: " + serverIp);
            System.out.println("Esperando jugadores...");
            
        } catch (Exception e) {
            System.err.println("Error al iniciar MatchmakingService: " + e.getMessage());
            e.printStackTrace();
        }
    }
}