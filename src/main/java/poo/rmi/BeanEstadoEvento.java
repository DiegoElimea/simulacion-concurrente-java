package poo.rmi;

import java.io.Serializable;

public class BeanEstadoEvento implements Serializable {

    private static final long serialVersionUID = 1L;

    private final TipoEventoGlobal tipoEvento;
    private final long tiempoRestanteMs;

    /**
     * @param tipoEvento       tipo de evento global en curso
     * @param tiempoRestanteMs milisegundos que restan hasta el fin del evento
     */
    public BeanEstadoEvento(TipoEventoGlobal tipoEvento, long tiempoRestanteMs) {
        this.tipoEvento = tipoEvento;
        this.tiempoRestanteMs = tiempoRestanteMs;
    }

    /** @return tipo del evento global activo. */
    public TipoEventoGlobal getTipoEvento() {
        return tipoEvento;
    }

    /** @return milisegundos restantes hasta el fin del evento (0 si no hay). */
    public long getTiempoRestanteMs() {
        return tiempoRestanteMs;
    }

    /**
     * Devuelve una representación amigable del tipo de evento, lista para
     * mostrar en interfaz.
     *
     * @return descripción legible en español del evento activo
     */
    public String getDescripcionEvento() {
        switch (tipoEvento) {
            case APAGON:
                return "Apagón del Laboratorio";
            case TORMENTA:
                return "Tormenta del Upside Down";
            case ELEVEN:
                return "Intervención de Eleven";
            case RED_MENTAL:
                return "La Red Mental";
            case NINGUNO:
            default:
                return "Sin evento activo";
        }
    }
}
