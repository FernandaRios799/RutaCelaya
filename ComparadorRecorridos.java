
public class ComparadorRecorridos {

    private ComparadorRecorridos() {
    }

    public static String comparar(RutaDestino ruta) {

        Camion corta = ruta.obtenerCamionPorPreferencia("CORTA");
        Camion larga = ruta.obtenerCamionPorPreferencia("LARGA");

        if (corta == null || larga == null) {
            return "Esta ruta necesita un camion CORTA y uno LARGA para compararlos.";
        }

        RecorridoCamion rc = corta.getRecorrido();
        RecorridoCamion rl = larga.getRecorrido();

        double kmC = rc.calcularDistanciaTotalKm();
        double kmL = rl.calcularDistanciaTotalKm();
        double minC = rc.calcularTiempoTotalMinutos();
        double minL = rl.calcularTiempoTotalMinutos();

        StringBuilder sb = new StringBuilder();

        sb.append("Ruta: ").append(ruta.getNombreRuta()).append("\n\n");
        sb.append(String.format("%-14s %-12s %-12s%n", "", "CORTA", "LARGA"));
        sb.append(String.format("%-14s %-12s %-12s%n", "Camion",
                "#" + corta.getNumeroCamion(), "#" + larga.getNumeroCamion()));
        sb.append(String.format("%-14s %-12d %-12d%n", "Paradas",
                rc.getCantidadLugares(), rl.getCantidadLugares()));
        sb.append(String.format("%-14s %-12.2f %-12.2f%n", "Distancia km", kmC, kmL));
        sb.append(String.format("%-14s %-12.1f %-12.1f%n", "Tiempo min", minC, minL));

        sb.append("\n");

        if (minC < minL) {
            sb.append(String.format("Mas rapida: CORTA (ahorra %.1f min y %.2f km, con %d paradas menos).%n",
                    minL - minC, kmL - kmC, rl.getCantidadLugares() - rc.getCantidadLugares()));
        } else if (minL < minC) {
            sb.append(String.format("Mas rapida: LARGA (ahorra %.1f min).%n", minC - minL));
        } else {
            sb.append("Ambas tardan lo mismo.\n");
        }

        sb.append("\nRecorrido CORTA: ").append(rc.obtenerLugaresTexto()).append("\n");
        sb.append("Recorrido LARGA: ").append(rl.obtenerLugaresTexto()).append("\n");

        return sb.toString();
    }
}
