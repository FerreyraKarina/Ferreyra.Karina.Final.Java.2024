/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package modelo;

import enums.EstadoProducto;
import enums.TipoDescuento;
import enums.UsoNotebook;
import interfaces.Promocionable;

/**
 *
 * @author kary_
 */
public class Notebook extends Producto implements Promocionable  {
    private int ramGB;
    private UsoNotebook usoRecomendado;

    
    
    
    //1. const completop

    public Notebook(String codigo, String nombre, double precioBase,
            int stock, EstadoProducto estado, int ramGB, UsoNotebook usoRecomendado) {
        super(codigo, nombre, precioBase, stock, estado);
        this.ramGB = ramGB;
        this.usoRecomendado = usoRecomendado;
    }
    
    
       // 2. Constructor con un parámetro menos (asume 16 GB de RAM por defecto)
    public Notebook(String codigo, String nombre, double precioBase, int stock,
                    EstadoProducto estado, UsoNotebook usoRecomendado) {
        this(codigo, nombre, precioBase, stock, estado, 16, usoRecomendado);
    }

    // 3. Constructor a elección (estado DISPONIBLE y 16 GB de RAM)
    public Notebook(String codigo, String nombre, double precioBase, int stock,
                    UsoNotebook usoRecomendado) {
        this(codigo, nombre, precioBase, stock, EstadoProducto.DISPONIBLE, 16, usoRecomendado);
    }
    
   
    @Override
    public double calcularPrecioFinal() {
        //iva 10.5% para equipos de computacion
        return this.getPrecioBase() * .105;
    }

    
    @Override
    public double calcularPrecioConDescuento(double porcentaje, TipoDescuento tipo) {
        double factor = 1.0;
        switch(tipo){
            case TEMPORADA:
                factor = 1.0 -(porcentaje / 100.0);
                break;
            case LIQUIDACION:
                factor= 1.0 -((porcentaje + 5.0) / 100.0);
                break;
            default:
                factor = 1.0;
                break;
        }
        return calcularPrecioFinal() * Math.max(0.0, factor);
    }
    
    public int getRamGB(){
        return ramGB;
    }

    @Override
    public String toString() {
        return super.toString()+String.format(" | Uso: %s | RAM: %dGB", usoRecomendado, ramGB);
    }

    @Override
    public String getTipoProducto() {
        return "Notebook";
    }

    public UsoNotebook getUsoRecomendado() {
        return usoRecomendado;
    }

   
    
    
    
}
