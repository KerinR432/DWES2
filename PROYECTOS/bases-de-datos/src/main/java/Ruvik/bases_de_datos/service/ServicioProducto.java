package Ruvik.bases_de_datos.service;

import Ruvik.bases_de_datos.entity.Producto;
import Ruvik.bases_de_datos.repository.ProductoRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class ServicioProducto {
    static ProductoRepository repository;

    public ServicioProducto(ProductoRepository repository) {
        ServicioProducto.repository = repository;
    }


    //EMPRIMIR UNO
    public Producto buscarPorId(Long id) {
        return repository.findById(id).orElse(null);
    }

    // GUARDAR INFORMACIÓN
    public void guardarProducto(Producto producto) {
        producto.setFechaActualizacion(Instant.now());
        repository.save(producto);
    }

    // LISTAR TODO
    public List<Producto> mostrarTodosLosProductos() {
        return repository.findAll();
    }
}

