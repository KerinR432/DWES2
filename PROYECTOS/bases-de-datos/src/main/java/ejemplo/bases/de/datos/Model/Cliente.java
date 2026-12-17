package ejemplo.bases.de.datos.Model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Cliente {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
    private String primerNombre;
    private String apellidos;

    protected Cliente() {}

    public Cliente(String primerNombre, String apellido) {
        this.primerNombre = primerNombre;
        this.apellidos = apellido;
    }

    @Override
    public String toString() {
        return String.format(
                "Cliente[id=%d, primeroNombre='%s', apellidos='%s']",
                id, primerNombre, apellidos);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getPrimerNombre() {
        return primerNombre;
    }

    public void setPrimerNombre(String primerNombre) {
        this.primerNombre = primerNombre;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }
}
