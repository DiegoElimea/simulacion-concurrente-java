package poo.pl_hawkins;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import poo.rmi.TipoEventoGlobal;

public class ContextoEventos {

    // Estados Globales
    private final AtomicBoolean apagonActivo = new AtomicBoolean(false);
    private final AtomicBoolean tormentaActiva = new AtomicBoolean(false);
    private final AtomicBoolean elevenActiva = new AtomicBoolean(false);
    private final AtomicBoolean redMentalActiva = new AtomicBoolean(false);

    // Monitores
    private final Object monitorEleven = new Object();
    private final Object monitorApagon = new Object();

    // Información extendida del evento global activo (utilizada por el módulo
    // RMI para reportar tipo y tiempo restante).
    private final AtomicReference<TipoEventoGlobal> tipoEventoActual =
            new AtomicReference<>(TipoEventoGlobal.NINGUNO);
    private final AtomicLong instanteFinEventoMs = new AtomicLong(0L);

    // --- Getters de los flags atómicos ---

    /** @return flag atómica del evento Apagón del Laboratorio */
    public AtomicBoolean getApagonActivo() {
        return apagonActivo;
    }

    /** @return flag atómica del evento Tormenta del Upside Down */
    public AtomicBoolean getTormentaActiva() {
        return tormentaActiva;
    }

    /** @return flag atómica del evento Intervención de Eleven */
    public AtomicBoolean getElevenActiva() {
        return elevenActiva;
    }

    /** @return flag atómica del evento La Red Mental */
    public AtomicBoolean getRedMentalActiva() {
        return redMentalActiva;
    }

    /** @return monitor sobre el que se paralizan los demogorgons durante Eleven */
    public Object getMonitorEleven() {
        return monitorEleven;
    }

    /** @return monitor sobre el que se bloquean los niños mientras dure el Apagón */
    public Object getMonitorApagon() {
        return monitorApagon;
    }

    // --- Tipo de evento activo y tiempo restante ---

    /** @return tipo de evento global activo (NINGUNO si no hay) */
    public TipoEventoGlobal getTipoEventoActual() {
        return tipoEventoActual.get();
    }

    /** Establece el tipo de evento global activo */
    public void setTipoEventoActual(TipoEventoGlobal tipo) {
        tipoEventoActual.set(tipo);
    }

    /** @return instante absoluto en el que terminará el evento activo*/
    public long getInstanteFinEventoMs() {
        return instanteFinEventoMs.get();
    }

    /** Establece el instante absoluto de fin del evento activo */
    public void setInstanteFinEventoMs(long instante) {
        instanteFinEventoMs.set(instante);
    }

    /**
     * Calcula el tiempo restante del evento activo a partir del instante
     * absoluto de fin almacenado
     *
     * @return milisegundos restantes; 0 si no hay evento o ya ha expirado
     */
    public long getTiempoRestanteEventoMs() {
        long fin = instanteFinEventoMs.get();
        long restante = fin - System.currentTimeMillis();
        return restante > 0 ? restante : 0L;
    }
}
