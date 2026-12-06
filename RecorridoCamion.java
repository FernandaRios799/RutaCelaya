public class RecorridoCamion {

    private Parada primeraParada;
    private Parada ultimaParada;
    private int cantidadParadas;

    public RecorridoCamion() {
        primeraParada = null;
        ultimaParada = null;
        cantidadParadas = 0;
    }

    public boolean estaVacio() {
        return primeraParada == null;
    }

    public int getCantidadLugares() {
        return cantidadParadas;
    }

    public void agregarParada(String nombre, double distanciaSiguienteKm,
            double velocidadPromedioKmh) {

        if (buscarParada(nombre) != null) {
            throw new IllegalArgumentException("La parada ya existe.");
        }

        Parada nueva = new Parada(nombre, distanciaSiguienteKm,
                velocidadPromedioKmh);

        if (estaVacio()) {
            primeraParada = nueva;
            ultimaParada = nueva;
        } else {
            ultimaParada.setSiguiente(nueva);
            nueva.setAnterior(ultimaParada);
            ultimaParada = nueva;
        }

        cantidadParadas++;
    }

    // NUEVO: inserta una parada al inicio de la lista (la usa "Deshacer").
    public boolean insertarAlInicio(String nombre, double distanciaSiguienteKm,
            double velocidadPromedioKmh) {

        if (buscarParada(nombre) != null) {
            return false;
        }

        Parada nueva = new Parada(nombre, distanciaSiguienteKm,
                velocidadPromedioKmh);

        if (estaVacio()) {
            primeraParada = nueva;
            ultimaParada = nueva;
        } else {
            nueva.setSiguiente(primeraParada);
            primeraParada.setAnterior(nueva);
            primeraParada = nueva;
        }

        cantidadParadas++;
        return true;
    }

    public boolean insertarParada(String referencia, String nombre,
            double distanciaDesdeReferencia, double velocidadDesdeReferencia,
            double distanciaHastaSiguiente, double velocidadHastaSiguiente) {

        Parada actual = buscarParada(referencia);

        if (actual == null || buscarParada(nombre) != null) {
            return false;
        }

        Parada nueva = new Parada(nombre, distanciaHastaSiguiente,
                velocidadHastaSiguiente);

        Parada siguiente = actual.getSiguiente();

        actual.actualizarTramoSiguiente(distanciaDesdeReferencia,
                velocidadDesdeReferencia);

        nueva.setAnterior(actual);
        nueva.setSiguiente(siguiente);
        actual.setSiguiente(nueva);

        if (siguiente != null) {
            siguiente.setAnterior(nueva);
        } else {
            ultimaParada = nueva;
        }

        cantidadParadas++;
        return true;
    }

    public Parada buscarParada(String nombre) {

        if (nombre == null) {
            return null;
        }

        Parada actual = primeraParada;

        while (actual != null) {
            if (actual.getNombre().equalsIgnoreCase(nombre.trim())) {
                return actual;
            }

            actual = actual.getSiguiente();
        }

        return null;
    }

    public Parada buscarParadaPorId(int id) {

        Parada actual = primeraParada;

        while (actual != null) {
            if (actual.getId() == id) {
                return actual;
            }

            actual = actual.getSiguiente();
        }

        return null;
    }

    public Parada obtenerParada(int posicion) {

        if (posicion < 0 || posicion >= cantidadParadas) {
            return null;
        }

        Parada actual;

        if (posicion < cantidadParadas / 2) {
            actual = primeraParada;

            for (int i = 0; i < posicion; i++) {
                actual = actual.getSiguiente();
            }
        } else {
            actual = ultimaParada;

            for (int i = cantidadParadas - 1; i > posicion; i--) {
                actual = actual.getAnterior();
            }
        }

        return actual;
    }

    public boolean eliminarParada(String nombre) {

        Parada actual = buscarParada(nombre);

        if (actual == null) {
            return false;
        }

        Parada anterior = actual.getAnterior();
        Parada siguiente = actual.getSiguiente();

        if (anterior != null && siguiente != null) {

            double distancia = anterior.getDistanciaSiguienteKm()
                    + actual.getDistanciaSiguienteKm();

            double tiempo = anterior.getTiempoSiguienteMinutos()
                    + actual.getTiempoSiguienteMinutos();

            double velocidad = tiempo > 0
                    ? distancia * 60.0 / tiempo : 0.0;

            anterior.actualizarTramoSiguiente(distancia, velocidad);
        } else if (anterior != null) {
            anterior.actualizarTramoSiguiente(0.0, 0.0);
        }

        if (anterior != null) {
            anterior.setSiguiente(siguiente);
        } else {
            primeraParada = siguiente;
        }

        if (siguiente != null) {
            siguiente.setAnterior(anterior);
        } else {
            ultimaParada = anterior;
        }

        actual.setAnterior(null);
        actual.setSiguiente(null);

        cantidadParadas--;

        return true;
    }

    public double calcularDistanciaTotalKm() {

        double total = 0.0;
        Parada actual = primeraParada;

        while (actual != null) {
            total += actual.getDistanciaSiguienteKm();
            actual = actual.getSiguiente();
        }

        return total;
    }

    public double calcularTiempoTotalMinutos() {

        double total = 0.0;
        Parada actual = primeraParada;

        while (actual != null) {
            total += actual.getTiempoSiguienteMinutos();
            actual = actual.getSiguiente();
        }

        return total;
    }

    public String obtenerLugaresTexto() {

        StringBuilder resultado = new StringBuilder();
        Parada actual = primeraParada;

        while (actual != null) {
            if (resultado.length() > 0) {
                resultado.append(" -> ");
            }

            resultado.append(actual.getNombre());
            actual = actual.getSiguiente();
        }

        return resultado.toString();
    }

    public String obtenerLugaresTextoInverso() {

        StringBuilder resultado = new StringBuilder();
        Parada actual = ultimaParada;

        while (actual != null) {
            if (resultado.length() > 0) {
                resultado.append(" -> ");
            }

            resultado.append(actual.getNombre());
            actual = actual.getAnterior();
        }

        return resultado.toString();
    }

    public void mostrarRecorrido() {
        System.out.println(obtenerLugaresTexto());
    }

    public void mostrarRecorridoInverso() {
        System.out.println(obtenerLugaresTextoInverso());
    }
}
