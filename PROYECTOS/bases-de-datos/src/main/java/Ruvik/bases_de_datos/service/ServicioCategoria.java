package Ruvik.bases_de_datos.service;

import Ruvik.bases_de_datos.entity.Categoria;
import Ruvik.bases_de_datos.entity.Producto;
import Ruvik.bases_de_datos.repository.CategoriaRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ServicioCategoria {

    static CategoriaRepository categoriaRepository;

    public ServicioCategoria(CategoriaRepository categoriaRepository) {
        this.categoriaRepository = categoriaRepository;
    }


    //MOSTRAR ID
    public Categoria mostrarPorId(Long id) {
        return categoriaRepository.findById(id).orElse(null);
    }

    //MOSTRAR TODOS

    public List<Categoria> mostrarTodasLasCategorias() {
        return categoriaRepository.findAll();
    }

    //GUARDAR CATEGORIA
    public void guardarCategoria(Categoria categoria) {
        categoriaRepository.save(categoria);
    }


}
