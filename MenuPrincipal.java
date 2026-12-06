import java.io.IOException;
import java.util.List;
import java.util.Scanner;

/**
 * Menu de consola del sistema de rutas.
 *
 * Estructuras de datos que se usan en el proyecto:
 *  - Lista doblemente ligada ......... RecorridoCamion / Parada
 *  - Lista (ArrayList) ............... SistemaRutas, RutaDestino
 *  - Pila (propia) ................... Deshacer (AccionEdicion) y reconstruccion del camino en el grafo
 *  - Cola (propia) .................. Historial de consultas y BFS de transbordos
 *  - Grafo (HashMap + BFS) .......... GrafoRutas
 *  - TreeMap / HashSet ............... paradas ordenadas y busqueda rapida
 *  - Ordenamientos manuales .......... Ordenador (burbuja, seleccion, insercion)
 *  - Archivos de texto ............... Persistencia
 */
public class MenuPrincipal {

    private static final String ARCHIVO = "rutas.txt";
    private static final int MAX_HISTORIAL = 10;

    // Ruta y camion elegidos por el usuario.
    private static class Seleccion {
        private final RutaDestino ruta;
        private final Camion camion;

        private Seleccion(RutaDestino ruta, Camion camion) {
            this.ruta = ruta;
            this.camion = camion;
        }
    }

    private SistemaRutas sistema = new SistemaRutas();
    private Consola in;
    private final Pila<AccionEdicion> deshacer = new Pila<>();
    private final Cola<String> historial = new Cola<>();
    private boolean cambiosSinGuardar = false;

    // ====================== Ciclo principal ======================

    public void iniciar() {

        try (Scanner scanner = new Scanner(System.in)) {
            in = new Consola(scanner);

            cargarInicial();

            boolean salir = false;

            while (!salir) {
                mostrarMenu();
                int opcion = in.leerEnteroEnRango("Elige una opcion: ", 0, 10);

                try {
                    switch (opcion) {
                        case 1: consultarRuta(); break;
                        case 2: planificarViaje(); break;
                        case 3: mostrarHorario(); break;
                        case 4: compararRecorridos(); break;
                        case 5: buscarConTransbordos(); break;
                        case 6: administrarParadas(); break;
                        case 7: ordenarRutas(); break;
                        case 8: animarRecorrido(); break;
                        case 9: verHistorial(); break;
                        case 10: menuArchivo(); break;
                        default: salir = confirmarSalida(); break;
                    }
                } catch (IllegalArgumentException e) {
                    System.out.println("\nError: " + e.getMessage());
                }

                if (!salir) {
                    in.pausa();
                }
            }

        } catch (IllegalStateException e) {
            System.out.println("\n" + e.getMessage());
        }
    }

    private void cargarInicial() {

        if (Persistencia.existe(ARCHIVO)) {
            try {
                sistema = Persistencia.cargar(ARCHIVO);
                System.out.println("Datos cargados desde " + ARCHIVO);
                return;
            } catch (IOException | IllegalArgumentException e) {
                System.out.println("No se pudo leer " + ARCHIVO + " (" + e.getMessage()
                        + "). Se usan los datos de ejemplo.");
            }
        }

        sistema = new SistemaRutas();
        DatosIniciales.cargar(sistema);
    }

    private void mostrarMenu() {
        System.out.println("\n==========================================");
        System.out.println("      SISTEMA DE RUTAS DE CAMIONES");
        System.out.println("==========================================");
        System.out.println(" Rutas: " + sistema.getCantidadRutas()
                + "  |  Acciones por deshacer: " + deshacer.tamanio()
                + (cambiosSinGuardar ? "  |  (cambios sin guardar)" : ""));
        System.out.println("------------------------------------------");
        System.out.println("  1) Consultar una ruta (ida y regreso)");
        System.out.println("  2) Planificador de viaje entre dos paradas");
        System.out.println("  3) Horario de llegada a cada parada");
        System.out.println("  4) Comparar recorrido CORTA vs LARGA");
        System.out.println("  5) Buscar viaje con transbordos");
        System.out.println("  6) Administrar paradas (insertar, eliminar, buscar, deshacer)");
        System.out.println("  7) Ordenar rutas (burbuja, seleccion, insercion)");
        System.out.println("  8) Animacion del recorrido");
        System.out.println("  9) Historial de consultas");
        System.out.println(" 10) Guardar / cargar datos");
        System.out.println("  0) Salir");
        System.out.println("------------------------------------------");
    }

