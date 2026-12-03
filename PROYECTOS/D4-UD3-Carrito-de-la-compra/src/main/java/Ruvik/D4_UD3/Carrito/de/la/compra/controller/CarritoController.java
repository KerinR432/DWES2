package Ruvik.D4_UD3.Carrito.de.la.compra.controller;

import Ruvik.D4_UD3.Carrito.de.la.compra.model.Producto;
import Ruvik.D4_UD3.Carrito.de.la.compra.repository.RepositorioStock;
import Ruvik.D4_UD3.Carrito.de.la.compra.repository.RepositorioStockEnTxt;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttributes;

import java.util.List;
import java.util.Map;

@Controller
@SessionAttributes
public class CarritoController {
    static RepositorioStock repositorioStock;

    public CarritoController() {
        this.repositorioStock = new RepositorioStock();
    }

    @GetMapping("/tienda")
    public String mostrarTienda(Model model) {
        System.out.println(repositorioStock.getAll());
        if (repositorioStock.getAll().isEmpty()) {
            inicializarRepositorioStock();
        }
        model.addAttribute("producto", repositorioStock.getAll());
        return "tienda";
    }

    @PostMapping("/tienda")
    public String procesarTienda(@RequestParam Map<String, String> parametros,
                                 Model modelo) {
        parametros.forEach((clave,valor) -> {
            if(clave.startsWith("cantidad_")) {
                String nombre = clave.substring("cantidad_".length());
                int cantidad = (valor == null || valor.isBlank()) ? 0 : Integer.parseInt(valor);
                Integer stockActual = repositorioStock.getOne(nombre);
                if(stockActual != null) {
                    int pedida = Math.max(cantidad,0);
                    int aDescontar = Math.min(pedida,stockActual);
                    repositorioStock.modify(nombre,stockActual-aDescontar);
                }
            }
        });
        modelo.addAttribute("producto", repositorioStock.getAll());
        return"tienda";
    }
    private void inicializarRepositorioStock() {
        repositorioStock.add("Hamburgesa de MOA", 100);
        repositorioStock.add("Bistec de Gúta", 50);
        repositorioStock.add("Carne de Bestia Espina", 41);
        repositorioStock.add("crustáceos de Balaho", 12);
        repositorioStock.save();
    }
}

