# Tarea 30 - Adivina el número multicliente

## Alumno

- Anxo Vázquez Lorenzo - 2 DAM

## Asignatura

- PSP

## Servidor

El servidor guarda los récords (tanto el nombre del usuario como los intentos) y crea un hilo por cada cliente, para establecer el record se establece a través de un método sincornizado:

```java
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
```

## ManejadorClientes

Es una clase que extiende de `Thread` con su método `run` que comprueba que el usuario ha indicado su nombre (`HOLA nombre`) y le deja consultar el récord (`RECORD`) o salir con `ADIOS`, si quiere batir el récord tiene que intentar adivinar el número que, si lo supera en los menores intentos posibles, sus intentos y su nombre pasarán al nuevo récord.

```java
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
```

## Partida

Partida completa con 3 jugadores:

[Videocaptura de pantalla_20261203_143731.webm](https://github.com/user-attachments/assets/28f82aa4-cad8-4a70-97b4-590b3b95b6fb)


Si uno sale con `Ctrl+C` no se muestra ninguna excepción:

![ctrlC](./video/controlC.png)

## Bibliografía y uso de IA

- Oracle - AtomicInteger

  https://docs.oracle.com/javase/8/docs/api/java/util/concurrent/atomic/AtomicInteger.html

> No he necesitado IA para esta tarea
