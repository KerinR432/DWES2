package Ruvik.bases_de_datos.repository;

import Ruvik.bases_de_datos.entity.Producto;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface ProductoRepository extends CrudRepository<Producto, Long> {
    List<Producto> findAll();
    List<Producto> findByCategoriaId(Long idCategoria);

    @Query("SELECT p FROM Producto p ORDER BY p.precio ASC, p.id ASC")
    List<Producto> mostrarTodosLosProductosMasBaratos();
}