    private boolean confirmarSalida() {

        if (cambiosSinGuardar && in.confirmar("Hay cambios sin guardar. Guardar antes de salir?")) {
            guardarDatos();
        }

        System.out.println("\nHasta luego.");
        return true;
    }

    // ====================== Utilidades ======================

    private Seleccion elegir() {

        if (sistema.estaVacio()) {
            System.out.println("No hay rutas registradas.");
            return null;
        }

        sistema.mostrarRutasDisponibles();
        RutaDestino ruta = null;

        while (ruta == null) {
            int id = in.leerEntero("\nNumero de ruta (0 para cancelar): ");

            if (id == 0) {
                return null;
            }

            ruta = sistema.buscarRutaPorId(id);

            if (ruta == null) {
                System.out.println("Esa ruta no existe.");
            }
        }

        int tipo = in.leerEnteroEnRango("Tipo de recorrido (1 = CORTA, 2 = LARGA): ", 1, 2);
        String preferencia = tipo == 1 ? "CORTA" : "LARGA";
        Camion camion = ruta.obtenerCamionPorPreferencia(preferencia);

        if (camion == null) {
            System.out.println("Esta ruta no tiene camion " + preferencia + ".");
            return null;
        }

        return new Seleccion(ruta, camion);
    }

    private void registrar(String texto) {
        historial.encolar(texto);

        if (historial.tamanio() > MAX_HISTORIAL) {
            historial.desencolar(); // sale la consulta mas antigua
        }
    }

    private void mostrarParadas(RecorridoCamion rec) {
        System.out.println("\nParadas del recorrido:");

        for (int i = 0; i < rec.getCantidadLugares(); i++) {
            System.out.printf("  %2d. %s%n", i + 1, rec.obtenerParada(i).getNombre());
        }
    }

    // El usuario puede escribir el nombre de la parada o su numero de posicion.
    private Parada pedirParada(RecorridoCamion rec, String mensaje) {

        String texto = in.leerTexto(mensaje);
        Parada p;

        if (texto.matches("\\d{1,6}")) {
            p = rec.obtenerParada(Integer.parseInt(texto) - 1);
        } else {
            p = rec.buscarParada(texto);
        }

        if (p == null) {
            System.out.println("No se encontro esa parada.");
        }

        return p;
    }

    // Devuelve minutos desde medianoche, o -1 si se omite (solo cuando no es obligatoria).
    private int pedirHora(boolean obligatoria) {

        while (true) {
            String texto = in.leerTexto(obligatoria
                    ? "Hora de salida (HH:mm, ej. 07:30): "
                    : "Hora de salida (HH:mm, Enter para omitir): ");

            if (texto.isEmpty() && !obligatoria) {
                return -1;
            }

            int minutos = Horario.parsear(texto);

            if (minutos >= 0) {
                return minutos;
            }

            System.out.println("Hora no valida. Usa el formato HH:mm (00:00 a 23:59).");
        }
    }

    // ====================== 1) Consultar ruta ======================

    private void consultarRuta() {

        Seleccion s = elegir();

        if (s == null) {
            return;
        }

        RecorridoCamion rec = s.camion.getRecorrido();

        System.out.println("\n=== " + s.ruta.getNombreRuta() + " ===");
        System.out.println(s.camion);
        System.out.println("Ida:     " + rec.obtenerLugaresTexto());
        System.out.println("Regreso: " + rec.obtenerLugaresTextoInverso());
        System.out.printf("Distancia total: %.2f km%n", rec.calcularDistanciaTotalKm());
        System.out.printf("Tiempo estimado: %.1f minutos%n", rec.calcularTiempoTotalMinutos());

        registrar("Consulta de ruta: " + s.ruta.getNombreRuta() + " (" + s.camion.getTipoTrayecto() + ")");
    }

