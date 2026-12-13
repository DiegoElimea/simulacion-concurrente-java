package poo.pl_hawkins;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
// import java.util.concurrent.atomic.AtomicInteger;

public class ZonaUpsideDown {

    private final Set<Niño> niñosEnZona = ConcurrentHashMap.newKeySet();
    private final Set<Demogorgon> demogorgonEnZona = ConcurrentHashMap.newKeySet();

    private final NombreZona nombreZona;

    /**
     * @param nombre identificador de la zona representada
     */
    public ZonaUpsideDown(NombreZona nombre) {

        this.nombreZona = nombre;

    }

    /** Registra la entrada de un demogorgon en la zona. */
    public void entrarDemogorgon(Demogorgon demogorgon) {
        demogorgonEnZona.add(demogorgon);
    }

    /** Registra la salida de un demogorgon de la zona. */
    public void salirDemogorgon(Demogorgon demogorgon) {
        demogorgonEnZona.remove(demogorgon);
    }

    /** Registra la entrada de un niño en la zona (tras cruzar el portal). */
    public void entrarNiño(Niño niño) {
        niñosEnZona.add(niño);
    }

    /** Registra la salida de un niño de la zona (al regresar a Hawkins o al ser capturado). */
    public void salirNiño(Niño niño) {
        niñosEnZona.remove(niño);
    }

    /** @return identificador de la zona. */
    public NombreZona getNombreZona() {
        return nombreZona;
    }

    /** @return número de demogorgons actualmente en la zona. */
    public int getNumDemogorgonsEnZona() {
        return demogorgonEnZona.size();
    }

    /** @return vista del conjunto concurrente de demogorgons en la zona. */
    public Set<Demogorgon> getDemogorgonsEnZona() {
        return demogorgonEnZona;
    }

    /** @return número de niños actualmente en la zona. */
    public int getNumNiñosEnZona() {
        return niñosEnZona.size();
    }

    /** @return vista del conjunto concurrente de niños en la zona. */
    public Set<Niño> getNiñosEnZona() {
        return niñosEnZona;
    }

}
