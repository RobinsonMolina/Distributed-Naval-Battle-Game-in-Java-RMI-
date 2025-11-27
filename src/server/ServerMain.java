package server;

import common.GameInterface;
import utils.Constants;
import java.rmi.Naming;
import java.rmi.registry.LocateRegistry;

public class ServerMain {
    public static void main(String[] args) {
        try {
            // La IP se pasa como argumento
            String serverIp = args.length > 0 ? args[0] : "localhost";
            System.setProperty("java.rmi.server.hostname", serverIp);
            
            LocateRegistry.createRegistry(Constants.RMI_PORT);
            GameInterface server = new GameServerImpl();
            
            String localUrl = "rmi://localhost:" + Constants.RMI_PORT + "/BatallaNaval";
            Naming.rebind(localUrl, server);
            
            System.out.println("GameServer iniciado en: " + serverIp);
            System.out.println("Puerto: " + Constants.RMI_PORT);
            System.out.println("Esperando partidas...");
            
        } catch (Exception e) {
            System.err.println("Error al iniciar servidor: " + e.getMessage());
            e.printStackTrace();
        }
    }
}