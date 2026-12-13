package poo.pl_hawkins;

import poo.rmi.TipoEventoGlobal;


public class GestorEventos extends Thread {

    private final ContextoEventos contexto;
    private final ZonaHawkins hawkins;
    private final ZonaUpsideDown[] zonasUpsideDown;
    private final Colmena colmena;
    private final GestorLog log;
    private final ControlSimulacion control;

    /**
     * @param contexto        contexto global de eventos a actualizar
     * @param hawkins         zona segura, usada para consultar/consumir sangre en el evento Eleven
     * @param zonasUpsideDown zonas necesarias para notificar a niños/demogorgons en cada evento
     * @param colmena         almacén de capturados, usado por el evento Eleven
     * @param log             log compartido
     * @param control         control de pausa/reanudación
     */
    public GestorEventos(ContextoEventos contexto, ZonaHawkins hawkins,ZonaUpsideDown[] 
            zonasUpsideDown, Colmena colmena, GestorLog log,ControlSimulacion control) {
        
        this.contexto = contexto;
        this.hawkins = hawkins;
        this.zonasUpsideDown = zonasUpsideDown;
        this.colmena = colmena;
        this.log = log;
        this.control = control;
    }

    /**
     * Bucle principal: espera un intervalo aleatorio, dispara un evento
     * aleatorio y repite indefinidamente.
     */
    @Override
    public void run() {
        while (true) {
            try {
                // Punto de chequeo cooperativo de pausa al inicio del ciclo
                control.chequearPausa();

                
                control.dormir((long) (Math.random() * 30001) + 30000);

                // Transición: justo antes de lanzar el evento. Garantiza que
                // ningún evento se inicia mientras el sistema esté pausado.
                control.chequearPausa();

                int tipoEvento = (int) (Math.random() * 4);
                long duracionEvento = (long) (Math.random() * 5001) + 5000; // 5 a 10 segundos

                switch (tipoEvento) {
                    case 0:
                        iniciarApagon(duracionEvento);
                        break;
                    case 1:
                        iniciarTormenta(duracionEvento);
                        break;
                    case 2:
                        iniciarEleven(duracionEvento);
                        break;
                    case 3:
                        iniciarRedMental(duracionEvento);
                        break;
                }

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    /**
     * Marca el inicio de un evento global en el contexto compartido
     */
    private void marcarInicioEvento(TipoEventoGlobal tipo, long duracion) {
        contexto.setTipoEventoActual(tipo);
        contexto.setInstanteFinEventoMs(System.currentTimeMillis() + duracion);
    }

    /**
     * Marca la finalización del evento global activo.
     */
    private void marcarFinEvento() {
        contexto.setTipoEventoActual(TipoEventoGlobal.NINGUNO);
        contexto.setInstanteFinEventoMs(0L);
    }

    // LÓGICA DE EVENTOS 
    private void iniciarApagon(long duracion) throws InterruptedException {
        log.log("EVENTO GLOBAL: Apagón del Laboratorio iniciado.");
        contexto.getApagonActivo().set(true);
        marcarInicioEvento(TipoEventoGlobal.APAGON, duracion);
        // Los portales quedan inutilizados automáticamente al leer esta bandera

        control.dormir(duracion);

        contexto.getApagonActivo().set(false);
        marcarFinEvento();
        log.log("EVENTO GLOBAL FIN: Apagón del Laboratorio.");
        // Despertamos a los niños atrapados en las barreras de los portales
        synchronized (contexto.getMonitorApagon()) {
            contexto.getMonitorApagon().notifyAll();
        }
    }

    private void iniciarTormenta(long duracion) throws InterruptedException {
        log.log("EVENTO GLOBAL: Tormenta del Upside Down iniciada.");
        contexto.getTormentaActiva().set(true);
        marcarInicioEvento(TipoEventoGlobal.TORMENTA, duracion);

        
        for (ZonaUpsideDown zona : zonasUpsideDown) {
            for (Niño n : zona.getNiñosEnZona()) {
                n.notificarTormenta();
            }
        }

        control.dormir(duracion);

        contexto.getTormentaActiva().set(false);
        marcarFinEvento();
        log.log("EVENTO GLOBAL FIN: Tormenta del Upside Down.");
    }

    private void iniciarEleven(long duracion) throws InterruptedException {
        log.log("EVENTO GLOBAL: Intervención de Eleven iniciada.");
        contexto.getElevenActiva().set(true);
        marcarInicioEvento(TipoEventoGlobal.ELEVEN, duracion);

        // Eleven usa sus poderes para liberar tantos niños como sangre haya
        int sangreDisponible = hawkins.getSangreTotalDepositada();
        int niñosRescatados = colmena.liberarNiños(sangreDisponible);
        if (niñosRescatados > 0) {
            hawkins.consumirSangre(niñosRescatados);
        }
        log.log("Eleven usa " + niñosRescatados + " unidades de sangre para liberar niños.");

        // Paralizamos a los Demogorgons enviándoles una interrupción
        for (ZonaUpsideDown zona : zonasUpsideDown) {
            for (Demogorgon d : zona.getDemogorgonsEnZona()) {
                d.interrupt();
            }
        }

        control.dormir(duracion);

        contexto.getElevenActiva().set(false);
        marcarFinEvento();
        log.log("EVENTO GLOBAL FIN: Intervención de Eleven.");
        // Liberamos a los Demogorgons paralizados
        synchronized (contexto.getMonitorEleven()) {
            contexto.getMonitorEleven().notifyAll();
        }
    }

    private void iniciarRedMental(long duracion) throws InterruptedException {
        log.log("EVENTO GLOBAL: La Red Mental iniciada.");
        contexto.getRedMentalActiva().set(true);
        marcarInicioEvento(TipoEventoGlobal.RED_MENTAL, duracion);
        // El Mindflayer conecta con los Demogorgons, que buscarán la zona más poblada

        control.dormir(duracion);

        contexto.getRedMentalActiva().set(false);
        marcarFinEvento();
        log.log("EVENTO GLOBAL FIN: La Red Mental.");
    }

    /**
     * Devuelve la zona del Upside Down con mayor número de niños presentes
     * en el momento de la consulta. Auxiliar para el evento Red Mental.
     *
     * @return zona con más niños
     */
    public ZonaUpsideDown obtenerZonaMasPoblada() {
        ZonaUpsideDown elegida = zonasUpsideDown[0];
        int max = -1;
        for (ZonaUpsideDown zona : zonasUpsideDown) {
            int niños = zona.getNiñosEnZona().size();
            if (niños > max) {
                max = niños;
                elegida = zona;
            }
        }
        return elegida;
    }
}
