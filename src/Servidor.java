import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Servidor que crea un hilo por cada cliente
 */
public class Servidor {
    private static final int PUERTO = 6666;
    public static int record = -1; //se inicializa a -1 para detectar si había record previo
    public static String nombreRecord = ""; //nombre de la persona que vatió el récord
    public static void main(String[] args){
        AtomicInteger conectados = new AtomicInteger(0);
        try (ServerSocket socketServidor = new ServerSocket(PUERTO)) {
            System.out.println("Servidor multicliente escuchando en el puerto " + PUERTO);
            while (true) {
                Socket cliente = socketServidor.accept(); //espera a una conexión

                //Creo un hilo por cada cliente
                ManejadorClientes manejador = new ManejadorClientes(cliente,conectados);
                Thread hilo = new Thread(manejador);
                hilo.start();
            }
        }catch(IOException e){
            System.out.println("Error: " + e.getMessage());
        }
    }
}
