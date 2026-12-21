package Ruvik.bases_de_datos.controller;

import Ruvik.bases_de_datos.entity.Producto;
import Ruvik.bases_de_datos.service.ServicioProducto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/producto")
public class ProductoController {

    static ServicioProducto servicioProducto;

    public ProductoController(ServicioProducto servicioProducto){
        ProductoController.servicioProducto = servicioProducto;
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

    //Guardar datos
    @PostMapping("/guardar")
    public ResponseEntity<?> guardarUnDato(@RequestBody Producto producto){
        servicioProducto.guardarProducto(producto);
        System.out.println(producto.toString());
        return ResponseEntity.ok(producto);
    }


}
