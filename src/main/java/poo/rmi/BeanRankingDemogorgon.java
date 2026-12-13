package poo.rmi;

import java.io.Serializable;

public class BeanRankingDemogorgon implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String idDemogorgon;
    private final int capturas;

    /**
     * @param idDemogorgon identificador del demogorgon
     * @param capturas     número de capturas acumuladas por este demogorgon
     */
    public BeanRankingDemogorgon(String idDemogorgon, int capturas) {
        this.idDemogorgon = idDemogorgon;
        this.capturas = capturas;
    }

    /** @return identificador del demogorgon. */
    public String getIdDemogorgon() {
        return idDemogorgon;
    }

    /** @return número de capturas acumuladas. */
    public int getCapturas() {
        return capturas;
    }

    /** @return formato para mostrar las capturas y el demogorgon. */
    @Override
    public String toString() {
        return idDemogorgon + " (" + capturas + ")";
    }
}
