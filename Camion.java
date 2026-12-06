public class Camion {
    private final int numeroCamion;
    private final String tipoTrayecto;
    private final RecorridoCamion recorrido;

    public Camion(int numeroCamion, String tipoTrayecto, RecorridoCamion recorrido) {
        if (numeroCamion <= 0) {
            throw new IllegalArgumentException("El numero del camion debe ser positivo.");
        }

        if (tipoTrayecto == null || tipoTrayecto.trim().isEmpty()) {
            throw new IllegalArgumentException("El tipo de trayecto no puede estar vacio.");
        }

        String tipo = tipoTrayecto.trim().toUpperCase();

        if (!tipo.equals("CORTA") && !tipo.equals("LARGA")) {
            throw new IllegalArgumentException("El tipo de trayecto debe ser CORTA o LARGA.");
        }

        if (recorrido == null) {
            throw new IllegalArgumentException("El recorrido no puede ser nulo.");
        }

        this.numeroCamion = numeroCamion;
        this.tipoTrayecto = tipo;
        this.recorrido = recorrido;
    }

    public int getNumeroCamion() {
        return numeroCamion;
    }

    public String getTipoTrayecto() {
        return tipoTrayecto;
    }

    public RecorridoCamion getRecorrido() {
        return recorrido;
    }

    public boolean tieneRecorrido() {
        return !recorrido.estaVacio();
    }

    @Override
    public String toString() {
        return "Camion " + numeroCamion
                + " - Trayecto: " + tipoTrayecto
                + " - Paradas: " + recorrido.getCantidadLugares();
    }
}
