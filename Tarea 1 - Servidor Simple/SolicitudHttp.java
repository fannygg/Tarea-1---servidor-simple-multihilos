import java.io.*;
import java.net.*;
import java.util.*;

// Clase que representa una solicitud HTTP que será atendida en un hilo separado
public final class SolicitudHttp implements Runnable {

    private Socket socketDeConexion;

    public SolicitudHttp(Socket socketDeConexion) {
        this.socketDeConexion = socketDeConexion;
    }

    // Punto de entrada del hilo
    public void run() {
        try {
            procesarSolicitud();
        } catch (Exception e) {
            System.out.println("Error al procesar la solicitud: " + e.getMessage());
        }
    }

    private void procesarSolicitud() throws Exception {
        // Flujos de entrada y salida asociados al socket
        InputStream is = socketDeConexion.getInputStream();
        DataOutputStream os = new DataOutputStream(socketDeConexion.getOutputStream());
        BufferedReader br = new BufferedReader(new InputStreamReader(is));

        // ==========================
        // PARTE I: Mostrar la solicitud HTTP completa
        // ==========================
        String lineaDeSolicitud = br.readLine();
        if (lineaDeSolicitud == null) {
            socketDeConexion.close();
            return;
        }

        System.out.println("\n--- Nueva solicitud HTTP ---");
        System.out.println(lineaDeSolicitud);

        // Leer y mostrar el resto de las líneas del encabezado HTTP
        String lineaHeader;
        while ((lineaHeader = br.readLine()) != null && lineaHeader.length() != 0) {
            System.out.println(lineaHeader);
        }
        System.out.println("--- Fin de la solicitud HTTP ---\n");

        // ==========================
        // PARTE II: Generar respuesta HTTP adecuada
        // ==========================
        StringTokenizer tokens = new StringTokenizer(lineaDeSolicitud);
        String metodo = tokens.nextToken(); // Debe ser GET
        String nombreArchivo = tokens.nextToken();

        if (nombreArchivo.startsWith("/")) {
            nombreArchivo = nombreArchivo.substring(1);
        }
        if (nombreArchivo.equals("")) {
            nombreArchivo = "miArchivo.html";
        }

        File archivo = new File(nombreArchivo);

        if (archivo.exists()) {
            FileInputStream archivoDeEntrada = new FileInputStream(nombreArchivo);
            int cantidadDeBytes = (int) archivo.length();
            byte[] archivoEnBytes = new byte[cantidadDeBytes];
            archivoDeEntrada.read(archivoEnBytes);
            archivoDeEntrada.close();

            // Encabezado de respuesta HTTP 200 OK
            os.writeBytes("HTTP/1.0 200 Document Follows\r\n");

            // Tipo de contenido muy básico
            if (nombreArchivo.endsWith(".jpg") || nombreArchivo.endsWith(".jpeg")) {
                os.writeBytes("Content-Type: image/jpeg\r\n");
            } else if (nombreArchivo.endsWith(".gif")) {
                os.writeBytes("Content-Type: image/gif\r\n");
            }

            os.writeBytes("Content-Length: " + cantidadDeBytes + "\r\n");

            // Línea vacía para indicar el fin de los encabezados
            os.writeBytes("\r\n");

            // Envío del contenido del archivo
            os.write(archivoEnBytes, 0, cantidadDeBytes);

            System.out.println("Archivo enviado correctamente: " + nombreArchivo);
        } else {
            // Archivo no encontrado: enviar 404 simple
            String cuerpo404 = "<html><body><h1>404 Not Found</h1></body></html>";
            byte[] cuerpoBytes = cuerpo404.getBytes();

            os.writeBytes("HTTP/1.0 404 Not Found\r\n");
            os.writeBytes("Content-Type: text/html\r\n");
            os.writeBytes("Content-Length: " + cuerpoBytes.length + "\r\n");
            os.writeBytes("\r\n"); // fin de encabezados
            os.write(cuerpoBytes, 0, cuerpoBytes.length);

            System.out.println("Archivo no encontrado: " + nombreArchivo);
        }

        // Cerrar el socket con el cliente (el hilo termina aquí)
        socketDeConexion.close();
    }
}
