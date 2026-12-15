package ruvik.Autentifacion.conSesion.sesion.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.HashMap;
import java.util.Map;

@Controller
public class autentificacionController {

    static Map<String, String> Usuario = new HashMap<>();

    public autentificacionController() {
        Usuario.put("admin", "admin");
        Usuario.put("user", "user");
    }

    @GetMapping("/")
    public String paginaPrincipal(HttpSession sesion, Model model) {
        if(sesion.getAttribute("usuario") == null) {
            return "redirect:/login";
        }
        return "index";
    }

    @GetMapping("/pagina1")
    public String pagina1(HttpSession sesion){

        if(sesion.getAttribute("usuario") == null) {
            return "redirect:/login";
        }

        return "pagina1";
    }
    @GetMapping("/pagina2")
    public String pagina2(HttpSession sesion){
        if(sesion.getAttribute("usuario") == null) {
            return "redirect:/login";
        }

        return "pagina2";
    }

    @GetMapping("/login")
    public String login(){
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String nombre, @RequestParam String password, HttpSession sesion, Model model) {
        System.out.println("Esto lo trae desde el formulario: " + nombre);
        System.out.println("Esto lo trae desde el formulario: " + password);
        for(Map.Entry<String, String> item : Usuario.entrySet()) {
           if(nombre.equals(item.getKey()) &&  password.equals(item.getValue())) {
               sesion.setAttribute("usuario", item.getKey());
               return "redirect:/";
           }
       }
       return "login";
    }


}
