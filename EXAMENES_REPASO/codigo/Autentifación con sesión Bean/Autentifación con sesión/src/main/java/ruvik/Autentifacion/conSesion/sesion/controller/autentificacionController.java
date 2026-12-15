package ruvik.Autentifacion.conSesion.sesion.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import ruvik.Autentifacion.conSesion.sesion.component.UsuarioSesion;
import ruvik.Autentifacion.conSesion.sesion.entity.Usuario;

import java.util.HashMap;
import java.util.Map;

@Controller
public class autentificacionController {

    static Map<String, String> UsuarioMapa = new HashMap<>();
    private final UsuarioSesion usuarioSesion;
    public autentificacionController(UsuarioSesion UsuarioSesion) {
        UsuarioMapa.put("admin", "admin");
        UsuarioMapa.put("user", "user");
        this.usuarioSesion = UsuarioSesion;
    }

    @GetMapping("/")
    public String paginaPrincipal() {
        if(usuarioSesion.getNombre() == null && usuarioSesion.getPassword() == null) {
            return "redirect:/login";
        }
        return "index";
    }

    @GetMapping("/pagina1")
    public String pagina1(){
        if(usuarioSesion.getNombre() == null && usuarioSesion.getPassword() == null) {
            return "redirect:/login";
        }
        return "pagina1";
    }
    @GetMapping("/pagina2")
    public String pagina2(){
        if(usuarioSesion.getNombre() == null && usuarioSesion.getPassword() == null) {
            return "redirect:/login";
        }
        return "pagina2";
    }

    @GetMapping("/login")
    public String login(Usuario usuario, Model modelo){
        modelo.addAttribute("usuario", usuario);
        return "login";
    }

    @PostMapping("/login")
    public String login(Usuario usuario) {
        String pass = usuario.getPassword();
        if(pass != null && pass.equals(UsuarioMapa.get(usuario.getNombre()))) {
            usuarioSesion.setNombre(usuario.getNombre());
            usuarioSesion.setPassword(usuario.getPassword());
            return "redirect:/";
        }
       return "login";
    }


}
