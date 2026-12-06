import java.util.ArrayList;
import java.util.List;

/**
 * Algoritmos de ordenamiento implementados a mano (sin Collections.sort).
 * Cuenta comparaciones e intercambios para poder compararlos.
 */
public class Ordenador {

    public enum Criterio { DISTANCIA, TIEMPO, PARADAS }

    private long comparaciones;
    private long intercambios;

    public long getComparaciones() { return comparaciones; }
    public long getIntercambios() { return intercambios; }

    // Valor de una ruta segun el criterio. Si no tiene ese camion, queda al final.
    public static double valor(RutaDestino ruta, Criterio criterio, String tipo) {

        Camion camion = ruta.obtenerCamionPorPreferencia(tipo);

        if (camion == null) {
            return Double.MAX_VALUE;
        }

        RecorridoCamion rec = camion.getRecorrido();

        switch (criterio) {
            case DISTANCIA:
                return rec.calcularDistanciaTotalKm();
            case TIEMPO:
                return rec.calcularTiempoTotalMinutos();
            default:
                return rec.getCantidadLugares();
        }
    }

    private void reiniciar() {
        comparaciones = 0;
        intercambios = 0;
    }

    private void intercambiar(List<RutaDestino> lista, int i, int j) {
        RutaDestino temporal = lista.get(i);
        lista.set(i, lista.get(j));
        lista.set(j, temporal);
        intercambios++;
    }

    public List<RutaDestino> burbuja(List<RutaDestino> rutas, Criterio c, String tipo) {

        reiniciar();
        List<RutaDestino> lista = new ArrayList<>(rutas);
        int n = lista.size();

        for (int i = 0; i < n - 1; i++) {
            boolean huboCambio = false;

            for (int j = 0; j < n - i - 1; j++) {
                comparaciones++;

                if (valor(lista.get(j), c, tipo) > valor(lista.get(j + 1), c, tipo)) {
                    intercambiar(lista, j, j + 1);
                    huboCambio = true;
                }
            }

            if (!huboCambio) {
                break;
            }
        }

        return lista;
    }

    public List<RutaDestino> seleccion(List<RutaDestino> rutas, Criterio c, String tipo) {

        reiniciar();
        List<RutaDestino> lista = new ArrayList<>(rutas);
        int n = lista.size();

        for (int i = 0; i < n - 1; i++) {
            int minimo = i;

            for (int j = i + 1; j < n; j++) {
                comparaciones++;

                if (valor(lista.get(j), c, tipo) < valor(lista.get(minimo), c, tipo)) {
                    minimo = j;
                }
            }

            if (minimo != i) {
                intercambiar(lista, i, minimo);
            }
        }

        return lista;
    }

    public List<RutaDestino> insercion(List<RutaDestino> rutas, Criterio c, String tipo) {

        reiniciar();
        List<RutaDestino> lista = new ArrayList<>(rutas);

        for (int i = 1; i < lista.size(); i++) {
            RutaDestino clave = lista.get(i);
            double valorClave = valor(clave, c, tipo);
            int j = i - 1;

            while (j >= 0) {
                comparaciones++;

                if (valor(lista.get(j), c, tipo) > valorClave) {
                    lista.set(j + 1, lista.get(j));
                    intercambios++;
                    j--;
                } else {
                    break;
                }
            }

            lista.set(j + 1, clave);
        }

        return lista;
    }
}
