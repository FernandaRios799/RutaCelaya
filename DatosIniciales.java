/**
 * Datos de ejemplo: 9 rutas con 2 camiones cada una (LARGA y CORTA).
 * Las paradas intermedias, distancias y velocidades son de EJEMPLO:
 * cambialas por las reales.
 */
public class DatosIniciales {

    private DatosIniciales() {
    }

    public static void cargar(SistemaRutasTDA sistema) {

        //          id  nombre                  origen          destino       intermedias (3)
        crearRuta(sistema, 32, "Monte Blanco",         "Monte Blanco", "Centro",     "Villas del Sol", "Mercado", "Alameda");
        crearRuta(sistema, 43, "Romeral - Fovissste",  "Romeral",      "Fovissste",  "Eje Vial", "Plaza", "Hospital");
        crearRuta(sistema, 45, "Latino 2 - Olivos",    "Latino 2",     "Olivos",     "Parque", "Centro", "Clinica");
        crearRuta(sistema, 49, "Penal - Industrial",   "Penal",        "Industrial", "Terminal", "Mercado", "Eje Vial");
        crearRuta(sistema, 50, "Penal - Fovissste",    "Penal",        "Fovissste",  "Terminal", "Centro", "Plaza");
        crearRuta(sistema, 51, "Gobers - Irrigacion",  "Gobers",       "Irrigacion", "Estadio", "Alameda", "Mercado");
        crearRuta(sistema, 53, "Romeral - Industrial", "Romeral",      "Industrial", "Eje Vial", "Centro", "Terminal");
        crearRuta(sistema, 60, "Pinos",                "Pinos",        "Centro",     "Campus", "Parque", "Mercado");
        crearRuta(sistema, 61, "Ruta 61",              "Inicio R61",   "Fin R61",    "Parada A", "Parada B", "Parada C");
    }

    // LARGA (5 paradas) y CORTA (3 paradas). La ultima parada lleva 0 km y 0 km/h.
    private static void crearRuta(SistemaRutasTDA sistema, int id, String nombre,
            String origen, String destino, String a, String b, String c) {

        double f = 1.0 + (id % 5) * 0.1;   // pequena variacion por ruta

        RecorridoCamion larga = new RecorridoCamion();
        larga.agregarParada(origen, redondear(2.0 * f), 25.0);
        larga.agregarParada(a,      redondear(2.2 * f), 28.0);
        larga.agregarParada(b,      redondear(2.5 * f), 24.0);
        larga.agregarParada(c,      redondear(2.1 * f), 27.0);
        larga.agregarParada(destino, 0.0, 0.0);

        RecorridoCamion corta = new RecorridoCamion();
        corta.agregarParada(origen, redondear(4.0 * f), 32.0);
        corta.agregarParada(b,      redondear(3.5 * f), 35.0);
        corta.agregarParada(destino, 0.0, 0.0);

        // Numeros de camion unicos: 1 y 2 para la primera ruta, 3 y 4 para la segunda...
        int numLarga = sistema.getCantidadRutas() * 2 + 1;

        RutaDestino ruta = new RutaDestino(id, nombre);
        ruta.agregarCamion(new Camion(numLarga, "LARGA", larga));
        ruta.agregarCamion(new Camion(numLarga + 1, "CORTA", corta));

        sistema.registrarRuta(ruta);
    }

    private static double redondear(double valor) {
        return Math.round(valor * 10.0) / 10.0;
    }
}
