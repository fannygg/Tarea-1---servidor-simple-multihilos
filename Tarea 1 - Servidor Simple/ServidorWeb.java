import java.io.*;
import java.net.*;
import java.util.*;

public final class ServidorWeb {
    public static void main(String argv[]) throws Exception {
        // Establece el número de puerto.
        int puerto = 6789;

        // Estableciendo el socket de escucha en el puerto fijo
        ServerSocket socketdeEscucha = new ServerSocket(puerto);
        System.out.println("Servidor web multi-hilos escuchando en http://127.0.0.1:" + puerto);

        // Procesando las solicitudes HTTP en un ciclo infinito
        while (true) {
            // Escuchando las solicitudes de conexión TCP.
            Socket socketdeConexion = socketdeEscucha.accept();

            // Construye un objeto para procesar el mensaje de solicitud HTTP.
            SolicitudHttp solicitud = new SolicitudHttp(socketdeConexion);

            // Crea un nuevo hilo para procesar la solicitud.
            Thread hilo = new Thread(solicitud);

            // Inicia el hilo.
            hilo.start();
        }
    }
}
