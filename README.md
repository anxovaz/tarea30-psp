# Tarea 30 - Adivina el número multicliente

## Alumno

- Anxo Vázquez Lorenzo - 2 DAM

## Asignatura

- PSP

## Servidor

El servidor guarda los récords (tanto el nombre del usuario como los intentos) y crea un hilo por cada cliente:

```java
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

        try (Socket s = clienteSocket;
             BufferedReader entrada = new BufferedReader(new InputStreamReader(s.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter salida = new PrintWriter(new OutputStreamWriter(s.getOutputStream(), StandardCharsets.UTF_8), true)) {

            salida.println("Intenta adivinar el número (1-100):");
            while(true) {

                //Despedida
                entradaUsr = entrada.readLine();
                if(entradaUsr.toLowerCase().compareTo("adios") == 0){
                    salida.println("OK, hasta luego");
                    break;
                }

                //Mensaje inicial Hola Anxo
                if(!validado) { //si no está validado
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
                    }else{
                        salida.println("ERR Identifícate con HOLA tuNombre");
                        continue;
                    }
                }

                //si el usuario quiere consultar el record
                if(entradaUsr.toLowerCase().compareTo("record") == 0){
                    if(Servidor.record == -1){
                        salida.println("OK Todavía no hay récord");
                        continue;
                    }
                    salida.println("OK, Récord: " + Servidor.record + " intentos (" + Servidor.nombreRecord + ")");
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
                        if(Servidor.record == -1){ //si no había record previo
                            Servidor.record = intentos;
                            Servidor.nombreRecord = nombreUsuario;
                        }else{ //si había record previo
                            if(intentos < Servidor.record){
                                Servidor.record = intentos;
                                Servidor.nombreRecord = nombreUsuario;
                            }
                        }
                        break;
                    }
                    intentos++;
                }catch (NumberFormatException e){
                    //No lo cuenta como intento
                    salida.println("ERR Comando no válido");

                }
            }
```

## Partida

Partida completa con 3 jugadores:

https://github.com/user-attachments/assets/5958764b-4eaa-4414-a4aa-8bd15c260df5

Si uno sale con `Ctrl+C` no se muestra ninguna excepción:

![ctrlC](./video/ctrlC.png)

## Bibliografía y uso de IA

- Oracle - AtomicInteger

  https://docs.oracle.com/javase/8/docs/api/java/util/concurrent/atomic/AtomicInteger.html

> No he necesitado IA para esta tarea
