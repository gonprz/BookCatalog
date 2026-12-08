# Registro de aprendizaje del grupo

## Entrega 1 — Echo text

- Comportamiento que añadimos o contrato que evolucionamos: Cinco rutas de eco sobre `/books` que devuelven texto plano (`GET /books`, `GET /books/{id}`, `POST /books`, `PUT /books/{id}`, `DELETE /books/{id}`) con código 200 y `produces = text/plain`.
- Test y rojo observado: La semilla `BookCheckpoint01Test` ya venía implementada y en verde, no hubo rojo de comportamiento nuevo en esta entrega porque el esqueleto inicial ya resolvía el eco.
- Cambio mínimo y resultado verde: No fue necesario modificar código de producción; `./mvnw test` pasa con 6 tests (5 de la semilla + 1 de contexto).
- Refactorización: Ninguna.
- Decisiones sobre capas y contrato HTTP: Un único controlador `@RestController` (`BookController`) traduce directamente cada verbo HTTP a una cadena de eco; no hay capa de servicio ni DTO todavía (corresponde a entregas posteriores).
- Contribuciones, revisión y siguiente paso: Gonzalo Pérez ha verificado el esqueleto y la suite verde. Siguiente paso: activar la entrega 2 (JSON) con `java classroom/ActivarEntrega.java 2`.
