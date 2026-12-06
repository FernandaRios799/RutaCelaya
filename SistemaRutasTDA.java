public interface SistemaRutasTDA {

    void registrarRuta(RutaDestino ruta);

    void mostrarRutasDisponibles();

    RutaDestino buscarRutaPorId(int idRuta);

    boolean eliminarRuta(int idRuta);

    int getCantidadRutas();
}