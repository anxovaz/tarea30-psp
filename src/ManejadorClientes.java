import java.io.*;
import java.net.Socket;
import java.net.SocketException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Clase con método run que pide a el cliente un número
 */
public class ManejadorClientes extends Thread {
    private final Socket clienteSocket;
    private final AtomicInteger conectados;

    /**
     * Constructor
     * @param cliente
     * @param conectados
     */
    public ManejadorClientes(Socket cliente, AtomicInteger conectados){
        this.clienteSocket = cliente;
        this.conectados = conectados;
    }

    /**
     * Método run
     */
    @Override
    public void run(){
        String ipYpuertoCliente = clienteSocket.getInetAddress().getHostAddress() + ":" + clienteSocket.getPort();
        System.out.println("Ha entrado " + ipYpuertoCliente + ". Total de clientes conectados: " + conectados.incrementAndGet());

        //Variables
        int numeroSecreto = (int)(Math.random() * 100) +1; // 1 to 100
        String entradaUsr="";
        int intentos = 1;
        String nombreUsuario = "";
        boolean validado = false; //se cambia si el usuario escribe un primer HOLA
        boolean mostrarUnaVez = true;

        try (Socket s = clienteSocket;
             BufferedReader entrada = new BufferedReader(new InputStreamReader(s.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter salida = new PrintWriter(new OutputStreamWriter(s.getOutputStream(), StandardCharsets.UTF_8), true)) {

            while(true) {
                if(validado && mostrarUnaVez) { //este mensaje se muestra sólo 1 vez y cuando el usuario ya se ha validado
                    salida.println("Intenta adivinar el número (1-100):");
                    mostrarUnaVez = false;
                }

                //Despedida
                entradaUsr = entrada.readLine();
                if (entradaUsr == null){ //si el usaurio se desconecta con Ctrl C la entrada es null
                    break;
                }
                if (entradaUsr.toLowerCase().compareTo("adios") == 0) {
                    salida.println("OK Hasta luego");
                    break;
                }

                //Mensaje inicial Hola Anxo
                if (!validado) { //si no está validado
                    if (entradaUsr.toLowerCase().startsWith("hola ")) {
                        String[] split = entradaUsr.split(" ");
                        if (split.length != 2) {
                            salida.println("Por favor indica tu nombre, ej: hola Anxo");
                            continue;
                        } else {
                            nombreUsuario = split[1];
                            salida.println("OK Hola, " + nombreUsuario);
                            validado = true;
                            continue;

                        }
                    } else {
                        salida.println("ERR Identifícate con HOLA tuNombre");
                        continue;
                    }
                }


                //si el usuario quiere consultar el record
                if(entradaUsr.toLowerCase().compareTo("record") == 0){
                    if(Servidor.getRecord() == -1){
                        salida.println("OK Todavía no hay récord");
                        continue;
                    }
                    salida.println("OK Récord: " + Servidor.getRecord() + " intentos (" + Servidor.getNombreRecord() + ")");
                    continue;
                }

                try {
                    int numUsr = Integer.parseInt(entradaUsr); //si hay algún fallo al convertir a entero entra en el catch NumberFormatException
                    if (numUsr < numeroSecreto) {
                        salida.println("MAYOR");
                    } else if (numUsr > numeroSecreto) {
                        salida.println("MENOR");
                    } else {
                        salida.println("ACIERTO en " + intentos + " intentos");
                        Servidor.setRecord(intentos,nombreUsuario); //establece el record sólo si lo ha vatido
                        break;
                    }
                    intentos++;
                }catch (NumberFormatException e){
                    //No lo cuenta como intento
                    salida.println("ERR Comando no válido");

                }
            }

        } catch (SocketException e) {
                System.out.println("El cliente " + ipYpuertoCliente + " se ha desconectado de golpe.");
        } catch (IOException e) {
            System.out.println("Error con el cliente " + ipYpuertoCliente + ": " + e.getMessage());
        }catch (NullPointerException e){
            if(entradaUsr!=null){ //si el usuario sale con Ctrl+C produce un NullPointer exception ya que entradaUsr se convierte en null (finally)
                System.out.println("error: " + e.getMessage());
            }
        } finally {
                System.out.println("Sale " + ipYpuertoCliente + ". Conectados: " + conectados.decrementAndGet());
        }
    }
}
