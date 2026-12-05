package modelo;


import enums.EstadoProducto;
import enums.SistemaOperativo;
import enums.TipoConexion;
import enums.TipoDescuento;
import enums.UsoNotebook;
import excepciones.ProductoDuplicadoException;
import excepciones.ProductoNoEncontradoException;
import interfaces.Promocionable;
import modelo.Notebook;
import modelo.Periferico;
import modelo.Producto;
import modelo.Smartphone;
import persistencia.GestorArchivos;
import servicio.ComparadorPorPrecio;
import servicio.ComparadorPorStock;
import servicio.GestorProductos;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
public class Prueba {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        // TODO code application logic here
           GestorProductos gestor = new GestorProductos();

        System.out.println("=== 1. PRUEBA DE ALTA (CRUD) Y CONSTRUCTORES SOBRECARGADOS ===");
        try {
            // Usando los 3 tipos de constructores sobrecargados
            gestor.agregar(new Smartphone("S01", "Samsung Galaxy S24", 850000, 10, SistemaOperativo.ANDROID));
            gestor.agregar(new Smartphone("S02", "iPhone 15", 1200000, 5, SistemaOperativo.IOS)); // Constructor de 5 parámetros
            gestor.agregar(new Notebook("N01", "Lenovo ThinkPad", 950000, 8, EstadoProducto.DISPONIBLE, 16, UsoNotebook.OFICINA));
            gestor.agregar(new Notebook("N02", "Asus ROG Strix", 1800000, 3, UsoNotebook.GAMING)); // Constructor de 5 parámetros
            gestor.agregar(new Periferico("P01", "Mouse Logitech G502", 75000, 25, EstadoProducto.DISPONIBLE, TipoConexion.USB, true));
            gestor.agregar(new Periferico("P02", "Teclado Oficina", 25000, 40, TipoConexion.BLUETOOTH)); // Constructor de 5 parámetros

            // Prueba de excepción por código duplicado
            System.out.println("Intentando agregar código duplicado S01...");
            gestor.agregar(new Smartphone("S01", "Otro Celular", 500000, 2, SistemaOperativo.ANDROID));

        } catch (ProductoDuplicadoException e) {
            System.out.println("Excepción capturada correctamente -> " + e.getMessage());
        }

        System.out.println("\n=== 2. PRUEBA DE ITERATOR PERSONALIZADO ===");
        // Al implementar Iterable<Producto>, podemos recorrer el gestor directamente con for-each
        for (Producto p : gestor) {
            System.out.println(p);
        }

        System.out.println("\n=== 3. PRUEBA DE INTERFAZ PROMOCIONABLE ===");
        try {
            Producto buscado = gestor.buscarPorCodigo("S01");
            if (buscado instanceof Promocionable) {
                Promocionable promo = (Promocionable) buscado;
                double precioConDesc = promo.calcularPrecioConDescuento(15, TipoDescuento.TEMPORADA);
                System.out.printf("Precio original %s: $%.2f | Con 15%% descuento: $%.2f%n",
                        buscado.getNombre(), buscado.calcularPrecioFinal(), precioConDesc);
            }
        } catch (ProductoNoEncontradoException e) {
            System.out.println(e.getMessage());
        }

        System.out.println("\n=== 4. PRUEBA DE ORDENAMIENTOS (COMPARABLE Y COMPARATOR) ===");
        System.out.println("--- Ordenado por Precio Final (Menor a Mayor) ---");
        for (Producto p : gestor.ordenarPorCriterio(new ComparadorPorPrecio())) {
            System.out.println(p);
        }

        System.out.println("--- Ordenado por Stock (Mayor a Menor) ---");
        for (Producto p : gestor.ordenarPorCriterio(new ComparadorPorStock())) {
            System.out.println(p);
        }

        System.out.println("\n=== 5. PRUEBA DE WILDCARDS (? extends y ? super) ===");
        // Límite superior (? extends Producto): filtramos solo Notebooks
        List<Producto> soloNotebooks = GestorProductos.filtrarProductos(
                gestor.listarTodos(),
                p -> p instanceof Notebook
        );
        System.out.println("Notebooks filtradas: " + soloNotebooks.size());

        // Límite inferior (? super Producto): exportamos a una lista de Object
        List<Object> listaGeneral = new ArrayList<>();
        gestor.exportarHaciaLista(listaGeneral);
        System.out.println("Elementos copiados a List<Object>: " + listaGeneral.size());

        System.out.println("\n=== 6. PRUEBA DE INTERFACES FUNCIONALES (CONSUMER Y FUNCTION) ===");
        // Consumer: aumentar un 10% el precio base a todos los productos
        gestor.aplicarModificacionMasiva(p -> p.incrementarPrecio(10.0));
        System.out.println("Precios incrementados un 10% con Consumer.");

        // Function: calcular el valor económico total del inventario (precioFinal * stock)
        double valorTotalStock = gestor.calcularTotalInventario(p -> p.calcularPrecioFinal() * p.getStock());
        System.out.printf("Valor total del inventario: $%.2f%n", valorTotalStock);

        System.out.println("\n=== 7. PRUEBA DE PERSISTENCIA (BINARIO, CSV, JSON Y TXT) ===");
        try {
            // Guardar en los 4 formatos
            GestorArchivos.guardarBinario("productos.dat", gestor.listarTodos());
            GestorArchivos.guardarCSV("productos.csv", gestor.listarTodos());
            GestorArchivos.guardarJSON("productos.json", gestor.listarTodos());
            GestorArchivos.exportarListadoTXT("reporte_notebooks.txt", "Solo Notebooks en Stock", soloNotebooks);
            System.out.println("Archivos generados con éxito: productos.dat, productos.csv, productos.json y reporte_notebooks.txt");

            // Probar lectura desde CSV y JSON
            List<Producto> desdeCSV = GestorArchivos.cargarCSV("productos.csv");
            System.out.println("Productos recuperados desde CSV: " + desdeCSV.size());

            List<Producto> desdeJSON = GestorArchivos.cargarJSON("productos.json");
            System.out.println("Productos recuperados desde JSON: " + desdeJSON.size());

        } catch (IOException e) {
            System.out.println("Error de archivo: " + e.getMessage());
        }
    



    }
}
