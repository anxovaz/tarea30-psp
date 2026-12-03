import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Servidor que crea un hilo por cada cliente
 */
public class Servidor {
    private static final int PUERTO = 6666;
    private static int record = -1; //se inicializa a -1 para detectar si había record previo
    private static String nombreRecord = ""; //nombre de la persona que vatió el récord

    /**
     * Establece el récord si alguien lo rompe
     */
    synchronized public static void setRecord(int r, String nombre){
        if(record == -1){
            record = r;
            nombreRecord = nombre;
        }else{
            if(r<record){
                record = r;
                nombreRecord = nombre;
            }
        }

    }

    public static int getRecord(){
        return record;
    }
    public static String getNombreRecord(){
        return nombreRecord;
    }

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
