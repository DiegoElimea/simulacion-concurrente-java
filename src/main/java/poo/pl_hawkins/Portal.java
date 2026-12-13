package poo.pl_hawkins;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

public class Portal {

    private final ZonaUpsideDown zonaDestino;
    private final NombreZona nombreZona;
    private final int tamGrupo;

    private final ReentrantLock lock = new ReentrantLock();

    // Variables de condición para despertar hilos de forma selectiva
    private final Condition esperandoSiguienteGrupo = lock.newCondition();
    private final Condition esperandoCompletarGrupo = lock.newCondition();
    private final Condition esperandoTurnoIda = lock.newCondition();
    private final Condition esperandoTurnoVuelta = lock.newCondition();

    // --- Estado de Formación de Grupo ---
    private int niñosEnGrupoActual = 0;
    private int niñosFaltanPorCruzar = 0;
    private boolean grupoEnTransito = false; // Bloquea a nuevos niños mientras el grupo actual cruza

    // --- Estado Físico del Portal ---
    private boolean portalOcupado = false;
    private int niñosEsperandoVuelta = 0;

    // Gestor Eventos
    private final ContextoEventos contextoEventos;

    // Control cooperativo de pausa/reanudación.
    
    private final ControlSimulacion control;

    // Colecciones concurrentes
    private final Set<Niño> niñosIda = ConcurrentHashMap.newKeySet();
    private final Set<Niño> niñosCruzando = ConcurrentHashMap.newKeySet();
    private final Set<Niño> niñosVuelta = ConcurrentHashMap.newKeySet();

    /**
     * @param destino          zona del Upside Down a la que conduce este portal
     * @param contextoEventos  contexto compartido para consultar el apagón
     * @param control          control de pausa cooperativa
     */
    public Portal(ZonaUpsideDown destino, ContextoEventos contextoEventos,
            ControlSimulacion control) {
        this.zonaDestino = destino;
        this.nombreZona = destino.getNombreZona();
        this.tamGrupo = obtenerTamañoGrupo(nombreZona);
        this.contextoEventos = contextoEventos;
        this.control = control;
    }

    /**
     * Cruza a un niño desde Hawkins al Upside Down respetando formación de
     * grupo, exclusión mutua, prioridad de regreso, apagón y pausa global.
     *
     * @param niño niño que solicita el cruce
     * @return zona del Upside Down de destino, donde el niño queda registrado
     * @throws InterruptedException si el hilo es interrumpido durante la espera
     */
    public ZonaUpsideDown cruzarHaciaUpsideDown(Niño niño) throws InterruptedException {

        niñosIda.add(niño);
   
        esperarFinDeApagon();
        control.chequearPausa();

        lock.lock();
        try {
            
            // Exclusividad y Formación del Grupo

            // Si el portal está siendo usado por un grupo (formándose o cruzando), el nuevo niño debe esperar.
            while (grupoEnTransito) {
                esperandoSiguienteGrupo.await();
            }

            niñosEnGrupoActual++;

            if (niñosEnGrupoActual < tamGrupo) {
                // No somos suficientes, esperamos a que lleguen más niños
                while (!grupoEnTransito) {
                    esperandoCompletarGrupo.await();
                }
            } else {
                // Soy el último niño necesario, cierro el grupo.
                grupoEnTransito = true;
                niñosFaltanPorCruzar = tamGrupo;
                esperandoCompletarGrupo.signalAll(); // Despierto a mis compañeros de grupo
            }

            //Gestión de Prioridad y Acceso Físico al Portal   
          
            // Cedemos el paso si el portal está ocupado (solo 1 niño a la vez)
            // o si hay alguien intentando regresar a Hawkins (tienen prioridad).
            while (portalOcupado || niñosEsperandoVuelta > 0) {
                esperandoTurnoIda.await();
            }

            portalOcupado = true; // Reservo el portal para cruzar

        } finally {
            lock.unlock();
        }

        //El Cruce (Fuera Del Cerrojo De Exclusión Mutua))
        
        // Bloque por Pausa antes del cruce físico, verificación del boton de pausado
        control.chequearPausa();

        niñosIda.remove(niño);
        niñosCruzando.add(niño);

        
        control.dormir(1000); // 1 segundo estimado de cruce

        niñosCruzando.remove(niño);

        // Simulación de llegada
        niño.entrarUpsideDown();
        zonaDestino.entrarNiño(niño);

        // Protocolo De Salida Y Notificaciones
        lock.lock();
        try {
            portalOcupado = false;
            niñosFaltanPorCruzar--;

            // Si soy el último niño del grupo en cruzar, abro el portal para el siguiente grupo
            if (niñosFaltanPorCruzar == 0) {
                grupoEnTransito = false;
                niñosEnGrupoActual = 0;
                esperandoSiguienteGrupo.signalAll(); // Despierto a los que esperan para formar un nuevo grupo
            }

            // Despertar al siguiente hilo. Priorizamos a los que vuelven a Hawkins
            despertarSiguiente();

        } finally {
            lock.unlock();
        }

        return zonaDestino;
    }

