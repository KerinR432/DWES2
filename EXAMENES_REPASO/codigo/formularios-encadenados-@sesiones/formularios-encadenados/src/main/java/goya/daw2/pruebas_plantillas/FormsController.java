package goya.daw2.pruebas_plantillas;

import java.util.ArrayList;

import goya.daw2.pruebas_plantillas.entity.Datos;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;

@Controller
@SessionAttributes("datos")
public class FormsController {

	static final String[] SIGNOS = { "", "Aries", "Tauro", "Géminis", "Cáncer", "Leo", "Virgo", "Libra", "Escorpio",
			"Sagitario", "Capricornio", "Acuario", "Piscis" };
	static final String[] AFICCIONES = { "Deportes", "Juerga", "Lectura", "Relaciones sociales" };

	@PostMapping("/")
	String procesaEtapaX(Datos datos,Model modelo) {

		System.out.println(datos.getNumEtapa());

		if (datos.getNumEtapa() == null) {
			System.out.println("falla, no entro");
			return "etapa1";
		}
		if (datos.getNombre() != null) {
			modelo.addAttribute("nombre", datos.getNombre());
			System.out.println(datos.getNombre());
		}

		modelo.addAttribute("signos", SIGNOS);
		modelo.addAttribute("aficciones", AFICCIONES);

		if (datos.getSigno() != null) {
			modelo.addAttribute("signo", datos.getSigno());
		}

		String errores = "";

		if (datos.getNumEtapa() == 1 && (datos.getNombre() == null || datos.getNombre().isBlank())) {
			errores = "Debes poner un nombre no vacío";
		} else if (datos.getNumEtapa() == 1 && (datos.getNombre().length() < 3 || datos.getNombre().length() > 10)) {
			errores = "La longitud del nombre debe estar entre 3 y 10";
		}

		if (datos.getNumEtapa() == 2 && (datos.getSigno() == null || datos.getSigno().equals("0"))) {
			errores = "Debes seleccionar un signo";
		}

		if (datos.getNumEtapa() == 3 && (datos.getAficciones() == null || datos.getAficciones().isBlank())) {
			errores = "Debes elegir al menos una aficción, no seas soso/a";
		}

		if (!errores.isBlank()) {
			modelo.addAttribute("errores", errores);
			modelo.addAttribute("numEtapa", datos.getNumEtapa());
			return "etapa" + datos.getNumEtapa();
		}

		datos.setNumEtapa(datos.getNumEtapa() + 1);

		modelo.addAttribute("numEtapa", datos.getNumEtapa());

		if (datos.getNumEtapa() == 4) {
			ArrayList<String> respuestas = new ArrayList<String>();
			respuestas.add(datos.getNombre());
			respuestas.add(SIGNOS[Integer.parseInt(datos.getSigno())]);
			respuestas.add(datos.getAficciones());
			modelo.addAttribute("respuestas", respuestas);
		}

		System.out.println(datos.toString());

		return "etapa" + datos.getNumEtapa();
	}

	@GetMapping("/")
	String getEtapa0(Datos datos, Model model) {
		model.addAttribute("datos", datos);
		datos.setNumEtapa(1);
		return "etapa1";
	}

}
