package utils;

import java.net.InetAddress;
import java.net.UnknownHostException;

public class NetworkUtils {

    public static String getLocalHostAddress() {
        try {
            return InetAddress.getLocalHost().getHostAddress();
        } catch (UnknownHostException e) {
            return "localhost";
        }
    }

    public static boolean isValidPort(int port) {
        return port >= 1024 && port <= 65535;
    }

    public static String formatRMIUrl(String host, int port, String serviceName) {
        return "rmi://" + host + ":" + port + "/" + serviceName;
    }
}