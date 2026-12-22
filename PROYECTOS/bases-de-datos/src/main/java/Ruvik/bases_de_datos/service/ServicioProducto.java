package Ruvik.bases_de_datos.service;

import Ruvik.bases_de_datos.entity.Producto;
import Ruvik.bases_de_datos.exceptions.ProductoNotFoundException;
import Ruvik.bases_de_datos.repository.CategoriaRepository;
import Ruvik.bases_de_datos.repository.ProductoRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Service
public class ServicioProducto {
    private final ProductoRepository repository;
    private final CategoriaRepository categoriaRepository;

    public ServicioProducto(ProductoRepository repository, CategoriaRepository categoriaRepository) {
        this.repository = repository;
        this.categoriaRepository = categoriaRepository;
    }


    //EMPRIMIR UNO
    public Producto buscarPorId(Long id) {
        return repository.findById(id).orElse(null);
    }

    // GUARDAR INFORMACIÓN
    public Producto guardarProducto(Producto producto) {
        producto.setFechaActualizacion(Instant.now());
        return repository.save(producto);
    }

    // LISTAR TODO

    public List<Producto> mostrarTodosLosProductos() {
        return repository.findAll();
    }

    // MODIFICAR PRECIO
    @Transactional
    public Producto cambiarPrecio(Long idProducto, BigDecimal precio) {
        if (precio == null || precio.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El precio no puede ser negativo");
        }
        Producto producto = repository.findById(idProducto).orElseThrow(() -> new ProductoNotFoundException(idProducto));
        producto.setFechaActualizacion(Instant.now());
        producto.setPrecio(precio);

        return producto;
    }

    // MODIFICAR STOCK
    @Transactional
    public Producto cambiarStock(Long idProducto, Integer stock) {
        if (stock == null || stock < 0) {
            throw new IllegalArgumentException("El stock no puede ser negativo");
        }
        Producto producto = repository.findById(idProducto).orElseThrow(() -> new ProductoNotFoundException(idProducto));
        producto.setFechaActualizacion(Instant.now());
        producto.setStock(stock);

        return producto;
    }


    // LISTAR LOS PRODUCTOS DE UNA CATEGORIA

    public List<Producto> listarProductoPorCategoria(Long idCategoria) {
        if(!categoriaRepository.existsById(idCategoria)) {
            throw new IllegalArgumentException("El categoria no existe");
        }

        return repository.findByCategoriaId(idCategoria);
    }

    // QUERYS PERSONALIZADAS

    public List<Producto> listarPorProductoMasBajo(){
        return repository.mostrarTodosLosProductosMasBaratos();
    }
}