    // ====================== 2) Planificador de viaje ======================

    private void planificarViaje() {

        Seleccion s = elegir();

        if (s == null) {
            return;
        }

        RecorridoCamion rec = s.camion.getRecorrido();
        mostrarParadas(rec);

        Parada origen = pedirParada(rec, "\nParada donde subes (nombre o numero): ");

        if (origen == null) {
            return;
        }

        Parada destino = pedirParada(rec, "Parada donde bajas (nombre o numero): ");

        if (destino == null) {
            return;
        }

        int salida = pedirHora(false);

        long inicio = System.nanoTime();
        ResultadoViaje viaje = PlanificadorViaje.planear(rec, origen.getNombre(), destino.getNombre());
        double ms = (System.nanoTime() - inicio) / 1_000_000.0;

        System.out.println("\n=== VIAJE: " + viaje.getOrigen() + " -> " + viaje.getDestino() + " ===");
        System.out.print(viaje.aTexto(salida));
        System.out.printf("%nTiempo de calculo: %.3f ms%n", ms);

        registrar("Viaje " + viaje.getOrigen() + " -> " + viaje.getDestino()
                + " en " + s.ruta.getNombreRuta() + " (" + viaje.getSentido() + ")");
    }

    // ====================== 3) Horario ======================

    private void mostrarHorario() {

        Seleccion s = elegir();

        if (s == null) {
            return;
        }

        RecorridoCamion rec = s.camion.getRecorrido();
        int n = rec.getCantidadLugares();

        if (n < 2) {
            System.out.println("El recorrido necesita al menos 2 paradas.");
            return;
        }

        int sentido = in.leerEnteroEnRango("Sentido (1 = IDA, 2 = REGRESO): ", 1, 2);
        int salida = pedirHora(true);

        Parada origen = sentido == 1 ? rec.obtenerParada(0) : rec.obtenerParada(n - 1);
        Parada destino = sentido == 1 ? rec.obtenerParada(n - 1) : rec.obtenerParada(0);

        ResultadoViaje viaje = PlanificadorViaje.planear(rec, origen.getNombre(), destino.getNombre());

        System.out.println("\n=== HORARIO: " + s.ruta.getNombreRuta()
                + " (" + s.camion.getTipoTrayecto() + ") ===");
        System.out.print(viaje.aTexto(salida));

        registrar("Horario de " + s.ruta.getNombreRuta() + " saliendo a las " + Horario.formatear(salida));
    }

    // ====================== 4) Comparar ======================

    private void compararRecorridos() {

        if (sistema.estaVacio()) {
            System.out.println("No hay rutas registradas.");
            return;
        }

        sistema.mostrarRutasDisponibles();
        int id = in.leerEntero("\nNumero de ruta (0 para cancelar): ");

        if (id == 0) {
            return;
        }

        RutaDestino ruta = sistema.buscarRutaPorId(id);

        if (ruta == null) {
            System.out.println("Esa ruta no existe.");
            return;
        }

        System.out.println();
        System.out.print(ComparadorRecorridos.comparar(ruta));

        registrar("Comparacion CORTA vs LARGA de " + ruta.getNombreRuta());
    }

    // ====================== 5) Transbordos ======================

