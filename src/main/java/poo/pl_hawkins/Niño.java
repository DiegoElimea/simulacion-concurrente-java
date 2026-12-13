package poo.pl_hawkins;

import java.util.concurrent.atomic.AtomicBoolean;

public class Niño extends Thread {

    // Identificador único
    private final String idNiño;
    private boolean tieneSangre;

    // Estado concurrente del niño
    private final AtomicBoolean capturado = new AtomicBoolean(false);
    private final AtomicBoolean bajoAtaque = new AtomicBoolean(false);
    private final AtomicBoolean recolectando = new AtomicBoolean(false);
    private final AtomicBoolean enUpsideDown = new AtomicBoolean(false);

    // Señal para distinguir interrupciones provenientes del evento Tormenta
    // (recolección) de las provenientes de un Demogorgon (ataque).
    private final AtomicBoolean tormentaPendiente = new AtomicBoolean(false);

    // Monitores de control de estado
    private final Object monitorTraslado = new Object();
    private boolean enColmenaFisicamente = false;
    private final Object monitorCombate = new Object();

    // Recursos compartidos y estado global
    private final ZonaHawkins hawkins;
    private final Portal[] portales;
    private final ZonaUpsideDown[] zonasUpsideDown;
    private final Colmena colmena;
    private final ContextoEventos contexto;
    private final GestorLog log; // El Walkie-Talkie del niño
    private final ControlSimulacion control;

    private ZonaUpsideDown zonaActual = null;

    /**
     * @param idNiño          identificador único con formato {@code NXXXX}
     * @param hawkins         zonas seguras de Hawkins
     * @param portales        portales hacia el Upside Down
     * @param zonasUpsideDown zonas inseguras del Upside Down
     * @param colmena         almacén de niños capturados
     * @param contexto        contexto de eventos globales
     * @param log             gestor de log compartido (Walkie-Talkie)
     * @param control         control de pausa/reanudación
     */
    public Niño(String idNiño, ZonaHawkins hawkins, Portal[] portales,
            ZonaUpsideDown[] zonasUpsideDown, Colmena colmena,
            ContextoEventos contexto, GestorLog log, ControlSimulacion control) {

        this.idNiño = idNiño;
        this.hawkins = hawkins;
        this.portales = portales;
        this.zonasUpsideDown = zonasUpsideDown;
        this.colmena = colmena;
        this.contexto = contexto;
        this.log = log;
        this.control = control;
        this.tieneSangre = false;
    }

