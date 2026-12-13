package poo.pl_hawkins;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class ZonaHawkins {

    // Listas para almacenar qué niños hay en cada zona en todo momento
    private final Set<Niño> niñosCallePrincipal = ConcurrentHashMap.newKeySet();
    private final Set<Niño> niñosSotanoByers = ConcurrentHashMap.newKeySet();
    private final Set<Niño> niñosRadioWSQK = ConcurrentHashMap.newKeySet();

    /** Sangre total de Vecna depositada en Hawkins. */
    private final AtomicInteger sangreTotalDepositada = new AtomicInteger(0);

    public ZonaHawkins() {
    }

    /** Registra la entrada de un niño en la Calle Principal. */
    public void entrarCallePrincipal(Niño niño) {
        niñosCallePrincipal.add(niño);
    }

    /** Registra la salida de un niño de la Calle Principal. */
    public void salirCallePrincipal(Niño niño) {
        niñosCallePrincipal.remove(niño);
    }

    /** Registra la entrada de un niño en el Sótano de los Byers. */
    public void entrarSotano(Niño niño) {
        niñosSotanoByers.add(niño);
    }

    /** Registra la salida de un niño del Sótano de los Byers. */
    public void salirSotano(Niño niño) {
        niñosSotanoByers.remove(niño);
    }

    /** Registra la entrada de un niño en la Radio WSQK. */
    public void entrarRadio(Niño niño) {
        niñosRadioWSQK.add(niño);
    }

    /** Registra la salida de un niño de la Radio WSQK. */
    public void salirRadio(Niño niño) {
        niñosRadioWSQK.remove(niño);
    }

    /**
     * Incrementa atómicamente la sangre depositada en Hawkins por el niño.
     *
     * @param niño niño que deposita la unidad de sangre
     */
    public void depositarSangre(Niño niño) {
        int total = sangreTotalDepositada.incrementAndGet();
    }

    /**
     * Resta del contador la sangre consumida por Eleven al rescatar niños.
     *
     * @param cantidadGastada unidades de sangre a descontar
     */
    public void consumirSangre(int cantidadGastada) {
        sangreTotalDepositada.addAndGet(-cantidadGastada);
    }

    /** @return número de niños actualmente en la Calle Principal. */
    public int getNumNiñosCallePrincipal() {
        return niñosCallePrincipal.size();
    }

    /** @return vista del conjunto concurrente de niños en la Calle Principal. */
    public Set<Niño> getNiñosCallePrincipal() {
        return niñosCallePrincipal;
    }

    /** @return número de niños actualmente en el Sótano de los Byers. */
    public int getNumNiñosSotano() {
        return niñosSotanoByers.size();
    }

    /** @return vista del conjunto concurrente de niños en el Sótano. */
    public Set<Niño> getNiñosSotano() {
        return niñosSotanoByers;
    }

    /** @return número de niños actualmente en la Radio WSQK. */
    public int getNumNiñosRadio() {
        return niñosRadioWSQK.size();
    }

    /** @return vista del conjunto concurrente de niños en la Radio WSQK. */
    public Set<Niño> getNiñosRadio() {
        return niñosRadioWSQK;
    }

    /** @return sangre de Vecna depositada actualmente en Hawkins. */
    public int getSangreTotalDepositada() {
        return sangreTotalDepositada.get();
    }
}
    
