package ruvik.Autentifacion.conSesion.sesion.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import ruvik.Autentifacion.conSesion.sesion.entity.Usuario;

import java.util.HashMap;
import java.util.Map;

@Controller
@SessionAttributes("usuarioAutenticado")
public class autentificacionController {

    static Map<String, String> Usuario = new HashMap<>();

    public autentificacionController() {
        Usuario.put("admin", "admin");
        Usuario.put("user", "user");
    }

    @GetMapping("/")
    public String paginaPrincipal(@SessionAttribute(value = "usuarioAutenticado", required = false) Usuario usuario) {
        if(usuario == null) {
            return "redirect:/login";
        }
        return "index";
    }

    @GetMapping("/pagina1")
    public String pagina1(@SessionAttribute(value = "usuarioAutenticado", required = false) Usuario usuario){
        if(usuario == null) {
            return "redirect:/login";
        }

        return "pagina1";
    }
    @GetMapping("/pagina2")
    public String pagina2(@SessionAttribute(value = "usuarioAutenticado", required = false) Usuario usuario){
        if(usuario == null) {
            return "redirect:/login";
        }

        return "pagina2";
    }

    @GetMapping("/login")
    public String login(Model modelo){
        modelo.addAttribute("usuario", new Usuario());
        return "login";
    }

    @PostMapping("/login")
    public String login(@ModelAttribute("usuario") Usuario usuario, Model modelo) {
        String pass = Usuario.get(usuario.getNombre());
        if(pass != null && pass.equals(usuario.getPassword())) {
            modelo.addAttribute("usuarioAutenticado", usuario);
            return "redirect:/";
        }
       return "login";
    }


}