    private void buscarConTransbordos() {

        GrafoRutas grafo = new GrafoRutas(sistema);
        List<String> paradas = grafo.getParadasDisponibles();

        if (paradas.isEmpty()) {
            System.out.println("No hay paradas registradas.");
            return;
        }

        System.out.println("\nParadas disponibles:");

        for (int i = 0; i < paradas.size(); i++) {
            System.out.printf("%-22s", paradas.get(i));

            if ((i + 1) % 4 == 0) {
                System.out.println();
            }
        }

        System.out.println();

        String origen = in.leerTexto("\nParada de origen: ");
        String destino = in.leerTexto("Parada de destino: ");

        long inicio = System.nanoTime();
        GrafoRutas.PlanTransbordo plan = grafo.buscar(origen, destino);
        double ms = (System.nanoTime() - inicio) / 1_000_000.0;

        if (plan == null) {
            System.out.println("\nNo hay forma de llegar de " + origen + " a " + destino
                    + " con las rutas actuales.");
            return;
        }

        System.out.println("\n=== MEJOR VIAJE (menos transbordos) ===");
        System.out.println("Transbordos: " + plan.getTransbordos());

        List<GrafoRutas.Tramo> tramos = plan.getTramos();

        for (int i = 0; i < tramos.size(); i++) {
            GrafoRutas.Tramo t = tramos.get(i);

            System.out.printf("%nTramo %d: Ruta %d - %s%n", i + 1,
                    t.getRuta().getIdRuta(), t.getRuta().getNombreRuta());
            System.out.println("  Sube en: " + t.getDesde());
            System.out.println("  Baja en: " + t.getHasta());
            System.out.printf("  %d paradas, %.2f km, %.1f min%n",
                    t.getViaje().getCantidadParadas(),
                    t.getViaje().getDistanciaKm(),
                    t.getViaje().getTiempoMin());

            if (i < tramos.size() - 1) {
                System.out.printf("  >> Transbordo en %s (espera estimada: %.0f min)%n",
                        t.getHasta(), GrafoRutas.ESPERA_TRANSBORDO_MIN);
            }
        }

        System.out.printf("%nDistancia total: %.2f km%n", plan.getDistanciaKm());
        System.out.printf("Tiempo total (con esperas): %.1f minutos%n", plan.getTiempoMin());
        System.out.println("(Los transbordos se calculan con el recorrido LARGA de cada ruta.)");
        System.out.printf("Tiempo de busqueda: %.3f ms%n", ms);

        registrar("Transbordos " + origen + " -> " + destino
                + " (" + plan.getTransbordos() + " transbordos)");
    }

    // ====================== 6) Administrar paradas ======================

