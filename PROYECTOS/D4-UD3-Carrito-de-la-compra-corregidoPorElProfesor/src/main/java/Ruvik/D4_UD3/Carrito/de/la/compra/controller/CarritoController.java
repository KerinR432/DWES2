package Ruvik.D4_UD3.Carrito.de.la.compra.controller;

import Ruvik.D4_UD3.Carrito.de.la.compra.repository.RepositorioStockEnTxt;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttributes;

import java.util.HashMap;
import java.util.Map;

@Controller
@SessionAttributes
public class CarritoController {
    RepositorioStockEnTxt repoStock = new RepositorioStockEnTxt();
    final static Integer STOCK_INICIAL = 10;
    private static final Map<String,Integer> PELIS_Y_PRECIOS =
            Map.of("Matrix",4,
            "Beny and June",3,
            "Fast and Furious",10,
            "Mad max",4);

    public CarritoController() {
        repoStock = new RepositorioStockEnTxt();
        if (repoStock.getAll().isEmpty()) {
            for (Map.Entry<String,Integer> par : PELIS_Y_PRECIOS.entrySet()) {
                repoStock.add(par.getKey(),STOCK_INICIAL);
            }
        }
        repoStock.save();
    }

    @GetMapping
    public String tienda(Model modelo, HttpSession session) {
        Map<String,Integer> carrito = (Map<String, Integer>) session.getAttribute("carrito");

        if(carrito==null){
            carrito = new HashMap<String,Integer>();
            session.setAttribute("carrito",carrito);
        }
        modelo.addAttribute("carrito",carrito);
        modelo.addAttribute("productos",PELIS_Y_PRECIOS.keySet());
        return "tienda";
    }

    @PostMapping
    public String procesarCarrito(Model modelo,
                                  @RequestParam Map<String,String> request,
                                  HttpSession session)
    {
        Map<String,Integer> carrito = (Map<String, Integer>) session.getAttribute("carrito");

        if(carrito==null){
            carrito = new HashMap<String,Integer>();
        }

        for(String param : request.keySet()) {
            if (!param.equals("submit")) {
                carrito.put(param, Integer.parseInt(request.get(param)));
            }
            System.out.println(param + " : " + request.get(param));
        }
        session.setAttribute("carrito",carrito);
        modelo.addAttribute("carrito",carrito);
        modelo.addAttribute("productos",PELIS_Y_PRECIOS.keySet());
        return "tienda";
    }

    @PostMapping("/compra")
    public String procesarCompra(Model modelo, @RequestParam Map<String,String> request) {
        Map<String,Integer> carrito = new HashMap<String,Integer>();
        for(String param : request.keySet()) {
            if (!param.equals("compra")) {
                int stock = repoStock.getOne(param);
                repoStock.modify(param,stock - Integer.parseInt(request.get(param)));
                carrito.put(param, Integer.parseInt(request.get(param)));
            }
            System.out.println(param + " : " + request.get(param));
        }
        modelo.addAttribute("carrito",carrito);
        modelo.addAttribute("productos",PELIS_Y_PRECIOS.keySet());
        return "lista-de-la-compra";
    }
}

