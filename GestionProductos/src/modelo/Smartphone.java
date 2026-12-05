
package modelo;

import enums.EstadoProducto;
import enums.SistemaOperativo;
import enums.TipoDescuento;
import interfaces.Promocionable;

/**
 *
 * @author kary_
 */
public class Smartphone extends Producto implements Promocionable {
    private int almacenamientoGB;
    private SistemaOperativo sistemaOperativo;
    

//1.Constructor completo

    public Smartphone(String codigo, String nombre, double precioBase, int stock, 
            EstadoProducto estado,int almacenamientoGB, SistemaOperativo sistemaOperativo) {
        super(codigo, nombre, precioBase, stock, estado);
        this.almacenamientoGB = almacenamientoGB;
        this.sistemaOperativo = sistemaOperativo;
    }

//2. con un parametro menos
    public Smartphone(SistemaOperativo sistemaOperativo, String codigo, String nombre, double precioBase, int stock, EstadoProducto estado) {
        super(codigo, nombre, precioBase, stock, estado);
        this.sistemaOperativo = sistemaOperativo;
    }

    
//3. a eleccion

   // 3. Constructor de 5 parámetros (asume EstadoProducto.DISPONIBLE y 128 GB por defecto)
public Smartphone(String codigo, String nombre, double precioBase, int stock,
                  SistemaOperativo sistemaOperativo) {
    this(codigo, nombre, precioBase, stock, EstadoProducto.DISPONIBLE, 128, sistemaOperativo);
}

    


    @Override
    public double calcularPrecioFinal() {
       //IVA 21%
       return this.getPrecioBase() *1.21;
    }


    @Override
    public double calcularPrecioConDescuento(double porcentaje, TipoDescuento tipo) {
        double factor = 1.0;
        switch(tipo){
            case TEMPORADA:
                factor = 1.0 - (porcentaje / 100.0);
                break;
            case LIQUIDACION:
                factor = 1.0 - ((porcentaje + 10.0)/ 100.0);
                break;
            default:
                factor = 1.0;
                break;
        }
        return calcularPrecioFinal() * Math.max(0.0, factor);
    }
    
    public int getAlmacenamientoGB(){
        return almacenamientoGB;
    }
    public SistemaOperativo getSistemaOperativo(){
        return sistemaOperativo;
    }

    @Override
    public String toString() {
        return super.toString() + String.format(" | SO: %s | Almacenamiento: %dGB", sistemaOperativo, almacenamientoGB);
    }

    @Override
    public String getTipoProducto() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

   
    
    
    
}
