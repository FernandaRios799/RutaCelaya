import java.io.File;
import java.util.Optional;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;
import javafx.util.StringConverter;

public class MainFX extends Application {

    private final SistemaRutas sistema = new SistemaRutas();

    private ComboBox<RutaDestino> cmbRuta;
    private ToggleButton btnCorta;
    private ToggleButton btnLarga;

    private Label lblCamion;
    private Label valParadas;
    private Label valDistancia;
    private Label valTiempo;
    private Label lblTexto;
    private Label lblMensaje;
    private HBox lineaParadas;

    private Camion camionActual;
    private boolean modoInverso = false;

    @Override
    public void start(Stage stage) {

        try {
            Main.cargarRutas(sistema);
        } catch (IllegalArgumentException e) {
            new Alert(Alert.AlertType.ERROR,
                    "Error al cargar los datos: " + e.getMessage()).showAndWait();
            return;
        }

        // ---------- Titulo ----------
        Label titulo = new Label("Sistema de Rutas de Camiones");
        titulo.getStyleClass().add("titulo");
        Label subtitulo = new Label("Lista doblemente ligada de paradas");
        subtitulo.getStyleClass().add("etiqueta");
        VBox encabezado = new VBox(2, titulo, subtitulo);
        encabezado.setPadding(new Insets(0, 0, 16, 0));

        // ---------- Panel izquierdo (controles) ----------
        Label lblRuta = new Label("Destino");
        lblRuta.getStyleClass().add("etiqueta");

        cmbRuta = new ComboBox<>();
        cmbRuta.getItems().addAll(sistema.getRutas());
        cmbRuta.setConverter(new StringConverter<RutaDestino>() {
            @Override
            public String toString(RutaDestino r) {
                return r == null ? "" : r.getIdRuta() + " - " + r.getNombreRuta();
            }

            @Override
            public RutaDestino fromString(String s) {
                return null;
            }
        });
        cmbRuta.setMaxWidth(Double.MAX_VALUE);
        cmbRuta.getSelectionModel().selectFirst();

        Label lblTipo = new Label("Tipo de recorrido");
        lblTipo.getStyleClass().add("etiqueta");

        ToggleGroup grupo = new ToggleGroup();
        btnCorta = new ToggleButton("CORTA");
        btnLarga = new ToggleButton("LARGA");
        btnCorta.setToggleGroup(grupo);
        btnLarga.setToggleGroup(grupo);
        btnCorta.setSelected(true);
        btnCorta.setMaxWidth(Double.MAX_VALUE);
        btnLarga.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(btnCorta, Priority.ALWAYS);
        HBox.setHgrow(btnLarga, Priority.ALWAYS);
        HBox cajaTipo = new HBox(8, btnCorta, btnLarga);

        // Evita que no quede ninguno seleccionado
        grupo.selectedToggleProperty().addListener((obs, viejo, nuevo) -> {
            if (nuevo == null) {
                viejo.setSelected(true);
            }
        });

        Button btnInvertir = new Button("Invertir sentido");
        Button btnInsertar = new Button("Insertar parada");
        Button btnEliminar = new Button("Eliminar parada");
        for (Button b : new Button[] { btnInvertir, btnInsertar, btnEliminar }) {
            b.getStyleClass().add("boton");
            b.setMaxWidth(Double.MAX_VALUE);
        }
        btnEliminar.getStyleClass().add("boton-peligro");

        VBox panelControles = new VBox(10, lblRuta, cmbRuta, lblTipo, cajaTipo,
                new Region(), btnInvertir, btnInsertar, btnEliminar);
        panelControles.getStyleClass().add("panel");
        panelControles.setPrefWidth(250);

        // ---------- Panel central ----------
        lblCamion = new Label();
        lblCamion.getStyleClass().add("subtitulo-panel");

        valParadas = new Label();
        valDistancia = new Label();
        valTiempo = new Label();
        HBox tarjetas = new HBox(12,
                crearTarjeta(valParadas, "Paradas"),
                crearTarjeta(valDistancia, "Distancia total"),
                crearTarjeta(valTiempo, "Tiempo estimado"));

        lineaParadas = new HBox(0);
        lineaParadas.setAlignment(Pos.TOP_LEFT);
        lineaParadas.setPadding(new Insets(16, 8, 16, 8));

        ScrollPane scroll = new ScrollPane(lineaParadas);
        scroll.setFitToHeight(true);
        scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        lblTexto = new Label();
        lblTexto.getStyleClass().add("etiqueta");
        lblTexto.setWrapText(true);

        VBox panelCentral = new VBox(14, lblCamion, tarjetas, scroll, lblTexto);
        panelCentral.getStyleClass().add("panel");
        VBox.setVgrow(scroll, Priority.ALWAYS);

        HBox cuerpo = new HBox(16, panelControles, panelCentral);
        HBox.setHgrow(panelCentral, Priority.ALWAYS);

        // ---------- Mensajes ----------
        lblMensaje = new Label(" ");
        lblMensaje.getStyleClass().add("mensaje");
        lblMensaje.setPadding(new Insets(10, 0, 0, 0));

        BorderPane raiz = new BorderPane();
        raiz.setTop(encabezado);
        raiz.setCenter(cuerpo);
        raiz.setBottom(lblMensaje);
        raiz.setPadding(new Insets(24));

        // ---------- Eventos ----------
        cmbRuta.valueProperty().addListener((obs, a, b) -> actualizar());
        grupo.selectedToggleProperty().addListener((obs, a, b) -> actualizar());
        btnInvertir.setOnAction(e -> {
            modoInverso = !modoInverso;
            actualizar();
        });
        btnInsertar.setOnAction(e -> dialogoInsertar());
        btnEliminar.setOnAction(e -> dialogoEliminar());

        Scene escena = new Scene(raiz, 1050, 560);
        File css = new File("estilos.css");
        if (css.exists()) {
            escena.getStylesheets().add(css.toURI().toString());
        }

        stage.setTitle("Rutas de Camiones");
        stage.setScene(escena);
        stage.show();

        actualizar();
    }

