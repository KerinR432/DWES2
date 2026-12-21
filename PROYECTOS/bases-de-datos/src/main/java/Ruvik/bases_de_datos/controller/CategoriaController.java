package Ruvik.bases_de_datos.controller;

import Ruvik.bases_de_datos.entity.Categoria;
import Ruvik.bases_de_datos.service.ServicioCategoria;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categoria")
public class CategoriaController {

    static ServicioCategoria servicioCategoria;

    public CategoriaController(ServicioCategoria servicioCategoria) {
        CategoriaController.servicioCategoria = servicioCategoria;
    }

    //mostrar por producto
    @GetMapping("/{id}")
    public ResponseEntity<Categoria> mostrarCategoriaPorId(@PathVariable Long id) {
        return ResponseEntity.ok(servicioCategoria.mostrarPorId(id));
    }


    //mostrarTodo
    @GetMapping()
    public ResponseEntity<List<Categoria>> mostrarCategorias() {
        return ResponseEntity.ok(servicioCategoria.mostrarTodasLasCategorias());
    }

    //Guardar datos
    @PostMapping("/guardar")
    public ResponseEntity<?> guardarUnDato(@RequestBody Categoria categoria){
        servicioCategoria.guardarCategoria(categoria);
        System.out.println(categoria.toString());
        return ResponseEntity.ok(categoria);
    }
}
