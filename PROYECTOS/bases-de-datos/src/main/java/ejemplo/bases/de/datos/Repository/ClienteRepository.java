package ejemplo.bases.de.datos.Repository;

import ejemplo.bases.de.datos.Model.Cliente;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface ClienteRepository extends CrudRepository<Cliente, Long> {
    List<Cliente> findByApellidos(String apellidos);
    //Cliente findById(long id);
}
