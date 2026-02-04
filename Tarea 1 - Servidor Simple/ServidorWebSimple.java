import java.io.*;
import java.net.*;
import java.util.*;

public class ServidorWebSimple {
    public static void main(String argv[]) throws Exception {

        ServerSocket socketdeEscucha = new ServerSocket(6789);
        System.out.println("El servidor se ha iniciado en http://127.0.0.1:6789");

        Socket socketdeConexion = socketdeEscucha.accept();
        System.out.println("Cliente conectado");

        BufferedReader mensajeDesdeCliente =
            new BufferedReader(new InputStreamReader(socketdeConexion.getInputStream()));

        String lineaDeLaSolicitudHttp = mensajeDesdeCliente.readLine();
        System.out.println("Solicitud recibida: " + lineaDeLaSolicitudHttp);

        StringTokenizer lineaSeparada = new StringTokenizer(lineaDeLaSolicitudHttp);

        if (lineaSeparada.nextToken().equals("GET")) {
            String nombreArchivo = lineaSeparada.nextToken();

            if (nombreArchivo.startsWith("/")) {
                nombreArchivo = nombreArchivo.substring(1);
            }

            if (nombreArchivo.equals("")) {
                nombreArchivo = "index.html"; 
            }

            File archivo = new File(nombreArchivo);
            DataOutputStream mensajeParaCliente =
                new DataOutputStream(socketdeConexion.getOutputStream());

            if (archivo.exists()) {
                FileInputStream archivoDeEntrada = new FileInputStream(nombreArchivo);
                int cantidadDeBytes = (int) archivo.length();
                byte[] archivoEnBytes = new byte[cantidadDeBytes];
                archivoDeEntrada.read(archivoEnBytes);
                archivoDeEntrada.close();

            
                mensajeParaCliente.writeBytes("HTTP/1.0 200 Document Follows\r\n");

            
                if (nombreArchivo.endsWith(".jpg") || nombreArchivo.endsWith(".jpeg")) {
                    mensajeParaCliente.writeBytes("Content-Type: image/jpeg\r\n");
                } else if (nombreArchivo.endsWith(".gif")) {
                    mensajeParaCliente.writeBytes("Content-Type: image/gif\r\n");
                } else if (nombreArchivo.endsWith(".html") || nombreArchivo.endsWith(".htm")) {
                    mensajeParaCliente.writeBytes("Content-Type: text/html\r\n");
                } else {
                    mensajeParaCliente.writeBytes("Content-Type: application/octet-stream\r\n");
                }

                mensajeParaCliente.writeBytes("Content-Length: " + cantidadDeBytes + "\r\n");

                mensajeParaCliente.writeBytes("\r\n");

                mensajeParaCliente.write(archivoEnBytes, 0, cantidadDeBytes);

                System.out.println("Archivo enviado correctamente: " + nombreArchivo);
            } else {

                String cuerpo404 = "<html><body><h1>404 Not Found</h1></body></html>";
                byte[] cuerpoBytes = cuerpo404.getBytes();

                mensajeParaCliente.writeBytes("HTTP/1.0 404 Not Found\r\n");
                mensajeParaCliente.writeBytes("Content-Type: text/html\r\n");
                mensajeParaCliente.writeBytes("Content-Length: " + cuerpoBytes.length + "\r\n");
                mensajeParaCliente.writeBytes("\r\n");  // fin de encabezados
                mensajeParaCliente.write(cuerpoBytes, 0, cuerpoBytes.length);

                System.out.println("Archivo no encontrado: " + nombreArchivo);
            }

            socketdeConexion.close();
            socketdeEscucha.close();
        } else {
            System.out.println("Bad Request Message");
            socketdeConexion.close();
            socketdeEscucha.close();
        }
    }
}