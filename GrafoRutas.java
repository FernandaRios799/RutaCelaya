import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * Grafo de rutas: cada ruta es un nodo y dos rutas estan conectadas
 * si comparten al menos una parada (ahi se puede hacer transbordo).
 *
 * Estructuras usadas:
 *  - HashMap / HashSet: busqueda rapida de rutas y paradas.
 *  - TreeMap: lista de paradas ordenada alfabeticamente.
 *  - Cola (propia): recorrido BFS para encontrar el camino con menos transbordos.
 *  - Pila (propia): para armar el camino en el orden correcto.
 */
public class GrafoRutas {

    public static final double ESPERA_TRANSBORDO_MIN = 5.0;

    // Un tramo del viaje: subir a una ruta en "desde" y bajar en "hasta".
    public static class Tramo {
        private final RutaDestino ruta;
        private final String desde;
        private final String hasta;
        private final ResultadoViaje viaje;

        public Tramo(RutaDestino ruta, String desde, String hasta, ResultadoViaje viaje) {
            this.ruta = ruta;
            this.desde = desde;
            this.hasta = hasta;
            this.viaje = viaje;
        }

        public RutaDestino getRuta() { return ruta; }
        public String getDesde() { return desde; }
        public String getHasta() { return hasta; }
        public ResultadoViaje getViaje() { return viaje; }
    }

    public static class PlanTransbordo {
        private final List<Tramo> tramos;

        public PlanTransbordo(List<Tramo> tramos) {
            this.tramos = tramos;
        }

        public List<Tramo> getTramos() { return tramos; }

        public int getTransbordos() { return tramos.size() - 1; }

        public double getDistanciaKm() {
            double total = 0.0;
            for (Tramo t : tramos) {
                total += t.getViaje().getDistanciaKm();
            }
            return total;
        }

        public double getTiempoMin() {
            double total = getTransbordos() * ESPERA_TRANSBORDO_MIN;
            for (Tramo t : tramos) {
                total += t.getViaje().getTiempoMin();
            }
            return total;
        }
    }

    private final Map<Integer, RutaDestino> rutasPorId = new HashMap<>();
    private final Map<Integer, RecorridoCamion> recorridoPorRuta = new HashMap<>();
    private final Map<Integer, Set<String>> paradasPorRuta = new HashMap<>();
    private final Map<Integer, List<Integer>> adyacencia = new HashMap<>();
    private final Map<String, String> nombresParadas = new TreeMap<>(); // minuscula -> nombre

    public GrafoRutas(SistemaRutas sistema) {
        construir(sistema);
    }

    // Se usa el recorrido LARGA de cada ruta (es el que tiene mas paradas).
    private RecorridoCamion recorridoBase(RutaDestino ruta) {

        Camion larga = ruta.obtenerCamionPorPreferencia("LARGA");

        if (larga != null) {
            return larga.getRecorrido();
        }

        for (Camion c : ruta.getCamionesAsignados()) {
            return c.getRecorrido();
        }

        return null;
    }

    private void construir(SistemaRutas sistema) {

        for (RutaDestino ruta : sistema.getRutas()) {
            RecorridoCamion rec = recorridoBase(ruta);

            if (rec == null) {
                continue;
            }

            int id = ruta.getIdRuta();
            Set<String> nombres = new HashSet<>();

            Parada p = rec.obtenerParada(0);

            while (p != null) {
                String clave = p.getNombre().toLowerCase();
                nombres.add(clave);

                if (!nombresParadas.containsKey(clave)) {
                    nombresParadas.put(clave, p.getNombre());
                }

                p = p.getSiguiente();
            }

            rutasPorId.put(id, ruta);
            recorridoPorRuta.put(id, rec);
            paradasPorRuta.put(id, nombres);
            adyacencia.put(id, new ArrayList<>());
        }

        // Dos rutas son vecinas si comparten alguna parada.
        List<Integer> ids = new ArrayList<>(rutasPorId.keySet());

        for (int i = 0; i < ids.size(); i++) {
            for (int j = i + 1; j < ids.size(); j++) {
                if (!paradasComunes(ids.get(i), ids.get(j)).isEmpty()) {
                    adyacencia.get(ids.get(i)).add(ids.get(j));
                    adyacencia.get(ids.get(j)).add(ids.get(i));
                }
            }
        }
    }

    private List<String> paradasComunes(int idA, int idB) {
        List<String> comunes = new ArrayList<>();

        for (String nombre : paradasPorRuta.get(idA)) {
            if (paradasPorRuta.get(idB).contains(nombre)) {
                comunes.add(nombre);
            }
        }

        return comunes;
    }

