package ejemplo.bases.de.datos;

import ejemplo.bases.de.datos.Model.Cliente;
import ejemplo.bases.de.datos.Repository.ClienteRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class BasesDeDatosApplication {

    private static final Logger logger = LoggerFactory.getLogger(BasesDeDatosApplication.class);

	public static void main(String[] args) {
		SpringApplication.run(BasesDeDatosApplication.class, args);
	}

    @Bean
    public CommandLineRunner demo(ClienteRepository repositorio) {
        return (args) -> {
            // save a few customers
            repositorio.save(new Cliente("Jack", "Bauer"));
            repositorio.save(new Cliente("Chloe", "O'Brian"));
            repositorio.save(new Cliente("Kim", "Bauer"));
            repositorio.save(new Cliente("David", "Palmer"));
            repositorio.save(new Cliente("Michelle", "Dessler"));

            // fetch all customers
            logger.info("Encontrar todos loos cliente con findAll():");
            logger.info("-------------------------------");
            repositorio.findAll().forEach(cliente -> {
                logger.info(cliente.toString());
            });
            logger.info("");

            // fetch an individual customer by ID
            Cliente customer = repositorio.findById(1L).orElse(null);
            logger.info("Cliente encontrardo al buscar con findById(1L):");
            logger.info("--------------------------------");
            logger.info(customer.toString());
            logger.info("");

            // fetch customers by last name
            logger.info("Cliente encontrado con findByLastApellidos('Bauer'):");
            logger.info("--------------------------------------------");
            repositorio.findByApellidos("Bauer").forEach(bauer -> {
                logger.info(bauer.toString());
            });
            logger.info("");
        };
    }

}
