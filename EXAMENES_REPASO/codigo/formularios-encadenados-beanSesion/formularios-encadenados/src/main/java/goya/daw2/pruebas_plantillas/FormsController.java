package goya.daw2.pruebas_plantillas;

import java.util.ArrayList;

import goya.daw2.pruebas_plantillas.Component.DatosSesion;
import goya.daw2.pruebas_plantillas.Entity.Datos;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;

@Controller
public class FormsController {

	static final String[] SIGNOS = { "", "Aries", "Tauro", "Géminis", "Cáncer", "Leo", "Virgo", "Libra", "Escorpio",
			"Sagitario", "Capricornio", "Acuario", "Piscis" };
	static final String[] AFICCIONES = { "Deportes", "Juerga", "Lectura", "Relaciones sociales" };

	private final DatosSesion datosSesion;

	public FormsController(DatosSesion datosSesion) {
		this.datosSesion = datosSesion;
	}

	@PostMapping("/")
	String procesaEtapaX(Datos datos, Model modelo) {

		datos.setNumEtapa(datosSesion.getNumEtapa());

		if (datos.getNumEtapa() == null)
			return "etapa1";
		if (datos.getNombre() != null) {
			datosSesion.setNombre(datos.getNombre());
		}

		modelo.addAttribute("signos", SIGNOS);
		modelo.addAttribute("aficciones", AFICCIONES);

		if (datos.getSigno() != null) {
			datosSesion.setSigno(datos.getSigno());
		}

		datosSesion.setAficciones(datos.getAficciones());

		String errores = "";

		if (datos.getNumEtapa() == 1 && (datos.getNombre() == null || datos.getNombre().isBlank())) {
			errores = "Debes poner un nombre no vacío";
		} else if (datos.getNumEtapa() == 1 && (datos.getNombre().length() < 3 || datos.getNombre().length() > 10)) {
			errores = "La longitud del nombre debe estar entre 3 y 10";
		}

		if (datos.getNumEtapa() == 2 && (datos.getSigno() == null || datos.getSigno().equals("0"))) {
			errores = "Debes seleccionar un signo";
		}

		if (datos.getNumEtapa() == 3 && (datos.getAficciones() == null || datos.getAficciones().isEmpty())) {
			errores = "Debes elegir al menos una aficción, no seas soso/a";
		}

		if (!errores.isBlank()) {
			modelo.addAttribute("errores", errores);
			modelo.addAttribute("numEtapa", datos.getNumEtapa());
			modelo.addAttribute("datos", datosSesion);
			return "etapa" + datos.getNumEtapa();
		}


		datosSesion.setNumEtapa(datosSesion.getNumEtapa() + 1);
		modelo.addAttribute("numEtapa", datosSesion.getNumEtapa());
		System.out.println("numEtapa: " + datosSesion.getNumEtapa());
		System.out.println("Nombre: " + datosSesion.getNombre());
		System.out.println("Signo: " + datosSesion.getSigno());
		System.out.println("Las aficiones: " + datosSesion.getAficciones());

		if (datosSesion.getNumEtapa() == 4) {
			ArrayList<String> respuestas = new ArrayList<String>();
			respuestas.add(datosSesion.getNombre());
			respuestas.add(SIGNOS[datosSesion.getNumEtapa()]);
			respuestas.add(String.valueOf(datosSesion.getAficciones()));
			System.out.println(datosSesion);
			modelo.addAttribute("respuestas", respuestas);
		}

		return "etapa" + datosSesion.getNumEtapa();
	}

	@GetMapping("/")
	String getEtapa0(Model modelo) {
		datosSesion.setNumEtapa(1);
		datosSesion.setNombre(null);
		datosSesion.setSigno(null);
		datosSesion.getAficciones().clear();
		modelo.addAttribute("datos", datosSesion);
		System.out.println("datosSesion: " + datosSesion.getNumEtapa());
		return "etapa1";
	}

}
