package poo.rmi.servidor;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import poo.pl_hawkins.Colmena;
import poo.pl_hawkins.ContextoEventos;
import poo.pl_hawkins.ControlSimulacion;
import poo.pl_hawkins.Demogorgon;
import poo.pl_hawkins.Portal;
import poo.pl_hawkins.ZonaHawkins;
import poo.pl_hawkins.ZonaUpsideDown;
import poo.rmi.BeanEstadoEvento;
import poo.rmi.BeanEstadoSistema;
import poo.rmi.BeanRankingDemogorgon;
import poo.rmi.InterfaceHawkins;

public class ServicioHawkinsImpl extends UnicastRemoteObject implements InterfaceHawkins {

    private static final long serialVersionUID = 1L;

    private final ZonaHawkins hawkins;
    private final ZonaUpsideDown[] zonasUpsideDown;
    private final Portal[] portales;
    private final Colmena colmena;
    private final ContextoEventos contexto;
    private final ControlSimulacion control;

    /**
     * @param hawkins         zona segura de Hawkins
     * @param zonasUpsideDown zonas inseguras del Upside Down
     * @param portales        portales del sistema
     * @param colmena         almacén de víctimas y registro global de demogorgons
     * @param contexto        contexto de eventos globales
     * @param control         control de pausa/reanudación
     * @throws RemoteException si falla la exportación del objeto remoto
     */
    public ServicioHawkinsImpl(ZonaHawkins hawkins, ZonaUpsideDown[] zonasUpsideDown, Portal[] portales, Colmena colmena, ContextoEventos contexto,
            ControlSimulacion control) throws RemoteException {
        super();
        this.hawkins = hawkins;
        this.zonasUpsideDown = zonasUpsideDown;
        this.portales = portales;
        this.colmena = colmena;
        this.contexto = contexto;
        this.control = control;
    }

    // Métodos remotos 
    @Override
    public int getNumNiñosEnHawkins() throws RemoteException {
        return hawkins.getNumNiñosCallePrincipal() + hawkins.getNumNiñosSotano() + hawkins.getNumNiñosRadio();
    }

    @Override
    public int[] getNumNiñosEnPortales() throws RemoteException {

        int[] listaNiñosPortales = new int[portales.length];
        for (int i = 0; i < portales.length; i++) {
            // contamos a los que esperan para ir, los que cruzan, y los de regreso.
            listaNiñosPortales[i] = portales[i].getNumNiñosEsperandoIda() + portales[i].getNumNiñosCruzando() + portales[i].getNumNiñosEsperandoVuelta();
        }
        return listaNiñosPortales;
    }

    @Override
    public int[] getNumNiñosEnZonasUpsideDown() throws RemoteException {

        int[] listaNiñosUpsideDown = new int[zonasUpsideDown.length];
        for (int i = 0; i < zonasUpsideDown.length; i++) {
            listaNiñosUpsideDown[i] = zonasUpsideDown[i].getNumNiñosEnZona();
        }
        return listaNiñosUpsideDown;
    }

    @Override
    public int getNumNiñosEnColmena() throws RemoteException {
        return colmena.getNumNiñosCapturados();
    }

    @Override
    public int[] getNumDemogorgonsEnZonas() throws RemoteException {

        int[] listaDemogorgonsZonas = new int[zonasUpsideDown.length];
        for (int i = 0; i < zonasUpsideDown.length; i++) {
            listaDemogorgonsZonas[i] = zonasUpsideDown[i].getNumDemogorgonsEnZona();
        }
        return listaDemogorgonsZonas;
    }

    @Override
    public List<BeanRankingDemogorgon> getRankingTop3() throws RemoteException {
        
        // Copia de los demogorgons registrados, ordenados por capturas DESC.
        List<Demogorgon> copiaDemogorgons = new ArrayList<>(colmena.getRegistroDemogorgons());
        copiaDemogorgons.sort(Comparator.comparingInt(Demogorgon::getCapturasPropias).reversed());

        List<BeanRankingDemogorgon> top3 = new ArrayList<>();
        int limite = Math.min(3, copiaDemogorgons.size());
        for (int i = 0; i < limite; i++) {
            Demogorgon d = copiaDemogorgons.get(i);
            top3.add(new BeanRankingDemogorgon(d.getIdDemogorgon(), d.getCapturasPropias()));
        }
        return top3;
    }

    @Override
    public BeanEstadoEvento getEstadoEventoActual() throws RemoteException {
        return new BeanEstadoEvento(
                contexto.getTipoEventoActual(),
                contexto.getTiempoRestanteEventoMs()
        );
    }

    // Pausa / Reanudación
    @Override
    public void pausarSimulacion() throws RemoteException {
        control.pausar();
    }

    @Override
    public void reanudarSimulacion() throws RemoteException {
        control.reanudar();
    }

    @Override
    public boolean estaPausado() throws RemoteException {
        return control.isPausado();
    }


    // Estado completo del Sistema (utilizado por el cliente para refresco automático)
    
    @Override
    public BeanEstadoSistema getEstadoCompleto() throws RemoteException {

        return new BeanEstadoSistema(getNumNiñosEnHawkins(), getNumNiñosEnPortales(), getNumNiñosEnZonasUpsideDown(),
                getNumNiñosEnColmena(), getNumDemogorgonsEnZonas(), getRankingTop3(), getEstadoEventoActual(), control.isPausado());
    }
}
