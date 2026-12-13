package poo.pl_hawkins;

import java.util.concurrent.atomic.AtomicInteger;

public class Demogorgon extends Thread {

    private final String idDemogorgon;
    private static final AtomicInteger contadorGeneral = new AtomicInteger(-1);
    private final AtomicInteger capturasPropias = new AtomicInteger(0);

    // Topología y estado del mundo
    private final ZonaUpsideDown[] zu;
    private final Colmena colmena;
    private final ContextoEventos contexto;
    private final GestorLog log;
    private final ControlSimulacion control;

    private ZonaUpsideDown zonaActual;

    /**
     * @param zu zonas del Upside Down por las que se desplaza
     * @param colmena destino de las víctimas tras una captura
     * @param contexto contexto de eventos globales
     * @param log gestor de log compartido
     * @param control control de pausa/reanudación
     */
    public Demogorgon(ZonaUpsideDown[] zu, Colmena colmena, ContextoEventos contexto,
            GestorLog log, ControlSimulacion control) {

        this.idDemogorgon = generarId();
        this.zu = zu;
        this.colmena = colmena;
        this.contexto = contexto;
        this.log = log;
        this.control = control;
    }

    @Override
    public void run() {
        while (true) {
            try {
                // Punto de chequeo cooperativo de pausa
                control.chequearPausa();

                if (contexto.getElevenActiva().get()) {
                    paralizarPorEleven();
                    continue;
                }

                //Eleccion zona
                if (contexto.getApagonActivo().get()) {

                    if (zonaActual == null) {
                        int random = (int) (Math.random() * 4);
                        zonaActual = elegirZona(random);
                        log.log("El demogorgon " + idDemogorgon + " entra en el "
                                + zonaActual.getNombreZona());
                    }
                } else if (contexto.getRedMentalActiva().get()) {
                    ZonaUpsideDown destino = obtenerZonaMasPoblada();
                    if (zonaActual != destino) {
                        if (zonaActual != null) {
                            zonaActual.salirDemogorgon(this);
                        }
                        zonaActual = destino;
                        zonaActual.entrarDemogorgon(this);
                        log.log("El demogorgon " + idDemogorgon + " es dirigido psíquicamente al "
                                + zonaActual.getNombreZona());
                    }
                } else {
                    int random = (int) (Math.random() * 4);
                    zonaActual = elegirZona(random);
                    log.log("El demogorgon " + idDemogorgon + " entra en el " + zonaActual.getNombreZona());
                }

                //Ataque o espera
                try {
                    Niño[] objetivos = zonaActual.getNiñosEnZona().toArray(new Niño[0]);

                    if (objetivos.length == 0) {
                        long tiempoEspera = (long) (Math.random() * 1000) + 4000;
                        if (contexto.getTormentaActiva().get()) {
                            tiempoEspera /= 2;
                        }
                        // dormir cooperativo para responder a la pausa
                        control.dormir(tiempoEspera);

                    } else {
                        int indiceAleatorio = (int) (Math.random() * objetivos.length);
                        Niño victima = objetivos[indiceAleatorio];

                        boolean ataqueExitoso = atacarNiño(victima);

                        if (ataqueExitoso) {
                            int totalPropias = capturasPropias.incrementAndGet();

                            // LOG ESTRICTO DEL ENUNCIADO
                            log.log("El demogorgon " + idDemogorgon + " ataca al niño "
                                    + victima.getIdNiño() + " (capturas: " + totalPropias + ")");

                            long tiempoTraslado = (long) (Math.random() * 500) + 500;
                            if (contexto.getTormentaActiva().get()) {
                                tiempoTraslado /= 2;
                            }

                            try {
                                control.dormir(tiempoTraslado);
                            } catch (InterruptedException ie) {
                                colmena.insertarEnColmena(victima);
                                throw ie;
                            }

                            // Transición: el demogorgon traslada a la víctima a la Colmena
                            control.chequearPausa();
                            colmena.insertarEnColmena(victima);
                        } else {

                            long tiempoEspera = (long) (Math.random() * 500) + 500;
                            if (contexto.getTormentaActiva().get()) {
                                tiempoEspera /= 2;
                            }
                            control.dormir(tiempoEspera);
                        }
                    }
                } finally {
                    //abandono de zona
                    // Durante el apagón el demogorgon no se mueve: mantiene zonaActual.
                    if (zonaActual != null && !contexto.getApagonActivo().get()) {
                        log.log("El demogorgon " + idDemogorgon + " abandona " + zonaActual.getNombreZona());
                        zonaActual.salirDemogorgon(this);
                        zonaActual = null;
                    }
                }

            } catch (InterruptedException e) {

                Thread.interrupted();

                if (contexto.getElevenActiva().get()) {
                    paralizarPorEleven();
                }
                
            }
        }
    }

