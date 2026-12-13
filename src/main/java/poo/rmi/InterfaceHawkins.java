package poo.rmi;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface InterfaceHawkins extends Remote {

    /** Número total de niños presentes en alguna zona de Hawkins (Calle, Sótano, Radio). */
    int getNumNiñosEnHawkins() throws RemoteException;

    /** Número de niños esperando, cruzando o regresando en cada portal. */
    int[] getNumNiñosEnPortales() throws RemoteException;

    /** Número de niños presentes en cada zona del Upside Down. */
    int[] getNumNiñosEnZonasUpsideDown() throws RemoteException;

    /** Número de niños actualmente capturados en la Colmena. */
    int getNumNiñosEnColmena() throws RemoteException;

    /** Número de demogorgons presentes en cada zona del Upside Down. */
    int[] getNumDemogorgonsEnZonas() throws RemoteException;

    /** Ranking de los 3 demogorgons con mayor número de capturas. */
    List<BeanRankingDemogorgon> getRankingTop3() throws RemoteException;

    /** Estado del evento global activo (o NINGUNO si no hay ninguno). */
    BeanEstadoEvento getEstadoEventoActual() throws RemoteException;

    /** Detiene de forma cooperativa la ejecución del programa principal. */
    void pausarSimulacion() throws RemoteException;

    /** Reanuda la ejecución del programa principal previamente pausado. */
    void reanudarSimulacion() throws RemoteException;

    /** Indica si la simulación está actualmente pausada. */
    boolean estaPausado() throws RemoteException;

    /**
     * Devuelve una copia del estado del sistema en una sola
     * llamada RMI. Utilizado por el cliente para refrescar la GUI sin
     * necesidad de invocar uno por uno todos los getters.
     */
    BeanEstadoSistema getEstadoCompleto() throws RemoteException;
}
