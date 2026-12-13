package poo.pl_hawkins;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class GestorLog {

    /** Ruta del fichero de log generado por la simulación. */
    private final String RUTA_ARCHIVO = "hawkins.txt";
    private PrintWriter out;

    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    /**
     * Crea el gestor y abre code hawkins.txt
     * registrando una línea inicial que marca el inicio de la simulación.
     */
    public GestorLog() {
        try {
            FileWriter fw = new FileWriter(RUTA_ARCHIVO, false); 
            BufferedWriter bw = new BufferedWriter(fw);
            this.out = new PrintWriter(bw);
            
            log("--- INICIO DE LA SIMULACIÓN HAWKINS ---");
        } catch (IOException e) {
            System.err.println("Error crítico: No se pudo inicializar el archivo de log hawkins.txt");
            e.printStackTrace();
        }
    }

    /**
     * Método sincronizado, para que solo un hilo puede escribir a la vez.
     * 
     * @param mensaje El evento a registrar.
     */
    public synchronized void log(String mensaje) {
        if (out != null) {
            // Obtenemos la marca de tiempo exacta en el momento de la escritura
            String timestamp = LocalDateTime.now().format(formatter);
            
            // Escribimos en el fichero
            out.println("[" + timestamp + "] " + mensaje);
            //Volcado a disco
            out.flush(); 
        }
    }
    
    /**
     * Método para cerrar el flujo de datos ordenadamente al terminar el programa.
     */
    public synchronized void cerrarLog() {
        if (out != null) {
            log("--- FIN DE LA SIMULACIÓN ---");
            out.close();
        }
    }
}