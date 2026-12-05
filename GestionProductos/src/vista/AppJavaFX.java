package vista;





import enums.*;
import excepciones.ProductoDuplicadoException;
import java.util.List;
import javafx.application.Application;
import javafx.collections.*;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import modelo.*;
import persistencia.GestorArchivos;
import servicio.*;

public class AppJavaFX extends Application {

    private final GestorProductos gestor = new GestorProductos();
    private final ObservableList<Producto> datosTabla = FXCollections.observableArrayList();
    private final Label lblEstado = new Label("Listo.");
    private String filtroActual = "Todos";

    @Override
    public void start(Stage stage) {
        cargarDatosEjemplo();
        TablaProductos tabla = new TablaProductos(datosTabla);
        PanelFormulario formulario = new PanelFormulario(gestor, this::refrescarTabla, lblEstado);

        tabla.getSelectionModel().selectedItemProperty().addListener((o, old, sel) -> {
            if (sel != null) formulario.cargarProducto(sel);
        });

        BorderPane root = new BorderPane(tabla, crearPanelSuperior(), formulario, crearPanelInferior(), null);
        root.setPadding(new Insets(10));

        stage.setTitle("Tienda Electrónica - Final Programación II");
        stage.setScene(new Scene(root, 1150, 580));
        stage.show();
    }

    private HBox crearPanelSuperior() {
        ComboBox<String> cmbOrden = new ComboBox<>(FXCollections.observableArrayList("Código (Natural)", "Precio (Menor a Mayor)", "Stock (Mayor a Menor)"));
        cmbOrden.setValue("Código (Natural)");
        cmbOrden.setOnAction(e -> {
            switch (cmbOrden.getValue()) {
                case "Precio (Menor a Mayor)": datosTabla.setAll(gestor.ordenarPorCriterio(new ComparadorPorPrecio())); break;
                case "Stock (Mayor a Menor)": datosTabla.setAll(gestor.ordenarPorCriterio(new ComparadorPorStock())); break;
                default: datosTabla.setAll(gestor.ordenarNatural());
            }
        });

        ComboBox<String> cmbFiltro = new ComboBox<>(FXCollections.observableArrayList("Todos", "Smartphones", "Notebooks", "Periféricos", "Disponibles"));
        cmbFiltro.setValue("Todos");
        cmbFiltro.setOnAction(e -> {
            filtroActual = cmbFiltro.getValue();
            List<Producto> base = gestor.listarTodos();
            switch (filtroActual) {
                case "Smartphones":
                    datosTabla.setAll(GestorProductos.filtrarProductos(base, p -> p instanceof Smartphone));
                    break;
                case "Notebooks":
                    datosTabla.setAll(GestorProductos.filtrarProductos(base, p -> p instanceof Notebook));
                    break;
                case "Periféricos": 
                    datosTabla.setAll(GestorProductos.filtrarProductos(base, p -> p instanceof Periferico));
                    break;
                case "Disponibles": 
                    datosTabla.setAll(GestorProductos.filtrarProductos(base, p -> p.getEstado() == EstadoProducto.DISPONIBLE && p.getStock() > 0)); 
                    break;

                default: datosTabla.setAll(base);
            }
        });

        TextField txtAumento = new TextField("10");
        txtAumento.setPrefWidth(50);

        Button btnAumentar = crearBoton("Aumentar % (Consumer)", () -> {
            double porc = Double.parseDouble(txtAumento.getText());
            gestor.aplicarModificacionMasiva(p -> p.incrementarPrecio(porc));
            refrescarTabla();
            lblEstado.setText("Precios aumentados un " + porc + "%");
        });

        Button btnTotal = crearBoton("Total Stock ", () -> {
    double totalUnidades = gestor.calcularTotalInventario(p -> (double) p.getStock());
    new Alert(Alert.AlertType.INFORMATION, "Total de unidades en stock: " + (int) totalUnidades).showAndWait();
});


        HBox top = new HBox(10, new Label("Ordenar:"), cmbOrden, new Label("Filtrar:"), cmbFiltro, new Separator(), new Label("Aumento %:"), txtAumento, btnAumentar, btnTotal);
        top.setAlignment(Pos.CENTER_LEFT);
        top.setPadding(new Insets(0, 0, 10, 0));
        return top;
    }

    private VBox crearPanelInferior() {
        HBox bar = new HBox(8,
            crearBoton("Guardar .DAT", () -> { GestorArchivos.guardarBinario("productos.dat", gestor.listarTodos()); lblEstado.setText("Guardado en .dat"); }),
            crearBoton("Cargar .DAT", () -> { gestor.reemplazarLista(GestorArchivos.cargarBinario("productos.dat")); refrescarTabla(); lblEstado.setText("Cargado desde .dat"); }),
            crearBoton("Guardar CSV", () -> { GestorArchivos.guardarCSV("productos.csv", gestor.listarTodos()); lblEstado.setText("Guardado en .csv"); }),
            crearBoton("Cargar CSV", () -> { gestor.reemplazarLista(GestorArchivos.cargarCSV("productos.csv")); refrescarTabla(); lblEstado.setText("Cargado desde .csv"); }),
            crearBoton("Guardar JSON", () -> { GestorArchivos.guardarJSON("productos.json", gestor.listarTodos()); lblEstado.setText("Guardado en .json"); }),
            crearBoton("Cargar JSON", () -> { gestor.reemplazarLista(GestorArchivos.cargarJSON("productos.json")); refrescarTabla(); lblEstado.setText("Cargado desde .json"); }),
            crearBoton("Exportar TXT", () -> { GestorArchivos.exportarListadoTXT("reporte.txt", filtroActual, List.copyOf(datosTabla)); lblEstado.setText("Exportado a reporte.txt"); })
        );
        bar.setPadding(new Insets(10, 0, 5, 0));
        return new VBox(5, new Separator(), bar, lblEstado);
    }

    @FunctionalInterface
    private interface Accion { void ejecutar() throws Exception; }

    private Button crearBoton(String texto, Accion accion) {
        Button btn = new Button(texto);
        btn.setOnAction(e -> {
            try { accion.ejecutar(); }
            catch (Exception ex) { new Alert(Alert.AlertType.ERROR, ex.getMessage()).showAndWait(); }
        });
        return btn;
    }

    private void refrescarTabla() { datosTabla.setAll(gestor.listarTodos()); }

    private void cargarDatosEjemplo() {
        try {
            gestor.agregar(new Smartphone("S01", "Samsung Galaxy S24", 850000, 10, EstadoProducto.DISPONIBLE, 256, SistemaOperativo.ANDROID));
            gestor.agregar(new Notebook("N01", "Lenovo ThinkPad", 950000, 8, EstadoProducto.DISPONIBLE, 16, UsoNotebook.OFICINA));
            gestor.agregar(new Periferico("P01", "Mouse Logitech G502", 75000, 25, EstadoProducto.DISPONIBLE, TipoConexion.USB, true));
            refrescarTabla();
        } catch (ProductoDuplicadoException ignored) {}
    }

    public static void main(String[] args) { launch(args); }
}
