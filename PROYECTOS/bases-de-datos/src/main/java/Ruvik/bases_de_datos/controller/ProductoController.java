package Ruvik.bases_de_datos.controller;

import Ruvik.bases_de_datos.entity.Producto;
import Ruvik.bases_de_datos.repository.ProductoRepository;
import Ruvik.bases_de_datos.service.ServicioProducto;
import org.springframework.data.repository.cdi.Eager;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/producto")
public class ProductoController {

    private final ServicioProducto servicioProducto;
    private final ProductoRepository productoRepository;

    public ProductoController(ServicioProducto servicioProducto,
                              ProductoRepository productoRepository) {
        this.servicioProducto = servicioProducto;
        this.productoRepository = productoRepository;
    }

    //mostrar por producto
    @GetMapping("/{id}")
    public ResponseEntity<Producto> mostrarProductoPorId(@PathVariable Long id) {
        return ResponseEntity.ok(servicioProducto.buscarPorId(id));
    }


    //mostrarTodo
    @GetMapping()
    public ResponseEntity<List<Producto>> mostrarProductos(){
        return ResponseEntity.ok(servicioProducto.mostrarTodosLosProductos());
    }


    @GetMapping("/{id}/listar-por-categoria")
    public ResponseEntity<List<Producto>> mostrarProductosPorCategoria(
            @PathVariable Long id
    ){
        return ResponseEntity.ok(servicioProducto.listarProductoPorCategoria(id));
    }

    //Guardar datos
    @PostMapping("/guardar")
    public ResponseEntity<?> guardarUnDato(@RequestBody Producto producto){
        Producto guardado = servicioProducto.guardarProducto(producto);
        return ResponseEntity.status(HttpStatus.CREATED).body(guardado);
    }

    // MODIFICACIONES

    @PatchMapping("/{id}/precio")
    public ResponseEntity<Producto> modificarPrecio(
            @PathVariable Long id,
            @RequestBody Producto producto
    ) {
        return ResponseEntity.ok(servicioProducto.cambiarPrecio(id,producto.getPrecio()));
    }

    @PatchMapping("/{id}/stock")
    public ResponseEntity<Producto> modificarStock(
            @PathVariable Long id,
            @RequestBody Producto producto
    ) {
        return ResponseEntity.ok(servicioProducto.cambiarStock(id,producto.getStock()));
    }


    // QUERYS PERSONALIZADAS
    @GetMapping("/precio-mas-bajos")
    public ResponseEntity<List<Producto>> mostrarProductoMasBarato() {
        return ResponseEntity.ok(productoRepository.mostrarTodosLosProductosMasBaratos());
    }



}
