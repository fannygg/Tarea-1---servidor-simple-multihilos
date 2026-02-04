import java.net.*;

public final class ServidorWeb {
    public static void main(String argv[]) throws Exception {
        int puerto = 6789;

        // Establesco el socket de escucha en el puerto fijo
        ServerSocket socketdeEscucha = new ServerSocket(puerto);
        System.out.println("Servidor web multi-hilos escuchando en http://127.0.0.1:" + puerto);

        // Proceso las solicitudes HTTP en un ciclo infinito
        while (true) {
            Socket socketdeConexion = socketdeEscucha.accept();
            SolicitudHttp solicitud = new SolicitudHttp(socketdeConexion);
            Thread hilo = new Thread(solicitud);
            hilo.start();
        }
    }
}
