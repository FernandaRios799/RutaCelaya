import java.util.ArrayList;
import java.util.List;

/**
 * Resultado de planear un viaje entre dos paradas de un mismo recorrido.
 */
public class ResultadoViaje {

    private final String sentido;                 // "IDA" o "REGRESO"
    private final List<Parada> paradas;           // paradas visitadas (incluye origen y destino)
    private final List<Double> minutosAcumulados; // minutos desde la salida en cada parada
    private final double distanciaKm;
    private final double tiempoMin;

    public ResultadoViaje(String sentido, List<Parada> paradas,
            List<Double> minutosAcumulados, double distanciaKm, double tiempoMin) {
        this.sentido = sentido;
        this.paradas = new ArrayList<>(paradas);
        this.minutosAcumulados = new ArrayList<>(minutosAcumulados);
        this.distanciaKm = distanciaKm;
        this.tiempoMin = tiempoMin;
    }

    public String getSentido() { return sentido; }
    public double getDistanciaKm() { return distanciaKm; }
    public double getTiempoMin() { return tiempoMin; }
    public int getCantidadParadas() { return paradas.size(); }
    public List<Parada> getParadas() { return new ArrayList<>(paradas); }

    public String getOrigen() { return paradas.get(0).getNombre(); }
    public String getDestino() { return paradas.get(paradas.size() - 1).getNombre(); }

    // Texto con el detalle del viaje. Si horaSalidaMin < 0 no muestra horas.
    public String aTexto(int horaSalidaMin) {

        StringBuilder sb = new StringBuilder();

        sb.append("Sentido: ").append(sentido).append("\n");
        sb.append(String.format("Paradas recorridas: %d%n", paradas.size()));
        sb.append(String.format("Distancia: %.2f km%n", distanciaKm));
        sb.append(String.format("Tiempo estimado: %.1f minutos%n", tiempoMin));

        if (horaSalidaMin >= 0) {
            sb.append("Llegada estimada: ")
                    .append(Horario.formatear(horaSalidaMin + tiempoMin)).append("\n");
        }

        sb.append("\n");

        for (int i = 0; i < paradas.size(); i++) {
            sb.append(String.format("  %2d. %-22s", i + 1, paradas.get(i).getNombre()));

            if (horaSalidaMin >= 0) {
                sb.append(" ").append(Horario.formatear(horaSalidaMin + minutosAcumulados.get(i)));
            } else {
                sb.append(String.format(" +%.1f min", minutosAcumulados.get(i)));
            }

            sb.append("\n");
        }

        return sb.toString();
    }
}
