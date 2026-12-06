public class Parada {

    private static int contadorId = 1;

    private final int id;
    private final String nombre;
    private double distanciaSiguienteKm;
    private double velocidadPromedioKmh;

    private Parada anterior;
    private Parada siguiente;

    public Parada(String nombre, double distanciaSiguienteKm, double velocidadPromedioKmh) {

        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre de la parada no puede estar vacio.");
        }

        if (!Double.isFinite(distanciaSiguienteKm) || distanciaSiguienteKm < 0) {
            throw new IllegalArgumentException("La distancia no puede ser negativa ni invalida.");
        }

        if (!Double.isFinite(velocidadPromedioKmh) || velocidadPromedioKmh < 0) {
            throw new IllegalArgumentException("La velocidad no puede ser negativa ni invalida.");
        }

        if (distanciaSiguienteKm > 0 && velocidadPromedioKmh == 0) {
            throw new IllegalArgumentException("La velocidad debe ser mayor que cero.");
        }

        this.id = contadorId++;
        this.nombre = nombre.trim();
        this.distanciaSiguienteKm = distanciaSiguienteKm;
        this.velocidadPromedioKmh = velocidadPromedioKmh;
        this.anterior = null;
        this.siguiente = null;
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public double getDistanciaSiguienteKm() {
        return distanciaSiguienteKm;
    }

    public double getVelocidadPromedioKmh() {
        return velocidadPromedioKmh;
    }

    public Parada getAnterior() {
        return anterior;
    }

    public Parada getSiguiente() {
        return siguiente;
    }

    public void setAnterior(Parada anterior) {
        this.anterior = anterior;
    }

    public void setSiguiente(Parada siguiente) {
        this.siguiente = siguiente;
    }

    public double getTiempoSiguienteMinutos() {
        if (distanciaSiguienteKm == 0) {
            return 0.0;
        }

        return (distanciaSiguienteKm / velocidadPromedioKmh) * 60.0;
    }

    public void actualizarTramoSiguiente(double distanciaKm, double velocidadKmh) {

    if (!Double.isFinite(distanciaKm) || distanciaKm < 0) {
        throw new IllegalArgumentException("Distancia invalida.");
    }

    if (!Double.isFinite(velocidadKmh) || velocidadKmh < 0) {
        throw new IllegalArgumentException("Velocidad invalida.");
    }

    if (distanciaKm > 0 && velocidadKmh == 0) {
        throw new IllegalArgumentException("La velocidad debe ser mayor que cero.");
    }

    this.distanciaSiguienteKm = distanciaKm;
    this.velocidadPromedioKmh = velocidadKmh;
}

    @Override
    public String toString() {
        return "Parada #" + id + " - " + nombre;
    }
}
