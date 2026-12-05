package modelo;


import enums.EstadoProducto;
import java.io.Serializable;
import java.util.Objects;


public abstract class Producto implements Comparable<Producto>,Serializable {
    protected String codigo;
    protected String nombre;
    protected double precioBase;
    protected int stock;
    protected EstadoProducto estado;
    
    
    //1 ->  CONSTRUCTOR CON TODOS LOS ATRIBUTOS

    public Producto(String codigo, String nombre,double precioBase, int stock, EstadoProducto estado) {
    this.codigo = codigo;
    this.nombre = nombre;
    this.precioBase = precioBase;
    this.stock = stock;
    this.estado = estado;
    
    }
    
    
    //2 -> CONSTRUCTOR CON UN PARAMETRO MENOS
    public Producto(String codigo, String nombre, double precioBase, int stock) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.precioBase = precioBase;
        this.stock = stock;
        
    }
    
    //3 -> CONSTRUCTOR A ELECCION

    public Producto(String codigo, String nombre, double precioBase) {
        this.codigo = codigo;
        this.nombre= nombre;
        this.precioBase = precioBase;
    }
    
    
    public abstract double calcularPrecioFinal();
    public abstract String getTipoProducto();
    
    public void actualizarStock(int delta){
        this.stock += delta;
        if(this.stock <= 0){
            this.stock =0;
            this.estado = EstadoProducto.AGOTADO;
        } else if (this.estado == EstadoProducto.DISPONIBLE){
            this.estado = EstadoProducto.DISPONIBLE;
        }
        
    }
    
    public void incrementarPrecio(double porcentaje){
        this.precioBase += this.precioBase * (porcentaje/100.0);
    }
    
    public void cambiarEstado(EstadoProducto nuevoEstado){
        this.estado = nuevoEstado;
    }
    
    
    public String getCodigo(){
    return codigo;
    }
    
    public String getNombre(){
        return nombre;
    }
    
    public double getPrecioBase(){
        return precioBase;
    }
    
    public int getStock(){
        return stock;
    }
    
    public EstadoProducto getEstado(){
        return estado;
    }
    
    public void setPrecioBase(double precioBase){
        this.precioBase = precioBase;
    }

    @Override
    
    public int compareTo(Producto otro){
        return this.codigo.compareToIgnoreCase(otro.codigo);
    }

   

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Producto)) return false;
        Producto producto = (Producto) o;
        return Objects.equals(codigo, producto.codigo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigo);
    }


    void setStock(int nuevoStock) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
    
    @Override
    public String toString() {
        return String.format("[%s] %s | Base: $%.2f | Final: $%.2f | Stock: %d | Estado: %s",
            codigo, nombre, precioBase, calcularPrecioFinal(), stock, estado);
}

}
