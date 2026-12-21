package Ruvik.bases_de_datos.repository;

import Ruvik.bases_de_datos.entity.Producto;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface ProductoRepository extends CrudRepository<Producto, Long> {
    List<Producto> findAll();
}