    // ================== Vista ==================

    private void actualizar() {

        RutaDestino ruta = cmbRuta.getValue();

        if (ruta == null) {
            return;
        }

        String preferencia = btnCorta.isSelected() ? "CORTA" : "LARGA";
        camionActual = ruta.obtenerCamionPorPreferencia(preferencia);
        lineaParadas.getChildren().clear();

        if (camionActual == null) {
            lblCamion.setText("No hay camion " + preferencia + " en esta ruta.");
            valParadas.setText("-");
            valDistancia.setText("-");
            valTiempo.setText("-");
            lblTexto.setText("");
            return;
        }

        RecorridoCamion rec = camionActual.getRecorrido();

        lblCamion.setText("Camion #" + camionActual.getNumeroCamion()
                + "  |  " + camionActual.getTipoTrayecto()
                + "  |  " + (modoInverso ? "Sentido: REGRESO" : "Sentido: IDA"));

        valParadas.setText(String.valueOf(rec.getCantidadLugares()));
        valDistancia.setText(String.format("%.2f km", rec.calcularDistanciaTotalKm()));
        valTiempo.setText(String.format("%.1f min", rec.calcularTiempoTotalMinutos()));

        lblTexto.setText(modoInverso
                ? "Regreso: " + rec.obtenerLugaresTextoInverso()
                : "Ida: " + rec.obtenerLugaresTexto());

        // Recorre la lista doble hacia adelante o hacia atras
        Parada p = modoInverso
                ? rec.obtenerParada(rec.getCantidadLugares() - 1)
                : rec.obtenerParada(0);
        boolean esPrimera = true;

        while (p != null) {
            Parada vecino = modoInverso ? p.getAnterior() : p.getSiguiente();

            lineaParadas.getChildren().add(crearNodoParada(p, esPrimera, vecino == null));
            esPrimera = false;

            if (vecino != null) {
                // El tramo siempre pertenece a la parada que esta "antes" en la ida
                Parada duenoTramo = modoInverso ? vecino : p;
                lineaParadas.getChildren().add(crearTramo(duenoTramo));
            }

            p = vecino;
        }
    }

    private VBox crearTarjeta(Label valor, String texto) {
        valor.getStyleClass().add("tarjeta-valor");
        Label etiqueta = new Label(texto);
        etiqueta.getStyleClass().add("tarjeta-texto");
        VBox caja = new VBox(2, valor, etiqueta);
        caja.setAlignment(Pos.CENTER);
        caja.getStyleClass().add("tarjeta");
        HBox.setHgrow(caja, Priority.ALWAYS);
        caja.setMaxWidth(Double.MAX_VALUE);
        return caja;
    }

    private VBox crearNodoParada(Parada p, boolean esPrimera, boolean esUltima) {
        Circle punto = new Circle(11);
        punto.getStyleClass().add("punto");

        if (esPrimera) {
            punto.getStyleClass().add("punto-inicio");
        }
        if (esUltima) {
            punto.getStyleClass().add("punto-fin");
        }

        Label nombre = new Label(p.getNombre());
        nombre.getStyleClass().add("parada-nombre");
        nombre.setWrapText(true);
        nombre.setMaxWidth(90);
        nombre.setAlignment(Pos.CENTER);

        Label id = new Label("#" + p.getId());
        id.getStyleClass().add("tramo-dato");

        VBox nodo = new VBox(6, punto, nombre, id);
        nodo.setAlignment(Pos.TOP_CENTER);
        nodo.setMinWidth(90);
        return nodo;
    }

