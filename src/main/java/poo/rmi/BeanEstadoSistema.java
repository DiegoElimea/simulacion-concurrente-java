package poo.rmi;

import java.io.Serializable;
import java.util.List;

public class BeanEstadoSistema implements Serializable {

    private static final long serialVersionUID = 1L;

    private final int numNiñosEnHawkins;
    private final int[] numNiñosEnPortales;
    private final int[] numNiñosEnZonasUpsideDown;
    private final int numNiñosEnColmena;
    private final int[] numDemogorgonsEnZonas;
    private final List<BeanRankingDemogorgon> rankingTop3;
    private final BeanEstadoEvento estadoEvento;
    private final boolean pausado;

    /**
     * Construye la representación del estado del sistema.
     *
     * @param numNiñosEnHawkins total de niños en zonas de Hawkins
     * @param numNiñosEnPortales niños por portal (esperando + cruzando + volviendo)
     * @param numNiñosEnZonasUpsideDown niños por zona del Upside Down
     * @param numNiñosEnColmena niños actualmente capturados
     * @param numDemogorgonsEnZonas demogorgons por zona del Upside Down
     * @param rankingTop3 top-3 demogorgons por capturas
     * @param estadoEvento evento global activo 
     * @param pausado es True si la simulación está pausada
     */
    public BeanEstadoSistema(int numNiñosEnHawkins, int[] numNiñosEnPortales, int[] numNiñosEnZonasUpsideDown, int numNiñosEnColmena, 
            int[] numDemogorgonsEnZonas, List<BeanRankingDemogorgon> rankingTop3, BeanEstadoEvento estadoEvento, boolean pausado) {
        
        this.numNiñosEnHawkins = numNiñosEnHawkins;
        this.numNiñosEnPortales = numNiñosEnPortales;
        this.numNiñosEnZonasUpsideDown = numNiñosEnZonasUpsideDown;
        this.numNiñosEnColmena = numNiñosEnColmena;
        this.numDemogorgonsEnZonas = numDemogorgonsEnZonas;
        this.rankingTop3 = rankingTop3;
        this.estadoEvento = estadoEvento;
        this.pausado = pausado;
    }

    /**
     * @return total de niños presentes en alguna zona de Hawkins.
     */
    public int getNumNiñosEnHawkins() {
        return numNiñosEnHawkins;
    }

    /**
     * @return niños por portal (orden BOSQUE, LAB, CENTRO, ALCANTARILLADO).
     */
    public int[] getNumNiñosEnPortales() {
        return numNiñosEnPortales;
    }

    /**
     * @return niños por zona del Upside Down.
     */
    public int[] getNumNiñosEnZonasUpsideDown() {
        return numNiñosEnZonasUpsideDown;
    }

    /**
     * @return niños actualmente cautivos en la Colmena.
     */
    public int getNumNiñosEnColmena() {
        return numNiñosEnColmena;
    }

    /**
     * @return demogorgons presentes en cada zona del Upside Down.
     */
    public int[] getNumDemogorgonsEnZonas() {
        return numDemogorgonsEnZonas;
    }

    /**
     * @return ranking de los 3 demogorgons con más capturas.
     */
    public List<BeanRankingDemogorgon> getRankingTop3() {
        return rankingTop3;
    }

    /**
     * @return estado del evento global activo en el momento del snapshot.
     */
    public BeanEstadoEvento getEstadoEvento() {
        return estadoEvento;
    }

    /**
     * @return true si la simulación está pausada.
     */
    public boolean isPausado() {
        return pausado;
    }
}
