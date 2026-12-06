/**
 * Guarda lo necesario para revertir una insercion o eliminacion de parada.
 * Las acciones se apilan en una Pila para poder "Deshacer".
 */
public class AccionEdicion {

    public enum Tipo { INSERCION, ELIMINACION }

    private final Tipo tipo;
    private final RecorridoCamion recorrido;
    private final String descripcion;

    private final String nombreParada;
    private final String nombreAnterior;      // null si la parada era la primera
    private final double distAnterior;        // tramo original de la parada anterior
    private final double velAnterior;
    private final double distParada;          // tramo de la parada afectada
    private final double velParada;

    public AccionEdicion(Tipo tipo, RecorridoCamion recorrido, String descripcion,
            String nombreParada, String nombreAnterior,
            double distAnterior, double velAnterior,
            double distParada, double velParada) {

        this.tipo = tipo;
        this.recorrido = recorrido;
        this.descripcion = descripcion;
        this.nombreParada = nombreParada;
        this.nombreAnterior = nombreAnterior;
        this.distAnterior = distAnterior;
        this.velAnterior = velAnterior;
        this.distParada = distParada;
        this.velParada = velParada;
    }

    public String getDescripcion() {
        return descripcion;
    }

    // Revierte la accion. Devuelve true si se pudo.
    public boolean revertir() {

        if (tipo == Tipo.INSERCION) {
            Parada anterior = recorrido.buscarParada(nombreAnterior);

            if (!recorrido.eliminarParada(nombreParada)) {
                return false;
            }

            // Eliminar fusiona tramos; aqui se restaura el tramo original.
            if (anterior != null) {
                anterior.actualizarTramoSiguiente(distAnterior, velAnterior);
            }

            return true;
        }

        // ELIMINACION: volver a meter la parada donde estaba.
        if (nombreAnterior == null) {
            return recorrido.insertarAlInicio(nombreParada, distParada, velParada);
        }

        return recorrido.insertarParada(nombreAnterior, nombreParada,
                distAnterior, velAnterior, distParada, velParada);
    }
}