    private VBox crearTramo(Parada duenoTramo) {
        Region linea = new Region();
        linea.getStyleClass().add("conector");
        linea.setPrefSize(110, 4);
        linea.setMinHeight(4);
        linea.setMaxHeight(4);

        Label km = new Label(String.format("%.1f km", duenoTramo.getDistanciaSiguienteKm()));
        Label vel = new Label(String.format("%.0f km/h", duenoTramo.getVelocidadPromedioKmh()));
        Label min = new Label(String.format("%.1f min", duenoTramo.getTiempoSiguienteMinutos()));
        km.getStyleClass().add("tramo-dato");
        vel.getStyleClass().add("tramo-dato");
        min.getStyleClass().add("tramo-dato");

        VBox tramo = new VBox(4, linea, km, vel, min);
        tramo.setAlignment(Pos.TOP_CENTER);
        tramo.setPadding(new Insets(9, 0, 0, 0)); // alinea con el centro del circulo
        return tramo;
    }

    // ================== Dialogos ==================

    private void dialogoInsertar() {

        if (camionActual == null) {
            return;
        }

        RecorridoCamion rec = camionActual.getRecorrido();

        ComboBox<String> cmbRef = new ComboBox<>();
        for (int i = 0; i < rec.getCantidadLugares(); i++) {
            cmbRef.getItems().add(rec.obtenerParada(i).getNombre());
        }
        cmbRef.getSelectionModel().selectFirst();

        TextField txtNombre = new TextField();
        TextField txtD1 = new TextField();
        TextField txtV1 = new TextField();
        TextField txtD2 = new TextField();
        TextField txtV2 = new TextField();
        txtD2.setPromptText("0 si queda al final");
        txtV2.setPromptText("0 si queda al final");

        GridPane g = new GridPane();
        g.setHgap(10);
        g.setVgap(8);
        g.setPadding(new Insets(10));
        g.addRow(0, new Label("Insertar despues de:"), cmbRef);
        g.addRow(1, new Label("Nombre nueva parada:"), txtNombre);
        g.addRow(2, new Label("Distancia referencia -> nueva (km):"), txtD1);
        g.addRow(3, new Label("Velocidad referencia -> nueva (km/h):"), txtV1);
        g.addRow(4, new Label("Distancia nueva -> siguiente (km):"), txtD2);
        g.addRow(5, new Label("Velocidad nueva -> siguiente (km/h):"), txtV2);

        Dialog<ButtonType> dialogo = new Dialog<>();
        dialogo.setTitle("Insertar parada");
        dialogo.getDialogPane().setContent(g);
        dialogo.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        Optional<ButtonType> resp = dialogo.showAndWait();

        if (!resp.isPresent() || resp.get() != ButtonType.OK) {
            return;
        }

        try {
            String ref = cmbRef.getValue();
            Parada refParada = rec.buscarParada(ref);

            double d1 = Double.parseDouble(txtD1.getText().trim());
            double v1 = Double.parseDouble(txtV1.getText().trim());
            double d2 = 0.0;
            double v2 = 0.0;

            // Si la referencia es la ultima, la nueva parada queda al final sin tramo
            if (refParada.getSiguiente() != null) {
                d2 = Double.parseDouble(txtD2.getText().trim());
                v2 = Double.parseDouble(txtV2.getText().trim());
            }

            boolean ok = rec.insertarParada(ref, txtNombre.getText(), d1, v1, d2, v2);

            if (ok) {
                mostrarMensaje("Parada \"" + txtNombre.getText().trim() + "\" insertada.");
                actualizar();
            } else {
                mostrarMensaje("No se pudo insertar: el nombre ya existe.");
            }

        } catch (NumberFormatException e) {
            mostrarMensaje("Escribe numeros validos en distancias y velocidades.");
        } catch (IllegalArgumentException e) {
            mostrarMensaje("Datos invalidos: " + e.getMessage());
        }
    }

    private void dialogoEliminar() {

        if (camionActual == null) {
            return;
        }

        RecorridoCamion rec = camionActual.getRecorrido();

        if (rec.getCantidadLugares() <= 2) {
            mostrarMensaje("Un recorrido necesita al menos 2 paradas.");
            return;
        }

        ChoiceDialog<String> dialogo = new ChoiceDialog<>();
        for (int i = 0; i < rec.getCantidadLugares(); i++) {
            dialogo.getItems().add(rec.obtenerParada(i).getNombre());
        }
        dialogo.setSelectedItem(dialogo.getItems().get(0));
        dialogo.setTitle("Eliminar parada");
        dialogo.setHeaderText("Elige la parada a eliminar");
        dialogo.setContentText("Parada:");

        Optional<String> resp = dialogo.showAndWait();

        if (resp.isPresent()) {
            if (rec.eliminarParada(resp.get())) {
                mostrarMensaje("Parada \"" + resp.get() + "\" eliminada.");
                actualizar();
            } else {
                mostrarMensaje("No se encontro la parada.");
            }
        }
    }

    private void mostrarMensaje(String texto) {
        lblMensaje.setText(texto);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