    private void administrarParadas() {

        Seleccion s = elegir();

        if (s == null) {
            return;
        }

        boolean volver = false;

        while (!volver) {
            RecorridoCamion rec = s.camion.getRecorrido();

            System.out.println("\n--- ADMINISTRAR: " + s.ruta.getNombreRuta()
                    + " (" + s.camion.getTipoTrayecto() + ") ---");
            System.out.println(" 1) Ver recorrido (ida y regreso)");
            System.out.println(" 2) Buscar parada por nombre");
            System.out.println(" 3) Buscar parada por ID");
            System.out.println(" 4) Consultar parada por posicion");
            System.out.println(" 5) Insertar parada");
            System.out.println(" 6) Eliminar parada");
            System.out.println(" 7) Deshacer ultima accion");
            System.out.println(" 8) Ver acciones que se pueden deshacer");
            System.out.println(" 9) Cambiar de ruta / camion");
            System.out.println(" 0) Volver");

            int op = in.leerEnteroEnRango("Opcion: ", 0, 9);

            try {
                switch (op) {
                    case 1:
                        System.out.println("Ida:     " + rec.obtenerLugaresTexto());
                        System.out.println("Regreso: " + rec.obtenerLugaresTextoInverso());
                        System.out.printf("Paradas: %d | %.2f km | %.1f min%n",
                                rec.getCantidadLugares(),
                                rec.calcularDistanciaTotalKm(),
                                rec.calcularTiempoTotalMinutos());
                        break;
                    case 2:
                        mostrarDetalleParada(rec.buscarParada(in.leerTexto("Nombre de la parada: ")));
                        break;
                    case 3:
                        mostrarDetalleParada(rec.buscarParadaPorId(in.leerEntero("ID de la parada: ")));
                        break;
                    case 4:
                        int pos = in.leerEnteroEnRango("Posicion (1 a " + rec.getCantidadLugares() + "): ",
                                1, Math.max(1, rec.getCantidadLugares()));
                        mostrarDetalleParada(rec.obtenerParada(pos - 1));
                        break;
                    case 5:
                        insertarParada(s);
                        break;
                    case 6:
                        eliminarParada(s);
                        break;
                    case 7:
                        deshacerUltima();
                        break;
                    case 8:
                        verPilaDeshacer();
                        break;
                    case 9:
                        Seleccion otra = elegir();

                        if (otra != null) {
                            s = otra;
                        }
                        break;
                    default:
                        volver = true;
                        break;
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void mostrarDetalleParada(Parada p) {

        if (p == null) {
            System.out.println("No se encontro esa parada.");
            return;
        }

        System.out.println("\n" + p);
        System.out.println("  Anterior:  " + (p.getAnterior() == null
                ? "(ninguna, es la primera)" : p.getAnterior().getNombre()));
        System.out.println("  Siguiente: " + (p.getSiguiente() == null
                ? "(ninguna, es la ultima)" : p.getSiguiente().getNombre()));

        if (p.getSiguiente() != null) {
            System.out.printf("  Tramo al siguiente: %.2f km a %.0f km/h (%.1f min)%n",
                    p.getDistanciaSiguienteKm(), p.getVelocidadPromedioKmh(),
                    p.getTiempoSiguienteMinutos());
        }
    }

    private void insertarParada(Seleccion s) {

        RecorridoCamion rec = s.camion.getRecorrido();
        mostrarParadas(rec);

        Parada ref = pedirParada(rec, "\nInsertar DESPUES de (nombre o numero): ");

        if (ref == null) {
            return;
        }

        String nombre = in.leerTexto("Nombre de la nueva parada: ");

        if (nombre.isEmpty() || nombre.contains("|")) {
            System.out.println("Nombre invalido (no puede estar vacio ni contener |).");
            return;
        }

        if (rec.buscarParada(nombre) != null) {
            System.out.println("Ya existe una parada con ese nombre.");
            return;
        }

        double d1 = in.leerDecimal("Distancia de " + ref.getNombre() + " a " + nombre + " (km): ");
        double v1 = in.leerDecimal("Velocidad promedio de ese tramo (km/h): ");
        double d2 = 0.0;
        double v2 = 0.0;

        if (ref.getSiguiente() != null) {
            d2 = in.leerDecimal("Distancia de " + nombre + " a " + ref.getSiguiente().getNombre() + " (km): ");
            v2 = in.leerDecimal("Velocidad promedio de ese tramo (km/h): ");
        }

        if ((d1 > 0 && v1 == 0) || (d2 > 0 && v2 == 0)) {
            System.out.println("La velocidad debe ser mayor que cero cuando hay distancia.");
            return;
        }

        // Se guarda el estado original ANTES de insertar para poder deshacer.
        String nombreRef = ref.getNombre();
        double distOriginal = ref.getDistanciaSiguienteKm();
        double velOriginal = ref.getVelocidadPromedioKmh();

        if (rec.insertarParada(nombreRef, nombre, d1, v1, d2, v2)) {
            deshacer.push(new AccionEdicion(AccionEdicion.Tipo.INSERCION, rec,
                    "Insertar \"" + nombre + "\" en " + s.ruta.getNombreRuta()
                    + " (" + s.camion.getTipoTrayecto() + ")",
                    nombre, nombreRef, distOriginal, velOriginal, d2, v2));
            cambiosSinGuardar = true;
            System.out.println("Parada \"" + nombre + "\" insertada.");
        } else {
            System.out.println("No se pudo insertar la parada.");
        }
    }

    private void eliminarParada(Seleccion s) {

        RecorridoCamion rec = s.camion.getRecorrido();

        if (rec.getCantidadLugares() <= 2) {
            System.out.println("Un recorrido necesita al menos 2 paradas.");
            return;
        }

        mostrarParadas(rec);
        Parada p = pedirParada(rec, "\nParada a eliminar (nombre o numero): ");

        if (p == null || !in.confirmar("Eliminar \"" + p.getNombre() + "\"?")) {
            return;
        }

        // Se guarda el estado original ANTES de eliminar para poder deshacer.
        Parada ant = p.getAnterior();
        String nombre = p.getNombre();
        String nombreAnt = ant == null ? null : ant.getNombre();
        double distAnt = ant == null ? 0.0 : ant.getDistanciaSiguienteKm();
        double velAnt = ant == null ? 0.0 : ant.getVelocidadPromedioKmh();
        double distP = p.getDistanciaSiguienteKm();
        double velP = p.getVelocidadPromedioKmh();

        if (rec.eliminarParada(nombre)) {
            deshacer.push(new AccionEdicion(AccionEdicion.Tipo.ELIMINACION, rec,
                    "Eliminar \"" + nombre + "\" de " + s.ruta.getNombreRuta()
                    + " (" + s.camion.getTipoTrayecto() + ")",
                    nombre, nombreAnt, distAnt, velAnt, distP, velP));
            cambiosSinGuardar = true;
            System.out.println("Parada \"" + nombre + "\" eliminada.");
        } else {
            System.out.println("No se pudo eliminar la parada.");
        }
    }

    private void deshacerUltima() {

        AccionEdicion accion = deshacer.pop();

        if (accion == null) {
            System.out.println("No hay acciones para deshacer.");
            return;
        }

        if (accion.revertir()) {
            cambiosSinGuardar = true;
            System.out.println("Deshecho: " + accion.getDescripcion());
        } else {
            System.out.println("No se pudo deshacer: " + accion.getDescripcion());
        }
    }

    private void verPilaDeshacer() {

        if (deshacer.estaVacia()) {
            System.out.println("No hay acciones registradas.");
            return;
        }

        System.out.println("Acciones (la primera es la que se deshace primero):");
        int i = 1;

        for (AccionEdicion a : deshacer.aLista()) {
            System.out.println("  " + i++ + ". " + a.getDescripcion());
        }
    }

    // ====================== 7) Ordenar rutas ======================

    private void ordenarRutas() {

        if (sistema.getCantidadRutas() < 2) {
            System.out.println("Se necesitan al menos 2 rutas para ordenar.");
            return;
        }

        System.out.println("\nOrdenar por:");
        System.out.println("  1) Distancia total");
        System.out.println("  2) Tiempo estimado");
        System.out.println("  3) Numero de paradas");
        int c = in.leerEnteroEnRango("Opcion: ", 1, 3);

        Ordenador.Criterio criterio = c == 1 ? Ordenador.Criterio.DISTANCIA
                : c == 2 ? Ordenador.Criterio.TIEMPO : Ordenador.Criterio.PARADAS;

        int t = in.leerEnteroEnRango("Tipo de recorrido (1 = CORTA, 2 = LARGA): ", 1, 2);
        String tipo = t == 1 ? "CORTA" : "LARGA";

        System.out.println("\nAlgoritmo:");
        System.out.println("  1) Burbuja");
        System.out.println("  2) Seleccion");
        System.out.println("  3) Insercion");
        System.out.println("  4) Comparar los tres");
        int a = in.leerEnteroEnRango("Opcion: ", 1, 4);

        Ordenador ordenador = new Ordenador();
        List<RutaDestino> base = sistema.getRutas();
        List<RutaDestino> resultado;

        if (a == 4) {
            System.out.println();
            System.out.printf("%-12s %-14s %-14s %-10s%n", "Algoritmo", "Comparaciones", "Intercambios", "Tiempo");

            resultado = null;
            String[] nombres = { "Burbuja", "Seleccion", "Insercion" };

            for (int k = 0; k < 3; k++) {
                long inicio = System.nanoTime();

                if (k == 0) {
                    resultado = ordenador.burbuja(base, criterio, tipo);
                } else if (k == 1) {
                    resultado = ordenador.seleccion(base, criterio, tipo);
                } else {
                    resultado = ordenador.insercion(base, criterio, tipo);
                }

                double ms = (System.nanoTime() - inicio) / 1_000_000.0;

                System.out.printf("%-12s %-14d %-14d %.3f ms%n", nombres[k],
                        ordenador.getComparaciones(), ordenador.getIntercambios(), ms);
            }
        } else {
            long inicio = System.nanoTime();

            if (a == 1) {
                resultado = ordenador.burbuja(base, criterio, tipo);
            } else if (a == 2) {
                resultado = ordenador.seleccion(base, criterio, tipo);
            } else {
                resultado = ordenador.insercion(base, criterio, tipo);
            }

            double ms = (System.nanoTime() - inicio) / 1_000_000.0;

            System.out.printf("%nComparaciones: %d | Intercambios: %d | Tiempo: %.3f ms%n",
                    ordenador.getComparaciones(), ordenador.getIntercambios(), ms);
        }

        System.out.println("\n=== RUTAS ORDENADAS (menor a mayor, recorrido " + tipo + ") ===");

        int puesto = 1;

        for (RutaDestino r : resultado) {
            double valor = Ordenador.valor(r, criterio, tipo);
            String texto;

            if (valor == Double.MAX_VALUE) {
                texto = "sin camion " + tipo;
            } else if (criterio == Ordenador.Criterio.DISTANCIA) {
                texto = String.format("%.2f km", valor);
            } else if (criterio == Ordenador.Criterio.TIEMPO) {
                texto = String.format("%.1f min", valor);
            } else {
                texto = String.format("%.0f paradas", valor);
            }

            System.out.printf("%2d. Ruta %-3d %-24s %s%n", puesto++, r.getIdRuta(), r.getNombreRuta(), texto);
        }

        registrar("Ordenamiento por " + criterio + " (" + tipo + ")");
    }

    // ====================== 8) Animacion ======================

    private void animarRecorrido() {

        Seleccion s = elegir();

        if (s == null) {
            return;
        }

        int sentido = in.leerEnteroEnRango("Sentido (1 = IDA, 2 = REGRESO): ", 1, 2);

        System.out.println("\n" + s.ruta.getNombreRuta() + " (" + s.camion.getTipoTrayecto() + ")\n");
        AnimacionConsola.animar(s.camion.getRecorrido(), sentido == 2);

        registrar("Animacion de " + s.ruta.getNombreRuta() + (sentido == 2 ? " (regreso)" : " (ida)"));
    }

    // ====================== 9) Historial ======================

    private void verHistorial() {

        if (historial.estaVacia()) {
            System.out.println("Todavia no hay consultas en el historial.");
            return;
        }

        System.out.println("\n=== ULTIMAS CONSULTAS (de la mas antigua a la mas reciente) ===");
        int i = 1;

        for (String consulta : historial.aLista()) {
            System.out.println(" " + i++ + ". " + consulta);
        }
    }

    // ====================== 10) Archivo ======================

    private void menuArchivo() {

        System.out.println("\n  1) Guardar datos en " + ARCHIVO);
        System.out.println("  2) Cargar datos desde " + ARCHIVO);
        System.out.println("  3) Restaurar datos de ejemplo");
        System.out.println("  0) Volver");

        int op = in.leerEnteroEnRango("Opcion: ", 0, 3);

        if (op == 1) {
            guardarDatos();
        } else if (op == 2) {
            if (!Persistencia.existe(ARCHIVO)) {
                System.out.println("Todavia no existe " + ARCHIVO + ". Primero guarda los datos.");
            } else if (in.confirmar("Se reemplazaran los datos actuales. Continuar?")) {
                try {
                    sistema = Persistencia.cargar(ARCHIVO);
                    deshacer.vaciar();
                    cambiosSinGuardar = false;
                    System.out.println("Datos cargados.");
                } catch (IOException | IllegalArgumentException e) {
                    System.out.println("No se pudo cargar: " + e.getMessage());
                }
            }
        } else if (op == 3) {
            if (in.confirmar("Se reemplazaran los datos actuales por los de ejemplo. Continuar?")) {
                sistema = new SistemaRutas();
                DatosIniciales.cargar(sistema);
                deshacer.vaciar();
                cambiosSinGuardar = true;
                System.out.println("Datos de ejemplo restaurados.");
            }
        }
    }

    private void guardarDatos() {
        try {
            Persistencia.guardar(sistema, ARCHIVO);
            cambiosSinGuardar = false;
            System.out.println("Datos guardados en " + ARCHIVO);
        } catch (IOException e) {
            System.out.println("No se pudo guardar: " + e.getMessage());
        }
    }
}
