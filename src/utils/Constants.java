package utils;

public class Constants {
    public static final int RMI_PORT = 1099;
    public static final String RMI_URL = "rmi://3.19.242.102:" + RMI_PORT + "/BatallaNaval";

    // Game configuration
    public static final int BOARD_SIZE = 10;
    public static final int[] SHIP_SIZES = { 5, 4, 3, 2, 2 };
    public static final String[] SHIP_NAMES = {
            "Portaaviones", "Acorazado", "Crucero", "Submarino", "Destructor"
    };
}