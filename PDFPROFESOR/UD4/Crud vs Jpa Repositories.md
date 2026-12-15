Al hilo de este tema comento un breve artículo de baeldung en el que aclaran las diferencias entre CrudRepository y JpaRepository además de algún otro detalle. Algunas ideas extraídas del texto son:

-Cualquier repositorio de Spring hereda de la interfaz 'Repository'.

-JpaRepository hereda de PagingAndSortingRepository y esta a su vez de CrudRepository por lo que podemos extraer como conclusión qué JPARepository tiene más funcionalidades e implementa todo el API ya que hereda de las otras dos. Si no necesitasemos toda esas funciones como digo, podría bastarnos con CrudRepository.

-CRUD: aunque pueda ser más simple, nos provee con todas las consultas básicas para una aplicación: 'save()', 'findOne()', 'findAll()', 'count()', 'delete()', 'exists()'...

-JPA: además de tener todos los métodos de las otras dos, nos ofrece entre otros métodos:

save(): para almacenar una lista de varios elementos

deleteInBatch(): para borrar varios

findAll(): para encontrar las entidades correspondientes pero con una condición
https://www.baeldung.com/spring-data-repositories