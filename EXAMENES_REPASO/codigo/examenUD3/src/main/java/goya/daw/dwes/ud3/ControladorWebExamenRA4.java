package goya.daw.dwes.ud3;


import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class ControladorWebExamenRA4 {
	static final String[] PREGUNTAS = {"2^8","5%3","5/2","5/2.0","5.0/0"};
	static final String[][] RESPUESTAS = {
			{"Syntax error","256","16","0,25"},
			{"2","3","1","0"},
			{"2","3","2.5","2,5"},
			{"2.5","2.0","2","3.0"},
			{"Infinity","Exception","0","Syntax Error"}
			};
	
	static BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
	static final Map<String,String> USUARIOS_Y_HASHES = Map.of(
			"alumno1","$2a$10$nR7E7eQbxXYbi/g9gPPr3.zkbh3dgdyMFHrLpJ58G3VcoEnyi2wWS",
			"alumno2","$2a$10$IWn/W1pLUgHDxeKNIAuJqO5oS4adcN0fatFPudLst5yktYtyxpBzG",
			"alumno3","$2a$10$w1SvJkFeE00t44a9vC9g1.OTu8m0zO9UOBeC94hI1HlrtuP5J9GQK",
			"alumno4","$2a$10$wUrSYhItqPup8j75V7b20O1EU/NcS3k9X4vwCWBCmb2ffvmjbcCW.",
			"alumno5","$2a$10$uqmjFIuDVuogWm5XvUXdGu3vHzefOmrnBCV9NXK.wURe5w.5Iu4xi",
			"alumno6","$2a$10$iyOvUqRWzjrqyWzVTJgWkO/YOSynBmGfgMtp1rgq1r.8KbAiKA/Si"    
			);
	
	@GetMapping
	public String inicio() {
		return "inicio";
	}
	
	@GetMapping("/pregunta{id}")
	public String preguntaN(@PathVariable(name="id") Integer id, Model modelo) {
		modelo.addAttribute("numPregunta",id);
		// Le pasa a la plantilla la pregunta de número id-1 
		// y las respuestas a esa pregunta desordenadas
		modelo.addAttribute("pregunta",PREGUNTAS[id-1]);
		List<String> respuestasDesordenadas =  new ArrayList(Arrays.asList(RESPUESTAS[id-1]));
		Collections.shuffle(respuestasDesordenadas);
		modelo.addAttribute("respuestas",respuestasDesordenadas);
		return "preguntaN";
	}
	
	@PostMapping("/pregunta{id}")
	public String procesaPreguntaN(@PathVariable(name="id") Integer id, 
			@RequestParam(name="respuesta") String respuesta,
			Model modelo) 
	{
		// Verifica si la respuesta es correcta
		// (la primera en la lista de arriba, posición 0 para cada array de respuestas):
		if (respuesta.equals(RESPUESTAS[id-1][0])) {
			modelo.addAttribute("mensaje","Acertada. Respuesta correcta. Enhorabuena");
		}
		else {
			modelo.addAttribute("mensaje","La respuesta no es correcta.");
		}
		
		modelo.addAttribute("numPregunta",id);
		// Le paso a la plantilla la respuesta recibida como "enviada" para recordarla en el option
		modelo.addAttribute("enviada",respuesta);
		
		// Le pasa a la plantilla la pregunta de número id-1 
		// y las respuestas a esa pregunta desordenadas
		modelo.addAttribute("pregunta",PREGUNTAS[id-1]);
		List<String> respuestasDesordenadas =  new ArrayList(Arrays.asList(RESPUESTAS[id-1]));
		Collections.shuffle(respuestasDesordenadas);
		modelo.addAttribute("respuestas",respuestasDesordenadas);
		return "preguntaN";
	}

}
