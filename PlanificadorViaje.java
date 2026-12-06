import java.util.ArrayList;
import java.util.List;

/**
 * Planea un viaje entre dos paradas del mismo recorrido.
 * Si el destino esta antes que el origen, recorre la lista doblemente
 * ligada hacia atras con getAnterior().
 */
public class PlanificadorViaje {

    private PlanificadorViaje() {
    }

    public static ResultadoViaje planear(RecorridoCamion rec, String origen, String destino) {

        Parada o = rec.buscarParada(origen);
        Parada d = rec.buscarParada(destino);

        if (o == null) {
            throw new IllegalArgumentException("La parada de origen no existe en este recorrido.");
        }

        if (d == null) {
            throw new IllegalArgumentException("La parada de destino no existe en este recorrido.");
        }

        if (o == d) {
            throw new IllegalArgumentException("El origen y el destino son la misma parada.");
        }

        // Busca el destino hacia adelante para saber el sentido del viaje.
        boolean adelante = false;

        for (Parada p = o; p != null; p = p.getSiguiente()) {
            if (p == d) {
                adelante = true;
                break;
            }
        }

        List<Parada> visitadas = new ArrayList<>();
        List<Double> acumulados = new ArrayList<>();
        double distancia = 0.0;
        double tiempo = 0.0;

        visitadas.add(o);
        acumulados.add(0.0);

        Parada actual = o;

        while (actual != d) {
            Parada vecino;
            Parada duenoTramo; // el tramo siempre pertenece a la parada que va antes en la ida

            if (adelante) {
                vecino = actual.getSiguiente();
                duenoTramo = actual;
            } else {
                vecino = actual.getAnterior();
                duenoTramo = vecino;
            }

            distancia += duenoTramo.getDistanciaSiguienteKm();
            tiempo += duenoTramo.getTiempoSiguienteMinutos();

            visitadas.add(vecino);
            acumulados.add(tiempo);
            actual = vecino;
        }

        return new ResultadoViaje(adelante ? "IDA" : "REGRESO",
                visitadas, acumulados, distancia, tiempo);
    }
}
