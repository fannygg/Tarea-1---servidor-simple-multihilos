import java.io.*;
import java.net.*;
import java.util.*;

public final class SolicitudHttp implements Runnable {

    private static final String CRLF = "\r\n";
    private Socket socketDeConexion;

    public SolicitudHttp(Socket socketDeConexion) {
        this.socketDeConexion = socketDeConexion;
    }

    public void run() {
        try {
            procesarSolicitud();
        } catch (Exception e) {
            System.out.println("Error al procesar la solicitud: " + e.getMessage());
        }
    }

    private void procesarSolicitud() throws Exception {
        InputStream is = socketDeConexion.getInputStream();
        DataOutputStream os = new DataOutputStream(socketDeConexion.getOutputStream());
        BufferedReader br = new BufferedReader(new InputStreamReader(is));

     
        // PARTE 1: Se muestra la solicitud HTTP completa
        String lineaDeSolicitud = br.readLine();
        if (lineaDeSolicitud == null) {
            socketDeConexion.close();
            return;
        }

        System.out.println("\n--- Nueva solicitud HTTP ---");
        System.out.println(lineaDeSolicitud);

        String lineaHeader;
        while ((lineaHeader = br.readLine()) != null && lineaHeader.length() != 0) {
            System.out.println(lineaHeader);
        }
        System.out.println("--- Fin de la solicitud HTTP ---\n");

 
        // PARTE 2: Se genera respuesta HTTP adecuada
        StringTokenizer tokens = new StringTokenizer(lineaDeSolicitud);
        tokens.nextToken(); 
        String nombreArchivo = tokens.nextToken();

        if (nombreArchivo.equals("/")) {
            nombreArchivo = "/miArchivo.html";
        }

        nombreArchivo = "." + nombreArchivo;

        FileInputStream fis = null;
        boolean existeArchivo = true;
        try {
            fis = new FileInputStream(nombreArchivo);
        } catch (FileNotFoundException e) {
            existeArchivo = false;
        }

        String lineaDeEstado;
        String lineaDeTipoContenido;
        String cuerpoMensaje = null;

        if (existeArchivo) {
            lineaDeEstado = "HTTP/1.0 200 OK" + CRLF;
            lineaDeTipoContenido = "Content-type: " + contentType(nombreArchivo) + CRLF;
        } else {
            lineaDeEstado = "HTTP/1.0 404 Not Found" + CRLF;
            lineaDeTipoContenido = "Content-type: text/html" + CRLF;
            cuerpoMensaje = "<HTML>" +
                "<HEAD><TITLE>404 Not Found</TITLE></HEAD>" +
                "<BODY><b>404</b> Not Found</BODY></HTML>";
        }

        os.writeBytes(lineaDeEstado);
        os.writeBytes(lineaDeTipoContenido);
        os.writeBytes(CRLF);

        // Envío el cuerpo del mensaje.
        if (existeArchivo) {
            enviarBytes(fis, os);
            fis.close();
            System.out.println("Archivo enviado correctamente: " + nombreArchivo);
        } else {
            os.writeBytes(cuerpoMensaje);
            System.out.println("Archivo no encontrado: " + nombreArchivo);
        }

        // Cierro streams y socket.
        os.close();
        br.close();
        socketDeConexion.close();
    }

    private static void enviarBytes(FileInputStream fis, OutputStream os) throws Exception {
        byte[] buffer = new byte[1024];
        int bytes;
        while ((bytes = fis.read(buffer)) != -1) {
            os.write(buffer, 0, bytes);
        }
    }

    private static String contentType(String nombreArchivo) {
        if (nombreArchivo.endsWith(".htm") || nombreArchivo.endsWith(".html")) {
            return "text/html";
        }
        if (nombreArchivo.endsWith(".gif")) {
            return "image/gif";
        }
        if (nombreArchivo.endsWith(".jpg") || nombreArchivo.endsWith(".jpeg")) {
            return "image/jpeg";
        }
        return "application/octet-stream";
    }
}