    /**
     * Cruza a un niño desde el Upside Down de regreso a Hawkins. Es un
     * cruce individual y prioritario sobre los grupos de ida.
     *
     * @param niño niño que regresa a Hawkins
     * @throws InterruptedException si el hilo es interrumpido durante la espera
     */
    public void cruzarHaciaHawkins(Niño niño) throws InterruptedException {

        niñosVuelta.add(niño);
        
        esperarFinDeApagon();
        control.chequearPausa();

        lock.lock();
        try {
            niñosEsperandoVuelta++;

            // Si el portal está ocupado, espera. 
            while (portalOcupado) {
                esperandoTurnoVuelta.await();
            }

            niñosEsperandoVuelta--;
            portalOcupado = true;

        } finally {
            lock.unlock();
        }

        
        control.chequearPausa();

        
        niñosVuelta.remove(niño);
        niñosCruzando.add(niño);
        control.dormir(1000);

        niñosCruzando.remove(niño);

        // Salida
        lock.lock();
        try {
            portalOcupado = false;
            despertarSiguiente();
        } finally {
            lock.unlock();
        }
    }

    /**
     * Bloquea al hilo llamante mientras el evento Apagón esté activo. 
     */
    private void esperarFinDeApagon() throws InterruptedException {
        synchronized (contextoEventos.getMonitorApagon()) {
            while (contextoEventos.getApagonActivo().get()) {
                contextoEventos.getMonitorApagon().wait();
            }
        }
    }

    /**
     * Método auxiliar para centralizar la lógica de prioridad al despertar
     * hilos.
     */
    private void despertarSiguiente() {
        if (niñosEsperandoVuelta > 0) {
            esperandoTurnoVuelta.signal(); // Despierta solo a 1 niño que quiere volver
        } else {
            esperandoTurnoIda.signal();    // Despierta solo a 1 niño del grupo que está cruzando
        }
    }

    /**
     * Tamaños de zonas 
     */
    private int obtenerTamañoGrupo(NombreZona zona) {
        switch (zona) {
            case BOSQUE:
                return 2;
            case LABORATORIO:
                return 3;
            case CENTRO_COMERCIAL:
                return 4;
            case ALCANTARILLADO:
                return 2;
            default:
                return 1;
        }
    }

    /** @return zona del Upside Down a la que conduce el portal. */
    public NombreZona getNombreZona() {
        return nombreZona;
    }

    /** @return tamaño de grupo requerido para cruzar este portal. */
    public int getTamGrupo() {
        return tamGrupo;
    }

    /** @return número de niños esperando para cruzar de ida. */
    public int getNumNiñosEsperandoIda() {
        return niñosIda.size();
    }

    /** @return número de niños actualmente atravesando físicamente el portal. */
    public int getNumNiñosCruzando() {
        return niñosCruzando.size();
    }

    /** @return número de niños esperando para regresar a Hawkins. */
    public int getNumNiñosEsperandoVuelta() {
        return niñosVuelta.size();
    }

    /** @return vista del conjunto concurrente de niños esperando ida. */
    public Set<Niño> getNiñosEsperandoIda() {
        return niñosIda;
    }

    /** @return vista del conjunto concurrente de niños cruzando. */
    public Set<Niño> getNiñosCruzando() {
        return niñosCruzando;
    }

    /** @return vista del conjunto concurrente de niños esperando vuelta. */
    public Set<Niño> getNiñosEsperandoVuelta() {
        return niñosVuelta;
    }
}