    /**
     * Bucle infinito del Niño
     */
    @Override
    public void run() {
        try {
            // Estado inicial en la Calle Principal
            control.chequearPausa();
            hawkins.entrarCallePrincipal(this);
            control.dormir(500);
            hawkins.salirCallePrincipal(this);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return;
        }

        while (true) {
            try {
                // Punto de chequeo cooperativo de pausa al iniciar el ciclo
                control.chequearPausa();

                if (getCapturado()) {
                    colmena.esperarRescate(this);
                    setCapturado(false);
                    synchronized (monitorTraslado) {
                        enColmenaFisicamente = false;
                    }

                    log.log("El niño " + idNiño + " ha sido rescatado por Eleven.");

                    // Transición: vuelve a la Calle Principal
                    control.chequearPausa();
                    hawkins.entrarCallePrincipal(this);
                    control.dormir((long) (Math.random() * 2001) + 3000);
                    hawkins.salirCallePrincipal(this);
                    continue;
                }

                // Transición: entra al Sótano Byers
                control.chequearPausa();
                log.log("El niño " + idNiño + " se prepara en el Sótano Byers.");
                hawkins.entrarSotano(this);
                control.dormir((long) ((Math.random() * 1001) + 1000));
                hawkins.salirSotano(this);

                // Transición: cruza al Upside Down
                control.chequearPausa();
                int indicePortal = (int) (Math.random() * 4);
                Portal portalElegido = portales[indicePortal];
                zonaActual = portalElegido.cruzarHaciaUpsideDown(this);
                log.log("El niño " + idNiño + " ha cruzado al " + zonaActual.getNombreZona() + ".");

                // Recolección
                recolectando.set(true);
                long tiempoRecoleccion = (long) ((Math.random() * 2001) + 3000);
                if (contexto.getTormentaActiva().get()) {
                    tiempoRecoleccion *= 2;
                }

                long tiempoRestante = tiempoRecoleccion;
                long tiempoInicio = System.currentTimeMillis();

                while (tiempoRestante > 0) {
                    try {
                        // dormir cooperativo: la pausa congela el tiempo de
                        // recolección y se responde en 200ms al pulsar pausa
                        control.dormir(tiempoRestante);
                        tiempoRestante = 0;
                    } catch (InterruptedException e) {
                        // Limpiamos el flag de interrupción para poder seguir
                        // durmiendo si la causa fue una notificación interna.
                        Thread.interrupted();

                        // Detección robusta del ataque
                        if (bajoAtaque.get() || !recolectando.get()) {
                            // Caso 1: Interrupción provocada por un Demogorgon
                            
                            log.log("El niño " + idNiño + " está bajo ataque en "
                                    + zonaActual.getNombreZona() + ". Intentando resistir...");
                            
                            resistirAtaque();

                            if (getCapturado()) {
                                log.log("El niño " + idNiño + " ha sido capturado.");
                                break;
                            } else {
                                log.log("El niño " + idNiño + " ha RESISTIDO el ataque con éxito.");
                                long tiempoPasado = System.currentTimeMillis() - tiempoInicio;
                                tiempoRestante = Math.max(0, tiempoRecoleccion - tiempoPasado);
                                recolectando.set(true);
                            }
                        } else if (tormentaPendiente.compareAndSet(true, false)) {
                            // Caso 2: Interrupción provocada por el evento Tormenta
                            // El tiempo restante (lo que aún faltaría dormir) se duplica.
                            tiempoRestante *= 2;
                            tiempoRecoleccion = tiempoRestante
                                    + (System.currentTimeMillis() - tiempoInicio);
                        } else {
                            // Caso 3: Interrupción espuria (no es ataque ni tormenta).
                            // La ignoramos y seguimos durmiendo lo que faltaba.
                            long tiempoPasado = System.currentTimeMillis() - tiempoInicio;
                            tiempoRestante = Math.max(0, tiempoRecoleccion - tiempoPasado);
                        }
                    }
                }

                // Cierre de la recolección. Se hace bajo monitorCombate, el mismo
                // que usan iniciarAtaquePorDemogorgon() y notificarTormenta(), para
                // que un ataque o una tormenta que llegue justo al terminar no
                // se pierda ni deje una interrupción pendiente.
                boolean atacadoAlTerminar;
                synchronized (monitorCombate) {
                    recolectando.set(false);
                    atacadoAlTerminar = bajoAtaque.get();
                }
                // Descartamos interrupciones que llegaron tarde: si quedaran
                // pendientes, el niño las recibiría al cruzar el portal y su hilo
                // terminaría con el portal marcado como ocupado.
                Thread.interrupted();
                tormentaPendiente.set(false);

                if (atacadoAlTerminar) {
                    log.log("El niño " + idNiño + " está bajo ataque en "
                            + zonaActual.getNombreZona() + ". Intentando resistir...");
                    resistirAtaque();
                    if (getCapturado()) {
                        log.log("El niño " + idNiño + " ha sido capturado.");
                    } else {
                        log.log("El niño " + idNiño + " ha RESISTIDO el ataque con éxito.");
                    }
                }

                // Transición: vuelve a Hawkins
                if (!getCapturado()) {
                    control.chequearPausa();
                    tieneSangre = true;
                    log.log("El niño " + idNiño + " ha recolectado sangre y regresa al portal.");
                    zonaActual.salirNiño(this);
                    salirUpsideDown();
                    zonaActual = null;

                    portalElegido.cruzarHaciaHawkins(this);

                    hawkins.depositarSangre(this);
                    tieneSangre = false;
                    log.log("El niño " + idNiño + " ha depositado la sangre en Hawkins.");

                    // Transición: entra a la Radio WSQK
                    control.chequearPausa();
                    log.log("El niño " + idNiño + " descansa en la Radio WSQK.");
                    hawkins.entrarRadio(this);
                    control.dormir((long) (Math.random() * 2001) + 2000);
                    hawkins.salirRadio(this);

                    // Transición: deambula por la Calle Principal
                    control.chequearPausa();
                    log.log("El niño " + idNiño + " deambula por la Calle Principal.");
                    hawkins.entrarCallePrincipal(this);
                    control.dormir((long) (Math.random() * 2001) + 3000);
                    hawkins.salirCallePrincipal(this);

                } else {
                    if (zonaActual != null) {
                        zonaActual.salirNiño(this);
                        salirUpsideDown();
                        zonaActual = null;
                    }
                    esperarTrasladoAColmena();
                }

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    /**
     * Invocado por el Demogorgon para iniciar un ataque contra
     * este niño. 
     *
     * @return true si el ataque puede iniciarse (el niño estaba recolectando)
     */
    public boolean iniciarAtaquePorDemogorgon() {
        // Garantiza atomicidad: Solo puede ser atacado si estaba recolectando.
        // El monitor hace que el cambio de estado y la interrupción sean un
        // único paso frente al cierre de la recolección en run().
        synchronized (monitorCombate) {
            if (recolectando.compareAndSet(true, false)) {
                bajoAtaque.set(true);
                this.interrupt(); // Despierta al niño de su espera de recolección
                return true;
            }
            return false;
        }
    }

    /**
     * Bloquea al niño en su monitor de combate hasta que el demogorgon
     * resuelva el resultado del ataque.
     */
    public void resistirAtaque() {
        synchronized (monitorCombate) {
            try {
                // El niño se bloquea mientras el demogorgon calcula
                while (bajoAtaque.get() && !getCapturado()) {
                    monitorCombate.wait();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /**
     * Llamado por el Demogorgon para comunicar el resultado del
     * ataque y desbloquear al niño.
     *
     * @param resultadoCaptura true si el niño es capturado
     */
    public void finalizarAtaquePorDemogorgon(boolean resultadoCaptura) {
        synchronized (monitorCombate) {
            setCapturado(resultadoCaptura);
            bajoAtaque.set(false);
            monitorCombate.notifyAll(); // Libera al niño para que evalúe si sobrevivió o fue capturado
        }
    }

    /**
     * Llamado por el GestorEventos al iniciar la Tormenta. Solo interrumpimos
     * al hilo si está realmente recolectando
     */
    public void notificarTormenta() {
        synchronized (monitorCombate) {
            if (recolectando.get()) {
                tormentaPendiente.set(true);
                this.interrupt();
            }
        }
    }

    /**
     * Bloquea al niño hasta que la Colmena confirme su llegada.
     * El niño no se considera dentro de la
     * Colmena hasta que el demogorgon ha completado el traslado.
     */
    public void esperarTrasladoAColmena() {
        synchronized (monitorTraslado) {
            try {
                while (!enColmenaFisicamente) {
                    monitorTraslado.wait();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /** Notifica que la Colmena ha confirmado físicamente la llegada del niño. */
    public void notificarLlegadaAColmena() {
        synchronized (monitorTraslado) {
            enColmenaFisicamente = true;
            monitorTraslado.notifyAll();
        }
    }

    /** @return identificador único del niño */
    public String getIdNiño() {
        return idNiño;
    }

    /** @return true si el niño está actualmente capturado en la Colmena. */
    public boolean getCapturado() {
        return this.capturado.get();
    }

    /** Cambia el estado de captura del niño. */
    public void setCapturado(boolean capturado) {
        this.capturado.set(capturado);
    }

    /** @return true si el niño se encuentra físicamente en el Upside Down. */
    public boolean getEnUpsideDown() {
        return enUpsideDown.get();
    }

    /**
     * @return zona del Upside Down en la que se encuentra ahora mismo, o
     *         null si está fuera del Upside Down
     */
    public NombreZona getNombreZonaActual() {
        ZonaUpsideDown z = this.zonaActual;
        if (z == null) {
            return null;
        }
        return z.getNombreZona();
    }

    /** @return true si lleva una unidad de sangre sin depositar. */
    public boolean getTieneSangre() {
        return tieneSangre;
    }

    /** Marca al niño como presente en el Upside Down. */
    public void entrarUpsideDown() {
        enUpsideDown.set(true);
    }

    /** Marca al niño como ausente del Upside Down. */
    public void salirUpsideDown() {
        enUpsideDown.set(false);
    }
}
