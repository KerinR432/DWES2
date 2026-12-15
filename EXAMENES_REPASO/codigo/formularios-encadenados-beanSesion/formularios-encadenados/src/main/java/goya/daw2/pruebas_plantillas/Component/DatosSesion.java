package goya.daw2.pruebas_plantillas.Component;

import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Component
@SessionScope
public class DatosSesion implements Serializable {
    private String nombre;
    private Integer signo;
    private List<String> aficciones = new ArrayList<>();
    private Integer numEtapa;

    public DatosSesion() {
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Integer getSigno() {
        return signo;
    }

    public void setSigno(Integer signo) {
        this.signo = signo;
    }

    public List<String> getAficciones() {
        return aficciones;
    }

    public void setAficciones(List<String> aficciones) {
        this.aficciones = aficciones;
    }

    public Integer getNumEtapa() {
        return numEtapa;
    }

    public void setNumEtapa(Integer numEtapa) {
        this.numEtapa = numEtapa;
    }
}
