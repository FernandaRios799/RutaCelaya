import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * Guarda y carga el sistema en un archivo de texto.
 *
 * Formato:
 *   RUTA|id|nombre
 *   CAMION|numero|tipo
 *   PARADA|nombre|distanciaSiguienteKm|velocidadKmh
 */
public class Persistencia {

    private Persistencia() {
    }

    public static boolean existe(String archivo) {
        return Files.exists(Paths.get(archivo));
    }

    public static void guardar(SistemaRutas sistema, String archivo) throws IOException {

        try (BufferedWriter w = Files.newBufferedWriter(Paths.get(archivo), StandardCharsets.UTF_8)) {

            for (RutaDestino ruta : sistema.getRutas()) {
                w.write("RUTA|" + ruta.getIdRuta() + "|" + limpiar(ruta.getNombreRuta()));
                w.newLine();

                for (Camion camion : ruta.getCamionesAsignados()) {
                    w.write("CAMION|" + camion.getNumeroCamion() + "|" + camion.getTipoTrayecto());
                    w.newLine();

                    Parada p = camion.getRecorrido().obtenerParada(0);

                    while (p != null) {
                        w.write("PARADA|" + limpiar(p.getNombre()) + "|"
                                + p.getDistanciaSiguienteKm() + "|"
                                + p.getVelocidadPromedioKmh());
                        w.newLine();
                        p = p.getSiguiente();
                    }
                }
            }
        }
    }

    public static SistemaRutas cargar(String archivo) throws IOException {

        SistemaRutas sistema = new SistemaRutas();
        RutaDestino rutaActual = null;
        RecorridoCamion recorridoActual = null;
        int numeroLinea = 0;

        try (BufferedReader r = Files.newBufferedReader(Paths.get(archivo), StandardCharsets.UTF_8)) {
            String linea;

            while ((linea = r.readLine()) != null) {
                numeroLinea++;
                linea = linea.trim();

                if (linea.isEmpty()) {
                    continue;
                }

                String[] c = linea.split("\\|");

                try {
                    if (c[0].equals("RUTA") && c.length == 3) {
                        rutaActual = new RutaDestino(Integer.parseInt(c[1]), c[2]);
                        sistema.registrarRuta(rutaActual);
                        recorridoActual = null;

                    } else if (c[0].equals("CAMION") && c.length == 3 && rutaActual != null) {
                        recorridoActual = new RecorridoCamion();
                        rutaActual.agregarCamion(
                                new Camion(Integer.parseInt(c[1]), c[2], recorridoActual));

                    } else if (c[0].equals("PARADA") && c.length == 4 && recorridoActual != null) {
                        recorridoActual.agregarParada(c[1],
                                Double.parseDouble(c[2]), Double.parseDouble(c[3]));

                    } else {
                        throw new IllegalArgumentException("Formato no reconocido.");
                    }
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException(
                            "Linea " + numeroLinea + ": numero invalido.");
                } catch (IllegalArgumentException e) {
                    throw new IllegalArgumentException(
                            "Linea " + numeroLinea + ": " + e.getMessage());
                }
            }
        }

        if (sistema.estaVacio()) {
            throw new IllegalArgumentException("El archivo no contiene rutas.");
        }

        return sistema;
    }

    // El separador del formato es "|", asi que no puede aparecer dentro de un nombre.
    private static String limpiar(String texto) {
        return texto.replace('|', '/');
    }
}
