package goya.daw2.pruebas_plantillas;

import java.util.ArrayList;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Esta ocasión practicare con Sesiones una de las 3 que existe
 * sesiones normales
 * */

@Controller
public class FormsController {

	static final String[] SIGNOS = { "", "Aries", "Tauro", "Géminis", "Cáncer", "Leo", "Virgo", "Libra", "Escorpio",
			"Sagitario", "Capricornio", "Acuario", "Piscis" };
	static final String[] AFICCIONES = { "Deportes", "Juerga", "Lectura", "Relaciones sociales" };

	@PostMapping("/")
	String procesaEtapaX(@RequestParam(name = "aficciones", required = false) String aficciones,
						 @RequestParam(name = "nombre", required = false) String nombre,
						 @RequestParam(name = "signo", required = false) String signo, Model modelo,
						 HttpSession sesiones) {

		Integer numEtapa = (Integer)  sesiones.getAttribute("numEtapa");
		System.out.println(sesiones.getAttribute("numEtapa"));
		if (numEtapa == null) {
			System.out.println("numEtapa invalido");
			return "etapa1";
		}
		if (nombre != null) {
			sesiones.setAttribute("nombre", nombre);
		}
		System.out.println("soy despues de comparar si numEtapa no es nulo " + sesiones.getAttribute("numEtapa"));
		System.out.println(sesiones.getAttribute("nombre"));
		modelo.addAttribute("signos", SIGNOS);
		modelo.addAttribute("aficciones", AFICCIONES);
		if (signo != null) {
			modelo.addAttribute("signo", signo);

			sesiones.setAttribute("signo", signo);
		}
		System.out.println(sesiones.getAttribute("signo"));

		sesiones.setAttribute("aficciones", aficciones);
		System.out.println(sesiones.getAttribute("aficciones"));

		String errores = "";

		if (numEtapa == 1 && (sesiones.getAttribute("nombre") == null || nombre.isBlank())) {
			errores = "Debes poner un nombre no vacío";
		} else if (numEtapa == 1 && (nombre.length() < 3 || nombre.length() > 10)) {
			errores = "La longitud del nombre debe estar entre 3 y 10";
		}

		if (numEtapa == 2 && (signo == null || signo.equals("0"))) {
			errores = "Debes seleccionar un signo";
		}

		if (numEtapa == 3 && (aficciones == null || aficciones.isBlank())) {
			errores = "Debes elegir al menos una aficción, no seas soso/a";
		}

		if (!errores.isBlank()) {
			modelo.addAttribute("errores", errores);
			modelo.addAttribute("numEtapa", numEtapa);
			return "etapa" + numEtapa;
		}

		numEtapa++;

		if (numEtapa == 4) {
			System.out.println(sesiones.getAttribute("numEtapa"));
			int indiceSigno = Integer.parseInt((String) sesiones.getAttribute("signo"));
			ArrayList<String> respuestas = new ArrayList<String>();
			respuestas.add((String) sesiones.getAttribute("nombre"));
			respuestas.add(SIGNOS[indiceSigno]);
			respuestas.add((String) sesiones.getAttribute("aficciones"));
			sesiones.setAttribute("respuestas",respuestas);
			System.out.println("soy la repuesta: " + sesiones.getAttribute("respuestas"));
			modelo.addAttribute("respuestas", respuestas);

		}



		sesiones.setAttribute("numEtapa", numEtapa);

		return "etapa" + numEtapa;
	}

	//AQUI MOSTRAMOS LA PRIMERA ETAPA, REALMENTE NO NECESIAS SESIONES
	@GetMapping("/")
	String getEtapa0(HttpSession sesiones) {
		sesiones.setAttribute("numEtapa", 1);
		return "etapa1";
	}

}
