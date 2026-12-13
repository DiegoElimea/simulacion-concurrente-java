package poo.rmi.cliente;

import java.rmi.Naming;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import poo.gui.VentanaControlRemoto;
import poo.rmi.BeanEstadoSistema;
import poo.rmi.InterfaceHawkins;

public class MainCliente {

    /** Periodo de refresco automático de la GUI */
    private static final int PERIODO_REFRESCO_MS = 1000;

    /** URL del servicio remoto. Cliente y servidor en localhost. */
    private static final String URL_SERVICIO = "//127.0.0.1/ServicioHawkins";

    /**
     * Punto de entrada del Cliente
     *
     * @param args 
     */
    public static void main(String[] args) {
        try {
            // 1. Localiza el objeto distribuido
            final InterfaceHawkins servicio = (InterfaceHawkins) Naming.lookup(URL_SERVICIO);

            // 2. Arranca la interfaz en el Hilo de Eventos (EDT)
            SwingUtilities.invokeLater(() -> {
                VentanaControlRemoto ventana = new VentanaControlRemoto(servicio);
                ventana.setLocationRelativeTo(null);
                ventana.setVisible(true);

                // 3. Delegamos el ciclo de actualización a un método separado para mayor limpieza
                iniciarRefrescoAsincrono(servicio, ventana);
            });

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                    "No se pudo conectar al servidor RMI:\n" + e.getMessage(),
                    "Error de conexión",
                    JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    /**
     *
     * @param servicio Obj remoto al servidor
     * @param ventana  ventana de control a refrescar
     */
    private static void iniciarRefrescoAsincrono(InterfaceHawkins servicio, VentanaControlRemoto ventana) {

        ScheduledExecutorService executor = Executors.newScheduledThreadPool(1);

        // Programamos la tarea para que se repita cada PERIODO_REFRESCO_MS
        
        executor.scheduleAtFixedRate(() -> {
            try {
                // Llamada al metodo remoto
                // Si el servidor tarda en responder, solo se bloquea este hilo, no la GUI.
                BeanEstadoSistema bean = servicio.getEstadoCompleto();

                // Actualizacion del JFrame: Devolvemos los datos al hilo de la interfaz (EDT)
                SwingUtilities.invokeLater(() -> {
                    ventana.actualizar(bean);
                });

            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    ventana.mostrarError("Servidor no disponible");
                });
            }
        }, 0, PERIODO_REFRESCO_MS, TimeUnit.MILLISECONDS);
    }
}