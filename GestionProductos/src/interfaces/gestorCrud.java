
package interfaces;

import excepciones.ProductoDuplicadoException;
import excepciones.ProductoNoEncontradoException;
import java.util.List;

/**
 *
 * @author kary_
 * @param <T>
 */
public interface gestorCrud<T> {
    void agregar(T entidad) throws ProductoDuplicadoException;
    T buscarPorCodigo(String codigo) throws ProductoNoEncontradoException;
    List<T> listarTodos();
    
    void actualizar(T entidad) throws ProductoNoEncontradoException;
    void eliminar(String codigo) throws ProductoNoEncontradoException;
}
