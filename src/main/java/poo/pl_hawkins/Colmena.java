package poo.pl_hawkins;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class Colmena {

    private final Set<Niño> niñosEnColmena = ConcurrentHashMap.newKeySet();
    private final AtomicInteger contadorCapturasTotales = new AtomicInteger(0);
    private final ZonaUpsideDown[] zonasUpsideDown;

    // Necesario para la coordinación de los hilos (wait/notify)
    private final Object lockColmena = new Object();

    private final ContextoEventos contexto;
    private final GestorLog log;
    private final ControlSimulacion control;

    // Registro de TODOS los demogorgons creados, necesario para construir el ranking remoto.
    private final Set<Demogorgon> registroDemogorgons = ConcurrentHashMap.newKeySet();

    /**
     * @param zonasUpsideDown zonas en las que pueden aparecer demogorgons creados por Vecna
     * @param contexto        contexto de eventos compartido
     * @param log             gestor de log para registrar capturas y generaciones
     * @param control         control de pausa/reanudación heredado a los nuevos demogorgons
     */
    public Colmena(ZonaUpsideDown[] zonasUpsideDown, ContextoEventos contexto,
                   GestorLog log, ControlSimulacion control) {
        this.zonasUpsideDown = zonasUpsideDown;
        this.contexto = contexto;
        this.log = log;
        this.control = control;
    }

    /**
     * Inserta a la víctima en la Colmena: invocado por el Demo
     * tras un ataque exitoso. Notifica al niño y, cada 8 capturas
     * acumuladas, dispara la generación de un nuevo demogorgon.
     *
     * @param niño víctima trasladada por el demogorgon
     * @return total acumulado histórico de capturas
     */
    public int insertarEnColmena(Niño niño) {
        niñosEnColmena.add(niño);

        // Despertamos al hilo del Niño que estaba esperando el traslado físico
        niño.notificarLlegadaAColmena();

        // Incremento atómico y obtenemos el valor actual
        int total = contadorCapturasTotales.incrementAndGet();

        // Generar un nuevo demogorgon cada 8 niños capturados
        if (total % 8 == 0) {
            generarNuevoDemogorgon();
        }

        return total;
    }

    /**
     * Bloquea al hilo del niño dentro de la Colmena hasta que Eleven lo libere
     *
     * @param niño niño que aguarda ser rescatado
     */
    public void esperarRescate(Niño niño) {
        synchronized (lockColmena) {
            try {
                
                while (niñosEnColmena.contains(niño)) {
                    lockColmena.wait();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /**
     * Libera de la Colmena hasta cantidadARescatar
     *
     * @param cantidadARescatar número máximo de niños a liberar
     * @return número real de niños liberados (puede ser menor si la Colmena tiene menos)
     */
    public int liberarNiños(int cantidadARescatar) {
        synchronized (lockColmena) {
            int liberados = 0;

            var it = niñosEnColmena.iterator();
            while (it.hasNext() && liberados < cantidadARescatar) {
                Niño liberado = it.next();
                it.remove();
                liberados++;
                
            }

            if (liberados > 0) {
                lockColmena.notifyAll(); // Notificamos a todos para que reevalúen su estado
            }

            return liberados;
        }
    }

    private void generarNuevoDemogorgon() {
        // La Colmena le pasa el Contexto y el Control al nuevo Demogorgon
        Demogorgon nuevo = new Demogorgon(zonasUpsideDown, this, contexto, log, control);
        registrarDemogorgon(nuevo);
        nuevo.start();

        log.log("Vecna ha creado un nuevo Demogorgon: " + nuevo.getIdDemogorgon());
    }

    /**
     * Registra un demogorgon en la lista global de demogorgons del sistema
     */
    public void registrarDemogorgon(Demogorgon d) {
        registroDemogorgons.add(d);
    }

    /** @return número de niños actualmente cautivos en la Colmena */
    public int getNumNiñosCapturados() {
        return niñosEnColmena.size();
    }

    /** @return total histórico de capturas realizadas */
    public int getCapturasHistoricas() {
        return contadorCapturasTotales.get();
    }

    /** @return registro global de demogorgons existentes en el sistema */
    public Set<Demogorgon> getRegistroDemogorgons() {
        return registroDemogorgons;
    }
}
