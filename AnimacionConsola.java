import java.util.ArrayList;
import java.util.List;

/**
 * Animacion en consola: un camion (@) avanza por las paradas (o).
 * Recorre la lista doblemente ligada hacia adelante (IDA) o hacia atras (REGRESO).
 */
public class AnimacionConsola {

    private static final int SEPARACION = 6;       // caracteres entre paradas
    private static final int PAUSA_MOVIMIENTO = 90; // ms entre cuadros
    private static final int PAUSA_PARADA = 700;    // ms al llegar a una parada

    private AnimacionConsola() {
    }

    public static void animar(RecorridoCamion rec, boolean regreso) {

        int n = rec.getCantidadLugares();

        if (n < 2) {
            System.out.println("El recorrido necesita al menos 2 paradas.");
            return;
        }

        // Nombres en el orden en que se recorren (usa getSiguiente o getAnterior).
        List<String> nombres = new ArrayList<>();
        Parada p = regreso ? rec.obtenerParada(n - 1) : rec.obtenerParada(0);

        while (p != null) {
            nombres.add(p.getNombre());
            p = regreso ? p.getAnterior() : p.getSiguiente();
        }

        int largo = (n - 1) * SEPARACION + 1;

        try {
            for (int pos = 0; pos < largo; pos++) {

                char[] via = new char[largo];

                for (int i = 0; i < largo; i++) {
                    via[i] = (i % SEPARACION == 0) ? 'o' : '-';
                }

                via[pos] = '@';

                int indice = pos / SEPARACION;
                boolean enParada = pos % SEPARACION == 0;

                String estado = enParada
                        ? "En parada " + (indice + 1) + "/" + n + ": " + nombres.get(indice)
                        : "Rumbo a: " + nombres.get(indice + 1);

                System.out.print("\r" + new String(via) + "  " + estado + "                    ");
                System.out.flush();

                Thread.sleep(enParada ? PAUSA_PARADA : PAUSA_MOVIMIENTO);
            }

            System.out.println("\nLlegaste a: " + nombres.get(n - 1));

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("\nAnimacion interrumpida.");
        }
    }
}
