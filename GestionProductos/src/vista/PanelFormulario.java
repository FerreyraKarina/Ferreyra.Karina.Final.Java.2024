package vista;

import enums.*;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import modelo.*;
import servicio.GestorProductos;

public class PanelFormulario extends VBox {

    private final ComboBox<String> cmbTipo = new ComboBox<>(FXCollections.observableArrayList("Smartphone", "Notebook", "Periferico"));
    private final ComboBox<EstadoProducto> cmbEstado = new ComboBox<>(FXCollections.observableArrayList(EstadoProducto.values()));
    private final ComboBox<Object> cmbExtra2 = new ComboBox<>();
    private final TextField txtCodigo = new TextField(), txtNombre = new TextField(), txtPrecio = new TextField(), txtStock = new TextField(), txtExtra1 = new TextField();
    private final Label lblExtra1 = new Label(), lblExtra2 = new Label();
    private final CheckBox chkGamer = new CheckBox("Es Gamer");

    public PanelFormulario(GestorProductos gestor, Runnable alActualizarVista, Label lblEstado) {
        super(10);
        setPadding(new Insets(0, 0, 0, 15));

        GridPane grid = new GridPane();
        grid.setHgap(8); grid.setVgap(8);
        cmbTipo.setValue("Smartphone");
        cmbEstado.setValue(EstadoProducto.DISPONIBLE);
        cmbTipo.setOnAction(e -> actualizarCamposDinamicos());

        grid.addRow(0, new Label("Categoría:"), cmbTipo);
        grid.addRow(1, new Label("Código:"), txtCodigo);
        grid.addRow(2, new Label("Nombre:"), txtNombre);
        grid.addRow(3, new Label("Precio Base:"), txtPrecio);
        grid.addRow(4, new Label("Stock:"), txtStock);
        grid.addRow(5, new Label("Estado:"), cmbEstado);
        grid.addRow(6, lblExtra1, txtExtra1);
        grid.addRow(7, lblExtra2, cmbExtra2);
        grid.add(chkGamer, 1, 8);
        actualizarCamposDinamicos();

        Button btnAgregar = new Button("Agregar");
        btnAgregar.setOnAction(e -> ejecutar(() -> { gestor.agregar(leerProducto()); alActualizarVista.run(); limpiar(); lblEstado.setText("Agregado."); }));

        Button btnActualizar = new Button("Actualizar");
        btnActualizar.setOnAction(e -> ejecutar(() -> { gestor.actualizar(leerProducto()); alActualizarVista.run(); lblEstado.setText("Actualizado."); }));

        Button btnEliminar = new Button("Eliminar");
        btnEliminar.setOnAction(e -> ejecutar(() -> { gestor.eliminar(txtCodigo.getText().trim()); alActualizarVista.run(); limpiar(); lblEstado.setText("Eliminado."); }));

        Button btnLimpiar = new Button("Limpiar");
        btnLimpiar.setOnAction(e -> limpiar());

        getChildren().addAll(new Label("Datos del Producto"), grid, new HBox(6, btnAgregar, btnActualizar, btnEliminar, btnLimpiar));
    }

    private void actualizarCamposDinamicos() {
        String tipo = cmbTipo.getValue();
        boolean esPerif = "Periferico".equals(tipo);
        lblExtra1.setVisible(!esPerif); txtExtra1.setVisible(!esPerif); chkGamer.setVisible(esPerif);

        if ("Smartphone".equals(tipo)) {
            lblExtra1.setText("Almacenamiento (GB):"); lblExtra2.setText("Sistema Operativo:");
            cmbExtra2.setItems(FXCollections.observableArrayList(SistemaOperativo.values())); cmbExtra2.setValue(SistemaOperativo.ANDROID);
        } else if ("Notebook".equals(tipo)) {
            lblExtra1.setText("Memoria RAM (GB):"); lblExtra2.setText("Uso Recomendado:");
            cmbExtra2.setItems(FXCollections.observableArrayList(UsoNotebook.values())); cmbExtra2.setValue(UsoNotebook.OFICINA);
        } else {
            lblExtra2.setText("Tipo Conexión:");
            cmbExtra2.setItems(FXCollections.observableArrayList(TipoConexion.values())); cmbExtra2.setValue(TipoConexion.USB);
        }
    }

    private Producto leerProducto() {
        String cod = txtCodigo.getText().trim(), nom = txtNombre.getText().trim();
        if (cod.isEmpty() || nom.isEmpty()) throw new IllegalArgumentException("Código y nombre obligatorios.");
        double precio = Double.parseDouble(txtPrecio.getText().trim());
        int stock = Integer.parseInt(txtStock.getText().trim());
        EstadoProducto est = cmbEstado.getValue();

        if ("Smartphone".equals(cmbTipo.getValue())) return new Smartphone(cod, nom, precio, stock, est, Integer.parseInt(txtExtra1.getText().trim()), (SistemaOperativo) cmbExtra2.getValue());
        if ("Notebook".equals(cmbTipo.getValue())) return new Notebook(cod, nom, precio, stock, est, Integer.parseInt(txtExtra1.getText().trim()), (UsoNotebook) cmbExtra2.getValue());
        return new Periferico(cod, nom, precio, stock, est, (TipoConexion) cmbExtra2.getValue(), chkGamer.isSelected());
    }

    public void cargarProducto(Producto p) {
        txtCodigo.setText(p.getCodigo()); txtNombre.setText(p.getNombre());
        txtPrecio.setText(String.valueOf(p.getPrecioBase())); txtStock.setText(String.valueOf(p.getStock()));
        cmbEstado.setValue(p.getEstado()); cmbTipo.setValue(p.getClass().getSimpleName());
        actualizarCamposDinamicos();

        if (p instanceof Smartphone) { txtExtra1.setText(String.valueOf(((Smartphone) p).getAlmacenamientoGB())); cmbExtra2.setValue(((Smartphone) p).getSistemaOperativo()); }
        else if (p instanceof Notebook) { txtExtra1.setText(String.valueOf(((Notebook) p).getRamGB())); cmbExtra2.setValue(((Notebook) p).getUsoRecomendado()); }
        else if (p instanceof Periferico) { cmbExtra2.setValue(((Periferico) p).getTipoConexion()); chkGamer.setSelected(((Periferico) p).isEsGamer()); }
    }

    public void limpiar() {
        txtCodigo.clear(); txtNombre.clear(); txtPrecio.clear(); txtStock.clear(); txtExtra1.clear(); chkGamer.setSelected(false);
    }

    @FunctionalInterface
    private interface Accion { void run() throws Exception; }

    private void ejecutar(Accion a) {
        try { a.run(); }
        catch (NumberFormatException ex) { new Alert(Alert.AlertType.ERROR, "Verifica los campos numéricos.").showAndWait(); }
        catch (Exception ex) { new Alert(Alert.AlertType.WARNING, ex.getMessage()).showAndWait(); }
    }
}

