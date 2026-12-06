import java.util.ArrayList;
import java.util.List;

public class SistemaRutas implements SistemaRutasTDA {
    private final List<RutaDestino> rutas;

    public SistemaRutas() {
        this.rutas = new ArrayList<>();
    }

    @Override
    public void registrarRuta(RutaDestino ruta) {
        if (ruta == null) {
            throw new IllegalArgumentException("La ruta no puede ser nula.");
        }

        if (buscarRutaPorId(ruta.getIdRuta()) != null) {
            throw new IllegalArgumentException("Ya existe una ruta con ese ID.");
        }

        rutas.add(ruta);
    }

    @Override
    public void mostrarRutasDisponibles() {
        System.out.println("=== RUTAS DISPONIBLES ===");

        if (rutas.isEmpty()) {
            System.out.println("No hay rutas registradas.");
            return;
        }

        for (RutaDestino ruta : rutas) {
            System.out.printf("%d) %s%n",
                    ruta.getIdRuta(),
                    ruta.getNombreRuta());
        }
    }

    @Override
    public RutaDestino buscarRutaPorId(int idRuta) {
        for (RutaDestino ruta : rutas) {
            if (ruta.getIdRuta() == idRuta) {
                return ruta;
            }
        }

        return null;
    }

    public boolean eliminarRuta(int idRuta) {
        RutaDestino ruta = buscarRutaPorId(idRuta);

        if (ruta == null) {
            return false;
        }

        rutas.remove(ruta);
        return true;
    }

    public int getCantidadRutas() {
        return rutas.size();
    }

    public boolean estaVacio() {
        return rutas.isEmpty();
    }

    public List<RutaDestino> getRutas() {
        return new ArrayList<>(rutas);
    }
}
