import java.util.ArrayList;
import java.util.List;

public class RutaDestino {

    private final int idRuta;
    private final String nombreRuta;
    private final List<Camion> camionesAsignados;

    public RutaDestino(int idRuta, String nombreRuta) {

        if (idRuta <= 0) {
            throw new IllegalArgumentException("El identificador debe ser mayor que cero.");
        }

        if (nombreRuta == null || nombreRuta.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre de la ruta no puede estar vacio.");
        }

        this.idRuta = idRuta;
        this.nombreRuta = nombreRuta.trim();
        this.camionesAsignados = new ArrayList<>();
    }

    public int getIdRuta() {
        return idRuta;
    }

    public String getNombreRuta() {
        return nombreRuta;
    }

    public void agregarCamion(Camion camion) {

        if (camion == null) {
            throw new IllegalArgumentException("El camion no puede ser nulo.");
        }

        if (buscarCamion(camion.getNumeroCamion()) != null) {
            throw new IllegalArgumentException("El numero de camion ya esta registrado.");
        }

        camionesAsignados.add(camion);
    }

    public Camion buscarCamion(int numeroCamion) {

        for (Camion camion : camionesAsignados) {
            if (camion.getNumeroCamion() == numeroCamion) {
                return camion;
            }
        }

        return null;
    }

    public boolean eliminarCamion(int numeroCamion) {

        Camion camion = buscarCamion(numeroCamion);

        if (camion == null) {
            return false;
        }

        camionesAsignados.remove(camion);
        return true;
    }

    public Camion obtenerCamionPorPreferencia(String preferencia) {

        if (preferencia == null) {
            return null;
        }

        for (Camion camion : camionesAsignados) {
            if (camion.getTipoTrayecto().equalsIgnoreCase(preferencia.trim())) {
                return camion;
            }
        }

        return null;
    }

    public int getCantidadCamiones() {
        return camionesAsignados.size();
    }

    public boolean tieneCamiones() {
        return !camionesAsignados.isEmpty();
    }

    public void mostrarCamiones() {

        if (!tieneCamiones()) {
            System.out.println("Esta ruta no tiene camiones registrados.");
            return;
        }

        System.out.println("Camiones de la ruta: " + nombreRuta);

        for (Camion camion : camionesAsignados) {
            System.out.println(
                    "Unidad: " + camion.getNumeroCamion()
                    + " | Trayecto: " + camion.getTipoTrayecto()
            );
        }
    }

    public List<Camion> getCamionesAsignados() {
        return new ArrayList<>(camionesAsignados);
    }

    @Override
    public String toString() {
        return "Ruta " + idRuta + " - " + nombreRuta
                + " | Camiones registrados: " + getCantidadCamiones();
    }
}
