
package modelo;

import enums.EstadoProducto;
import enums.TipoConexion;

/**
 *
 * @author kary_
 */
public class Periferico extends Producto{
    private TipoConexion tipoConexion;
    private boolean esGamer;

    public Periferico(String codigo, String nombre, double precioBase, int stock, EstadoProducto estado,
            TipoConexion tipoConexion, boolean esGamer) {
        super(codigo, nombre, precioBase, stock, estado);
        this.tipoConexion = tipoConexion;
        this.esGamer = esGamer;
    }
    
      public Periferico(String codigo, String nombre, double precioBase, int stock,
                      EstadoProducto estado, TipoConexion tipoConexion) {
        this(codigo, nombre, precioBase, stock, estado, tipoConexion, false);
    }
    
       public Periferico(String codigo, String nombre, double precioBase, int stock,
                      TipoConexion tipoConexion) {
        this(codigo, nombre, precioBase, stock, EstadoProducto.DISPONIBLE, tipoConexion, false);
    }
    
   
    @Override
    public double calcularPrecioFinal() {
        //iva 21%+ recargo del 5% si es linea GAMER
        double precioConIva = this.getPrecioBase() * 1.21;
        return esGamer ? precioConIva * 1.05 : precioConIva;
    }
    public TipoConexion getTipoConexion() {
        return tipoConexion; 
    }
    
    public boolean isEsGamer() {
        return esGamer; 
    }

    @Override
    public String toString() {
        return super.toString() + String.format(" | Conexión: %s | Gamer: %s", tipoConexion, esGamer ? "Sí" : "No");
    }

    @Override
    public String getTipoProducto() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }


}
