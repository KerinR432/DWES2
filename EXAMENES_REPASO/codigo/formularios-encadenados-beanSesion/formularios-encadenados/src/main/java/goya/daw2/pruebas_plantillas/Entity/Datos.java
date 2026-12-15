package goya.daw2.pruebas_plantillas.Entity;

import java.util.ArrayList;
import java.util.List;

public class Datos {
    private String nombre;
    private Integer numEtapa;
    private Integer signo;
    private List<String> aficciones = new ArrayList<>();

    public Datos() {
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Integer getNumEtapa() {
        return numEtapa;
    }

    public void setNumEtapa(Integer numEtapa) {
        this.numEtapa = numEtapa;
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

    @Override
    public String toString() {
        final StringBuilder sb = new StringBuilder("Datos{");
        sb.append("nombre='").append(nombre).append('\'');
        sb.append(", numEtapa=").append(numEtapa);
        sb.append(", signo=").append(signo);
        sb.append(", aficciones=").append(aficciones);
        sb.append('}');
        return sb.toString();
    }
}