    // Todas las paradas conocidas, en orden alfabetico.
    public List<String> getParadasDisponibles() {
        return new ArrayList<>(nombresParadas.values());
    }

    public List<RutaDestino> rutasPorParada(String parada) {
        List<RutaDestino> resultado = new ArrayList<>();

        if (parada == null) {
            return resultado;
        }

        String clave = parada.trim().toLowerCase();

        for (Map.Entry<Integer, Set<String>> e : paradasPorRuta.entrySet()) {
            if (e.getValue().contains(clave)) {
                resultado.add(rutasPorId.get(e.getKey()));
            }
        }

        return resultado;
    }

    /**
     * Busca el viaje con menos transbordos usando BFS.
     * Devuelve null si no hay forma de llegar.
     */
    public PlanTransbordo buscar(String origen, String destino) {

        if (origen == null || destino == null) {
            throw new IllegalArgumentException("Origen y destino son obligatorios.");
        }

        String o = origen.trim().toLowerCase();
        String d = destino.trim().toLowerCase();

        if (!nombresParadas.containsKey(o)) {
            throw new IllegalArgumentException("La parada de origen no existe: " + origen.trim());
        }

        if (!nombresParadas.containsKey(d)) {
            throw new IllegalArgumentException("La parada de destino no existe: " + destino.trim());
        }

        if (o.equals(d)) {
            throw new IllegalArgumentException("El origen y el destino son la misma parada.");
        }

        // BFS con varios puntos de partida: todas las rutas que pasan por el origen.
        Cola<Integer> cola = new Cola<>();
        Map<Integer, Integer> padre = new HashMap<>();

        for (Map.Entry<Integer, Set<String>> e : paradasPorRuta.entrySet()) {
            if (e.getValue().contains(o)) {
                padre.put(e.getKey(), -1);
                cola.encolar(e.getKey());
            }
        }

        Integer meta = null;

        while (!cola.estaVacia()) {
            int actual = cola.desencolar();

            if (paradasPorRuta.get(actual).contains(d)) {
                meta = actual;
                break;
            }

            for (int vecino : adyacencia.get(actual)) {
                if (!padre.containsKey(vecino)) {
                    padre.put(vecino, actual);
                    cola.encolar(vecino);
                }
            }
        }

        if (meta == null) {
            return null;
        }

        // Se reconstruye el camino de la meta hacia el origen y la pila lo invierte.
        Pila<Integer> pila = new Pila<>();
        int nodo = meta;

        while (nodo != -1) {
            pila.push(nodo);
            nodo = padre.get(nodo);
        }

        List<Integer> camino = new ArrayList<>();

        while (!pila.estaVacia()) {
            camino.add(pila.pop());
        }

        return armarPlan(camino, nombresParadas.get(o), nombresParadas.get(d));
    }

    private PlanTransbordo armarPlan(List<Integer> camino, String origen, String destino) {

        List<Tramo> tramos = new ArrayList<>();
        String entrada = origen;

        for (int i = 0; i < camino.size(); i++) {
            int idRuta = camino.get(i);
            RecorridoCamion rec = recorridoPorRuta.get(idRuta);
            String salida;

            if (i == camino.size() - 1) {
                salida = destino;
            } else {
                salida = mejorTransbordo(idRuta, camino.get(i + 1), entrada, rec);

                if (salida == null) {
                    return null;
                }
            }

            ResultadoViaje viaje = PlanificadorViaje.planear(rec, entrada, salida);
            tramos.add(new Tramo(rutasPorId.get(idRuta), entrada, salida, viaje));
            entrada = salida;
        }

        return new PlanTransbordo(tramos);
    }

    // Entre las paradas que comparten dos rutas, elige donde bajar para viajar menos tiempo.
    private String mejorTransbordo(int idActual, int idSiguiente, String entrada, RecorridoCamion rec) {

        String mejor = null;
        double mejorTiempo = Double.MAX_VALUE;

        for (String clave : paradasComunes(idActual, idSiguiente)) {
            String nombre = nombresParadas.get(clave);

            if (nombre.equalsIgnoreCase(entrada)) {
                continue;
            }

            double tiempo = PlanificadorViaje.planear(rec, entrada, nombre).getTiempoMin();

            if (tiempo < mejorTiempo) {
                mejorTiempo = tiempo;
                mejor = nombre;
            }
        }

        return mejor;
    }
}
