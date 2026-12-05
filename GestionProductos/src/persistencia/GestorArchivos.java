
package persistencia;

import enums.EstadoProducto;
import enums.SistemaOperativo;
import enums.TipoConexion;
import enums.UsoNotebook;
import modelo.Notebook;
import modelo.Periferico;
import modelo.Producto;
import modelo.Smartphone;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 *
 * @author kary_
 */
public class GestorArchivos {
    //1. serializacion binaria(.dat)
    
    public static void guardarBinario(String ruta, List<Producto> productos) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(ruta))) {
            oos.writeObject(productos);
        }
    }
    @SuppressWarnings("unchecked")
    public static List<Producto> cargarBinario(String ruta) throws IOException, ClassNotFoundException{
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(ruta))){
            return(List<Producto>) ois.readObject();
        }
    }
    
    
    //2 persistencia en .csv
    public static void guardarCSV(String ruta, List<Producto> productos) throws IOException{
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(ruta))){
            //ENCABEZADO CSV
            
            bw.write("TIPO;CODIGO;NOMBRE;PRECIO_BASE;STOCK;ESTADO;ATRIBUTO_1;ATRIBUTO_2");
            bw.newLine();
            
            
            for(Producto p:  productos){
                if(p instanceof Smartphone){
                  Smartphone s = (Smartphone) p;
                    bw.write(String.format("SMARTPHONE;%s;%s;%s;%d;%s;%d;%s",
                            s.getCodigo(), s.getNombre(), s.getPrecioBase(), s.getStock(),
                            s.getEstado(), s.getAlmacenamientoGB(), s.getSistemaOperativo()));  
                } else if (p instanceof Notebook) {
                    Notebook n = (Notebook) p;
                    bw.write(String.format("NOTEBOOK;%s;%s;%s;%d;%s;%d;%s",
                            n.getCodigo(), n.getNombre(), n.getPrecioBase(), n.getStock(),
                            n.getEstado(), n.getRamGB(), n.getUsoRecomendado()));
                } else if (p instanceof Periferico) {
                    Periferico per = (Periferico) p;
                    bw.write(String.format("PERIFERICO;%s;%s;%s;%d;%s;%s;%b",
                            per.getCodigo(), per.getNombre(), per.getPrecioBase(), per.getStock(),
                            per.getEstado(), per.getTipoConexion(), per.isEsGamer()));
                }
                bw.newLine();
            }
        }
    }
    
    public static List<Producto> cargarCSV(String ruta) throws IOException {
        List<Producto> lista = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(ruta))) {
            String linea = br.readLine(); // Saltar encabezado
            while ((linea = br.readLine()) != null) {
                if (linea.trim().isEmpty()) continue;
                String[] datos = linea.split(";");
                
                String tipo = datos[0];
                String codigo = datos[1];
                String nombre = datos[2];
                double precioBase = Double.parseDouble(datos[3].replace(",", "."));
                int stock = Integer.parseInt(datos[4]);
                EstadoProducto estado = EstadoProducto.valueOf(datos[5]);

                switch (tipo) {
                    case "SMARTPHONE":
                        int almacenamiento = Integer.parseInt(datos[6]);
                        SistemaOperativo so = SistemaOperativo.valueOf(datos[7]);
                        lista.add(new Smartphone(codigo,nombre,precioBase,stock, 
                     estado,almacenamiento, so));
                        break;
                    case "NOTEBOOK":
                        int ram = Integer.parseInt(datos[6]);
                        UsoNotebook uso = UsoNotebook.valueOf(datos[7]);
                        lista.add(new Notebook(codigo, nombre, precioBase, stock, estado, ram, uso));
                        break;
                    case "PERIFERICO":
                        TipoConexion conexion = TipoConexion.valueOf(datos[6]);
                        boolean esGamer = Boolean.parseBoolean(datos[7]);
                        lista.add(new Periferico(codigo, nombre, precioBase, stock, estado, conexion, esGamer));
                        break;
                }
            }
        }
        return lista;
    }
    //3 persistencia en json, sin librerias externas
    
    public static void guardarJSON(String ruta, List<Producto> productos) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append("[\n");

        for (int i = 0; i < productos.size(); i++) {
            Producto p = productos.get(i);
            sb.append("  {\n");
            sb.append("    \"codigo\": \"").append(p.getCodigo()).append("\",\n");
            sb.append("    \"nombre\": \"").append(p.getNombre()).append("\",\n");
            sb.append("    \"precioBase\": ").append(String.valueOf(p.getPrecioBase()).replace(",", ".")).append(",\n");
            sb.append("    \"stock\": ").append(p.getStock()).append(",\n");
            sb.append("    \"estado\": \"").append(p.getEstado()).append("\",\n");

            if (p instanceof Smartphone) {
                Smartphone s = (Smartphone) p;
                sb.append("    \"tipo\": \"SMARTPHONE\",\n");
                sb.append("    \"almacenamientoGB\": ").append(s.getAlmacenamientoGB()).append(",\n");
                sb.append("    \"sistemaOperativo\": \"").append(s.getSistemaOperativo()).append("\"\n");
            } else if (p instanceof Notebook) {
                Notebook n = (Notebook) p;
                sb.append("    \"tipo\": \"NOTEBOOK\",\n");
                sb.append("    \"ramGB\": ").append(n.getRamGB()).append(",\n");
                sb.append("    \"usoRecomendado\": \"").append(n.getUsoRecomendado()).append("\"\n");
            } else if (p instanceof Periferico) {
                Periferico per = (Periferico) p;
                sb.append("    \"tipo\": \"PERIFERICO\",\n");
                sb.append("    \"tipoConexion\": \"").append(per.getTipoConexion()).append("\",\n");
                sb.append("    \"esGamer\": ").append(per.isEsGamer()).append("\n");
            }

            sb.append("  }");
            if (i < productos.size() - 1) {
                sb.append(",");
            }
            sb.append("\n");
        }
        sb.append("]");

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(ruta))) {
            bw.write(sb.toString());
        }
    }

    public static List<Producto> cargarJSON(String ruta) throws IOException {
        List<Producto> lista = new ArrayList<>();
        String contenido = new String(Files.readAllBytes(Paths.get(ruta)));

        // Extrae cada bloque entre llaves { ... }
        Pattern patronObjeto = Pattern.compile("\\{([^}]*)\\}");
        Matcher matcher = patronObjeto.matcher(contenido);

        while (matcher.find()) {
            String bloque = matcher.group(1);
            String tipo = extraerValorJSON(bloque, "tipo");
            String codigo = extraerValorJSON(bloque, "codigo");
            String nombre = extraerValorJSON(bloque, "nombre");
            double precioBase = Double.parseDouble(extraerValorJSON(bloque, "precioBase"));
            int stock = Integer.parseInt(extraerValorJSON(bloque, "stock"));
            EstadoProducto estado = EstadoProducto.valueOf(extraerValorJSON(bloque, "estado"));

            switch (tipo) {
                case "SMARTPHONE":
                    int almacenamiento = Integer.parseInt(extraerValorJSON(bloque, "almacenamientoGB"));
                    SistemaOperativo so = SistemaOperativo.valueOf(extraerValorJSON(bloque, "sistemaOperativo"));
                    lista.add(new Smartphone(codigo,nombre,precioBase,stock, 
                     estado,almacenamiento, so));
                    break;
                case "NOTEBOOK":
                    int ram = Integer.parseInt(extraerValorJSON(bloque, "ramGB"));
                    UsoNotebook uso = UsoNotebook.valueOf(extraerValorJSON(bloque, "usoRecomendado"));
                    lista.add(new Notebook(codigo, nombre, precioBase, stock, estado, ram, uso));
                    break;
                case "PERIFERICO":
                    TipoConexion conexion = TipoConexion.valueOf(extraerValorJSON(bloque, "tipoConexion"));
                    boolean esGamer = Boolean.parseBoolean(extraerValorJSON(bloque, "esGamer"));
                    lista.add(new Periferico(codigo, nombre, precioBase, stock, estado, conexion, esGamer));
                    break;
            }
        }
        return lista;
    }

    private static String extraerValorJSON(String bloque, String clave) {
        Pattern p = Pattern.compile("\"" + clave + "\"\\s*:\\s*\"?([^\",\\n\\r]+)\"?");
        Matcher m = p.matcher(bloque);
        return m.find() ? m.group(1).trim() : "";
    }
    
    
  public static void exportarListadoTXT(String ruta, String tituloFiltro, List<Producto> productosFiltrados) throws IOException {
    try (BufferedWriter bw = new BufferedWriter(new FileWriter(ruta))) {
        String fecha = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
        bw.write("==========================================================================");
        bw.newLine();
        bw.write("   TIENDA ELECTRÓNICA - REPORTE DE INVENTARIO FILTRADO");
        bw.newLine();
        bw.write("   Criterio aplicado: " + tituloFiltro);
        bw.newLine();
        bw.write("   Fecha de emisión: " + fecha + " | Cantidad de ítems: " + productosFiltrados.size());
        bw.newLine();
        bw.write("==========================================================================");
        bw.newLine();
        bw.newLine();

        for (Producto p : productosFiltrados) {
            bw.write("• " + p.toString());
            bw.newLine();
        }

        bw.newLine();
        bw.write("==========================================================================");
    }
}

}
