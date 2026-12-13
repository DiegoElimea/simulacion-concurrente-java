package poo.rmi.servidor;

import java.rmi.Naming;
import java.rmi.registry.LocateRegistry;
import javax.swing.SwingUtilities;
import poo.gui.VentanaSimulacion;
import poo.pl_hawkins.Colmena;
import poo.pl_hawkins.ContextoEventos;
import poo.pl_hawkins.ControlSimulacion;
import poo.pl_hawkins.Demogorgon;
import poo.pl_hawkins.GestorEventos;
import poo.pl_hawkins.GestorLog;
import poo.pl_hawkins.Niño;
import poo.pl_hawkins.NombreZona;
import poo.pl_hawkins.Portal;
import poo.pl_hawkins.ZonaHawkins;
import poo.pl_hawkins.ZonaUpsideDown;

public class MainServidor {

    /**
     * Punto de entrada del servidor. 
     *
     * @param args 
     */
    public static void main(String[] args) {

        GestorLog log = new GestorLog();
        ContextoEventos contexto = new ContextoEventos();
        ControlSimulacion control = new ControlSimulacion();

        ZonaHawkins hawkins = new ZonaHawkins();

        // Zonas del Upside Down
        ZonaUpsideDown[] zonasUpsideDown = new ZonaUpsideDown[4];
        zonasUpsideDown[0] = new ZonaUpsideDown(NombreZona.BOSQUE);
        zonasUpsideDown[1] = new ZonaUpsideDown(NombreZona.LABORATORIO);
        zonasUpsideDown[2] = new ZonaUpsideDown(NombreZona.CENTRO_COMERCIAL);
        zonasUpsideDown[3] = new ZonaUpsideDown(NombreZona.ALCANTARILLADO);

        Colmena colmena = new Colmena(zonasUpsideDown, contexto, log, control);

        // Portales (recibe también el ControlSimulacion para que el cruce y
        // los puntos de transición del portal respeten la pausa/reanudación
        // remota).
        Portal[] portales = new Portal[4];
        portales[0] = new Portal(zonasUpsideDown[0], contexto, control);
        portales[1] = new Portal(zonasUpsideDown[1], contexto, control);
        portales[2] = new Portal(zonasUpsideDown[2], contexto, control);
        portales[3] = new Portal(zonasUpsideDown[3], contexto, control);

        // Interfaz gráfica local
        SwingUtilities.invokeLater(() -> {
            VentanaSimulacion ventana = new VentanaSimulacion(hawkins, zonasUpsideDown, portales, colmena);
            ventana.setLocationRelativeTo(null);
            ventana.setVisible(true);
        });

        // Hilo Gestor de Eventos Globales
        GestorEventos gestorEventos = new GestorEventos(contexto, hawkins,
                zonasUpsideDown, colmena, log, control);
        gestorEventos.start();

        // Demogorgon Alpha inicial
        Demogorgon alpha = new Demogorgon(zonasUpsideDown, colmena, contexto, log, control);
        colmena.registrarDemogorgon(alpha);
        alpha.start();
        log.log("Demogorgon Alpha " + alpha.getIdDemogorgon() + " ha entrado en el Upside Down.");

        // Publicación del servicio Remoto
        
        try {
            ServicioHawkinsImpl servicio = new ServicioHawkinsImpl(
                    hawkins, zonasUpsideDown, portales, colmena, contexto, control);
            LocateRegistry.createRegistry(1099); // Arranca rmiregistry local en el puerto 1099
            Naming.rebind("//127.0.0.1/ServicioHawkins", servicio);
            System.out.println("Servicio Hawkins publicado en //127.0.0.1/ServicioHawkins");
            log.log("Servicio RMI publicado en //127.0.0.1/ServicioHawkins");
        } catch (Exception e) {
            System.err.println("Error al publicar el servicio RMI: " + e.getMessage());
            e.printStackTrace();
        }

        // Creación de Niños
        
        for (int i = 1; i <= 1500; i++) {
            try {
                // Si el sistema está pausado, también pausamos la generación.
                control.chequearPausa();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }

            String idNiño = String.format("N%04d", i);
            Niño niño = new Niño(idNiño, hawkins, portales, zonasUpsideDown,
                    colmena, contexto, log, control);
            niño.start();


            try {
                // dormir cooperativo: si la simulación se pausa, no se
                // generan nuevos niños hasta que se reanude.
                control.dormir((long) (Math.random() * 1501) + 500);
            } catch (InterruptedException e) {
                System.err.println("Generador de niños interrumpido.");
                Thread.currentThread().interrupt();
                break;
            }
        }

        System.out.println("Todos los niños han sido generados.");
    }
}
