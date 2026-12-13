package poo.pl_hawkins;

import java.util.concurrent.atomic.AtomicBoolean;

public class ControlSimulacion {

    /**
     * Tamaño máximo de cada estapa de sueño cooperativo
     */
    private static final long ETAPA_PAUSA_MS = 200;

    private final AtomicBoolean pausado = new AtomicBoolean(false);
    private final Object monitor = new Object();

    /**
     * Marca la simulación como pausada y despierta a todos los hilos que
     * estuvieran en dormir para que vuelvan a comprobar la
     * bandera y queden bloqueados en su próximo chequearPausa
     */
    public void pausar() {
        synchronized (monitor) {
            pausado.set(true);
            monitor.notifyAll();
        }
    }

    /**
     * Reanuda la simulación, despertando a todos los hilos bloqueados en
     * Pausa y dormir
     */
    public void reanudar() {
        synchronized (monitor) {
            pausado.set(false);
            monitor.notifyAll();
        }
    }

    /**
     * Punto de chequeo cooperativo si la simulación está pausada el hilo
     * llamante se bloquea hasta que se invoque reaunudar
     *
     * @throws InterruptedException si el hilo es interrumpido durante la espera
     */
    public void chequearPausa() throws InterruptedException {
        synchronized (monitor) {
            while (pausado.get()) {
                monitor.wait();
            }
        }
    }

    /**
     * Internamente duerme comprobando la pausa entre cada trozo 
     *
     * @param ms tiempo total a dormir (efectivo, sin contar pausas)
     * @throws InterruptedException si el hilo es interrumpido mientras duerme
     */
    public void dormir(long ms) throws InterruptedException {
        if (ms <= 0) {
            return;
        }
        long restante = ms;
        while (restante > 0) {
            chequearPausa();
            long pausa = Math.min(restante, ETAPA_PAUSA_MS);
            long inicio = System.currentTimeMillis();
            synchronized (monitor) {
                
                if (pausado.get()) {
                    continue;
                }
                
                monitor.wait(pausa);
            }
            long elapsed = System.currentTimeMillis() - inicio;

            if (!pausado.get()) {
                restante -= elapsed;
            }
        }
    }

    /**
     * @return true si la simulación está actualmente pausada
     */
    public boolean isPausado() {
        return pausado.get();
    }
}