    /**
     * Bloquea al hilo del demogorgon hasta que el evento Eleven termine.
     */
    private void paralizarPorEleven() {
        log.log("El demogorgon " + idDemogorgon + " ha sido paralizado por Eleven.");
        synchronized (contexto.getMonitorEleven()) {
            try {
                while (contexto.getElevenActiva().get()) {
                    contexto.getMonitorEleven().wait();
                }
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /**
     * Selecciona la zona indicada y registra al demogorgon en ella.
     *
     * @param indice índice de la zona destino dentro del array de zonas
     * @return zona en la que se ha registrado
     */
    public ZonaUpsideDown elegirZona(int indice) {
        ZonaUpsideDown z = zu[indice];
        z.entrarDemogorgon(this);
        return z;
    }

    /**
     * Intenta atacar al niño indicado. Devuelve true si la captura es exitosa.
     */
    public boolean atacarNiño(Niño n) throws InterruptedException {
        boolean exito = false;

        NombreZona zonaNiño = n.getNombreZonaActual();
        ZonaUpsideDown miZona = this.zonaActual;

        if (zonaNiño == null || miZona == null) {
            return false;
        }

        boolean ataqueIniciado = false;
        try {
            if (n.getEnUpsideDown() && zonaNiño == miZona.getNombreZona()) {
                if (!n.iniciarAtaquePorDemogorgon()) {
                    return false;
                }
                ataqueIniciado = true;
                log.log("Demogorgon " + idDemogorgon + " inicia ataque físico a " + n.getIdNiño());

                long duracionAtaque = (long) (Math.random() * 1001) + 500;
                if (contexto.getTormentaActiva().get()) {
                    duracionAtaque /= 2; // EVENTO: Tormenta
                }

                control.dormir(duracionAtaque);

                // Probabilidad de éxito del niño: 2/3 (0 y 1 sobreviven, 2 es capturado)
                int probabilidad = (int) (Math.random() * 3);

                if (probabilidad < 2) {
                    log.log("Resultado: Ataque de " + idDemogorgon + " a " + n.getIdNiño() + " ha FALLADO.");
                    n.finalizarAtaquePorDemogorgon(false); // Resiste
                } else {
                    log.log("Resultado: Ataque de " + idDemogorgon + " a " + n.getIdNiño() + " ha sido EXITOSO.");
                    exito = true;
                    n.finalizarAtaquePorDemogorgon(true); // Capturado
                }
            }
        } catch (InterruptedException e) {
            // Si el ataque es interrumpido a la mitad (ej. por Eleven), el
            // niño escapa. Liberamos la condición bajoAtaque y propagamos la
            // interrupción para que el bucle principal pueda paralizarse.
            if (ataqueIniciado) {
                n.finalizarAtaquePorDemogorgon(false);
            }
            throw e;
        }

        return exito;
    }

    // Método auxiliar para el evento de La Red Mental
    private ZonaUpsideDown obtenerZonaMasPoblada() {
        ZonaUpsideDown elegida = zu[0];
        int maxNinos = -1;
        for (ZonaUpsideDown zona : zu) {
            int poblacion = zona.getNiñosEnZona().size();
            if (poblacion > maxNinos) {
                maxNinos = poblacion;
                elegida = zona;
            }
        }
        return elegida;
    }

    /**
     * @return identificador único .
     */
    public String getIdDemogorgon() {
        return idDemogorgon;
    }

    /**
     * @return número de capturas acumuladas por este demogorgon.
     */
    public int getCapturasPropias() {
        return capturasPropias.get();
    }

    /**
     *
     * Genera el siguiente id a partir de un contador atomico estatico
     *
     * @return id
     */
    public static String generarId() {
        int n = contadorGeneral.incrementAndGet();
        String numero = "0000" + n;
        return "D" + numero.substring(numero.length() - 4);
    }
}
