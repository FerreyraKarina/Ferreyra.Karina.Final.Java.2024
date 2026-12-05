package servicio;


import enums.EstadoProducto;
import excepciones.ProductoDuplicadoException;
import excepciones.ProductoNoEncontradoException;
import interfaces.gestorCrud;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import modelo.Producto;


public class GestorProductos implements gestorCrud<Producto>, Iterable<Producto>{

   
    private List<Producto> productos;
        
        
    public GestorProductos(){
        this.productos = new ArrayList<>();
        }
    
    
    


    @Override
    public void agregar(Producto entidad) throws ProductoDuplicadoException {
        if(entidad == null){
            throw new IllegalArgumentException("El producto no puede ser nulo");
        }
        if(existeCodigo(entidad.getCodigo())){
            throw new ProductoDuplicadoException("Ya existe un producto con el codigo: "+ entidad.getCodigo());
        }
        productos.add(entidad);
    }

    private boolean existeCodigo(String codigo){
        for(Producto p: productos){
            if(p.getCodigo().equalsIgnoreCase(codigo)){
                return true;
            }
        }
        return false;
    }
    
    
    
    
   




    @Override
    public Producto buscarPorCodigo(String codigo) throws ProductoNoEncontradoException {
        for(Producto p: productos){
            if(p.getCodigo().equalsIgnoreCase(codigo)){
                return p;
            }
        }
        throw new ProductoNoEncontradoException("No se encontro producto con codigo: " + codigo);
    }

    @Override
    public List<Producto> listarTodos() {
        return new ArrayList<>(productos);
    }
    
     @Override
    public void actualizar(Producto entidad) throws ProductoNoEncontradoException {
        for(int i = 0; i < productos.size(); i++){
            if(productos.get(i).getCodigo().equalsIgnoreCase(entidad.getCodigo())){
                productos.set(i, entidad);
                return;
            }
        }
        
        throw new ProductoNoEncontradoException("No se pudo actualizar.Codigo ineistente: "+ entidad.getCodigo());
    }
    
    
    @Override
    public void eliminar(String codigo) throws ProductoNoEncontradoException {
        Producto encontrado = buscarPorCodigo(codigo);
        productos.remove(encontrado);
    }

    public void reemplazarLista(List<Producto> nuevaLista){
        this.productos = new ArrayList<>(nuevaLista);
    }
    
        @Override
    public Iterator<Producto> iterator() {
        return new IteradorProductos();
    }
    
    
    private class IteradorProductos implements Iterator<Producto>{
        private int indiceActual = 0;

        @Override
        public boolean hasNext() {
            return indiceActual < productos.size();
        }

        @Override
        public Producto next() {
            if(!hasNext()){
                throw new NoSuchElementException("No hay mas productos para iterar");
            }
            return productos.get(indiceActual++);
        }
    }
    
    
    //ordenamiento y filtrado
    
    public List<Producto> ordenarNatural(){
        List<Producto> copia = new ArrayList<>(productos);
        Collections.sort(copia); // usa comparable de producto
        return copia;
    }
    
    public List<Producto> ordenarPorCriterio(Comparator<Producto> comparador){
        List<Producto> copia = new ArrayList<>(productos);
        copia.sort(comparador);
        return copia;
        
    }
    
    ///interfaces funcionales
    
    public void aplicarModificacionMasiva(Consumer<Producto> accion){
        for(Producto p : productos){
            accion.accept(p);
        }
    }
    
    
    public double calcularTotalInventario(Function<Producto,Double> extractorValor){
        double total = 0;
        for(Producto p: productos){
            total += extractorValor.apply(p);
        }
        return total;
    }
    
    //wildcards con limites superiores e inferiores
    //limite superior(? extends Producto): lee/filtra cualquier subclase de´producto
    public static List<Producto> filtrarProductos(List<? extends Producto> origen,
            Predicate<Producto> criterio){
        List<Producto> resultado = new ArrayList<>();
        for(Producto p : origen){
            if(criterio.test(p)){
                resultado.add(p);
                
            }
        }
        return resultado;
    }
    
    
    //limite inferior (? super Producto): agrega elementos a una coleccion
    //mas general (List<Producto>  o List<Object>)
    public void exportarHaciaLista(List<? super Producto> destino){
        destino.addAll(this.productos);
    }
    
    
    }
