package vista;

import java.util.function.Function;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.ObservableList;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import modelo.*;

public class TablaProductos extends TableView<Producto> {

    public TablaProductos(ObservableList<Producto> datos) {
        super(datos);
        getColumns().addAll(
            crearColumna("Código", Producto::getCodigo, 70),
            crearColumna("Tipo", p -> p.getClass().getSimpleName(), 95),
            crearColumna("Nombre", Producto::getNombre, 150),
            crearColumna("Precio Base", p -> String.format("$%.2f", p.getPrecioBase()), 100),
            crearColumna("Precio Final", p -> String.format("$%.2f", p.calcularPrecioFinal()), 100),
            crearColumna("Stock", p -> String.valueOf(p.getStock()), 60),
            crearColumna("Estado", p -> p.getEstado().name(), 95),
            crearColumna("Detalle", this::obtenerDetalle, 170)
        );
    }

    private TableColumn<Producto, String> crearColumna(String titulo, Function<Producto, String> extractor, double ancho) {
        TableColumn<Producto, String> col = new TableColumn<>(titulo);
        col.setCellValueFactory(c -> new SimpleStringProperty(extractor.apply(c.getValue())));
        col.setPrefWidth(ancho);
        return col;
    }

    private String obtenerDetalle(Producto p) {
        if (p instanceof Smartphone) return ((Smartphone) p).getSistemaOperativo() + " - " + ((Smartphone) p).getAlmacenamientoGB() + "GB";
        if (p instanceof Notebook) return ((Notebook) p).getUsoRecomendado() + " - " + ((Notebook) p).getRamGB() + "GB RAM";
        if (p instanceof Periferico) return ((Periferico) p).getTipoConexion() + (((Periferico) p).isEsGamer() ? " (Gamer)" : "");
        return "";
    }
}
