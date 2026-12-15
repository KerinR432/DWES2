package goya.daw2.pruebas_plantillas.entity;

public class Datos {
    private String nombre;
    private String aficcion;
    private String signo;
    private Integer numEtapa;


    public Datos() {
    }

    public Datos (Integer numEtapa) {
        this.numEtapa = numEtapa;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getAficciones() {
        return aficcion;
    }

    public void setAficciones(String aficcion) {
        this.aficcion = aficcion;
    }

    public String getSigno() {
        return signo;
    }

    public void setSigno(String signo) {
        this.signo = signo;
    }

    public Integer getNumEtapa() {
        return numEtapa;
    }

    public void setNumEtapa(Integer numEtapa) {
        this.numEtapa = numEtapa;
    }

    @Override
    public String toString() {
        final StringBuilder sb = new StringBuilder("Datos{");
        sb.append("nombre='").append(nombre).append('\'');
        sb.append(", aficciones='").append(aficcion).append('\'');
        sb.append(", signo=").append(signo);
        sb.append(", numEtapa=").append(numEtapa);
        sb.append('}');
        return sb.toString();
    }
}
