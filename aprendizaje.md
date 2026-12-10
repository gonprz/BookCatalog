# Registro de aprendizaje del grupo

## Entrega 1 — Echo text

- Comportamiento que añadimos o contrato que evolucionamos: Cinco rutas de eco sobre `/books` que devuelven texto plano (`GET /books`, `GET /books/{id}`, `POST /books`, `PUT /books/{id}`, `DELETE /books/{id}`) con código 200 y `produces = text/plain`.
- Test y rojo observado: La semilla `BookCheckpoint01Test` ya venía implementada y en verde, no hubo rojo de comportamiento nuevo en esta entrega porque el esqueleto inicial ya resolvía el eco.
- Cambio mínimo y resultado verde: No fue necesario modificar código de producción; `./mvnw test` pasa con 6 tests (5 de la semilla + 1 de contexto).
- Refactorización: Ninguna.
- Decisiones sobre capas y contrato HTTP: Un único controlador `@RestController` (`BookController`) traduce directamente cada verbo HTTP a una cadena de eco; no hay capa de servicio ni DTO todavía (corresponde a entregas posteriores).
- Contribuciones, revisión y siguiente paso: Gonzalo Pérez ha verificado el esqueleto y la suite verde. Siguiente paso: activar la entrega 2 (JSON) con `java classroom/ActivarEntrega.java 2`.

## Entrega 2 — JSON y DTOs

- Comportamiento que añadimos o contrato que evolucionamos: El recurso /books pasa de texto plano a JSON (application/json) usando DTOs de entrada y salida (isbn, title, author, year, más id en respuesta).

- Test y rojo observado: Al activar la entrega 2 (java classroom/ActivarEntrega.java 2), los tests de JSON fallan en rojo frente a las respuestas en text/plain de la entrega 1.

- Cambio mínimo y resultado verde: Se añadieron los DTOs y se adaptó BookController para recibir @RequestBody y devolver JSON (200), dejando la suite en verde.

- Refactorización: Sustitución de respuestas de eco por DTOs tipados para el JSON.

- Decisiones sobre capas y contrato HTTP: Los DTOs separan el contrato HTTP del modelo interno; aún no hay capa de servicio.

- Contribuciones, revisión y siguiente paso: Daniel Arjona ha implementado los DTOs y el soporte JSON en BookController y verificó los tests. Siguiente paso: activar la entrega 3 con java classroom/ActivarEntrega.java 3.

## Entrega 3 — ResponseEntity y semántica HTTP

- Comportamiento que añadimos o contrato que evolucionamos: POST devuelve 201 Created con cabecera `Location: /books/{id}`; DELETE devuelve 204 No Content sin cuerpo. GET y PUT se mantienen en 200.
- Test y rojo observado: La semilla de entrega 3 espera `status().isCreated()`, `header("Location", startsWith("/books/"))` y `status().isNoContent()` con cuerpo vacío en delete. El código de la entrega 2 devolvía 200 en ambos casos, así que esos tests fallaban en rojo.
- Cambio mínimo y resultado verde: `create` devuelve `ResponseEntity.created(URI.create("/books/" + id)).body(response)`; `delete` devuelve `ResponseEntity.noContent().build()`. `./mvnw test` pasa con 4 tests verdes.
- Refactorización: Se cambiaron los tipos de retorno de `create` y `delete` a `ResponseEntity`; el resto del controlador quedó igual.
- Decisiones sobre capas y contrato HTTP: Se usó `URI.create("/books/" + id)` para generar una Location relativa y simple.
- Contribuciones, revisión y siguiente paso: Gonzalo Pérez ajustó el controlador y verificó la suite verde.

## Entrega 4 — Servicio y arquitectura en capas

- Comportamiento que añadimos o contrato que evolucionamos: Se incorporan BookService (@Service, mapa en memoria y AtomicLong) y los records BookRequestDTO y BookResponseDTO en com.example.catalog.dto.

- Test y rojo observado: Tras activar la entrega 4, ./mvnw -Dtest=BookCheckpoint04Test test falló en compilación porque javac no veía com.example.catalog.dto.

- Cambio mínimo y resultado verde: Se guardaron los archivos y se renombraron a BookRequestDTO.java y BookResponseDTO.java tras lo cual BookCheckpoint04Test compila y pasa en verde.

- Refactorización: Organización en paquetes dto, service y web, moviendo el estado en memoria a BookService y dejando BookController delegando al servicio inyectado.

- Decisiones sobre capas y contrato HTTP: Separación clara entre controlador HTTP, DTOs y lógica/almacenamiento en memoria en BookService.

- Contribuciones, revisión y siguiente paso: Daniel Arjona realizó la refactorización en capas y comprobó que BookCheckpoint04Test pasa en verde. Siguiente paso: ejecutar ./mvnw test, limpiar clases antiguas en web/ si quedan y hacer el commit de la Entrega 4.

## Entrega 5 — Excepciones y mapeo local

- Comportamiento que añadimos o contrato que evolucionamos: El servicio lanza `BookNotFoundException` cuando un libro no existe (get, update, delete) y `InvalidBookException` cuando la entrada no es válida (create). El controlador las traduce a respuestas HTTP 404 y 400 con `@ExceptionHandler` local.
- Test y rojo observado: Al activar la entrega 5, la semilla `BookCheckpoint05Test` falla en rojo porque las excepciones no existen y el servicio no rechaza recursos inexistentes ni entradas inválidas.
- Cambio mínimo y resultado verde: Se crean `BookNotFoundException` e `InvalidBookException` (derivadas de `RuntimeException`) en `com.example.catalog.service`, se lanzan desde `BookService` y se mapean en `BookController` con `@ExceptionHandler`. `./mvnw test` pasa.
- Refactorización: El estado en memoria se mantiene en `BookService`; el controlador solo traduce excepciones a códigos HTTP sin añadir reglas de negocio.
- Decisiones sobre capas y contrato HTTP: Las excepciones viven en la capa de servicio (no conocen HTTP); el controller decide el código HTTP (404 / 400). Todavía no hay `@RestControllerAdvice` global (corresponde a la entrega 6).
- Contribuciones, revisión y siguiente paso: Integrante por asignar. Siguiente paso: activar la entrega 6 (`@RestControllerAdvice` global con error JSON uniforme).

## Entrega 6 - Advice global

- Comportamiento que añadimos o contrato que evolucionamos: Se centraliza el mapeo de excepciones en un `@RestControllerAdvice` (`GlobalExceptionHandler`) y todos los errores devuelven un JSON uniforme con tres campos: `error`, `message` y `timestamp` (`ErrorResponse`). Códigos del contrato: `NOT_FOUND` (404), `BAD_REQUEST` (400, para `InvalidBookException` y JSON malformado), `VALIDATION_ERROR` (400, validación del DTO) e `INTERNAL_ERROR` (500, con mensaje fijo `Unexpected error`).

- Test y rojo observado: Al activar la entrega 6, `BookCheckpoint06Test` no compilaba porque `GlobalExceptionHandler` no existía en `com.example.catalog.web`. Con la clase vacía, fallaron 5 de los 6 tests: los de 404, 400 y JSON malformado no encontraban `$.error` (respuesta sin cuerpo), el 500 se propagaba como `ServletException` y la validación daba un `NullPointerException` porque la petición llegaba al servicio mockeado.

- Cambio mínimo y resultado verde: Se añadieron los handlers de uno en uno, ejecutando cada test por separado: `BookNotFoundException`, `InvalidBookException`, `HttpMessageNotReadableException`, `Exception` (genérico) y `MethodArgumentNotValidException`. Para la validación se añadió `@Valid` en `BookController.create` y `@NotBlank` en `title` de `BookRequestDTO`. [Resultado de `./mvnw test` completo: completar con el resumen final.]

- Refactorización: Se eliminaron del `BookController` los dos `@ExceptionHandler` locales de la entrega 5. Mientras existieron, tenían prioridad sobre el advice y el test de `InvalidBookException` fallaba aunque el handler global estaba bien escrito. Ahora el controlador solo traduce el caso feliz.

- Decisiones sobre capas y contrato HTTP: El servicio sigue lanzando excepciones propias sin conocer HTTP; el advice decide código y forma del error. El handler genérico y el de JSON malformado usan mensajes fijos y no `ex.getMessage()`, para no exponer detalles internos (el test lanza `"Internal database detail"`). Al añadir el handler genérico, `MethodArgumentNotValidException` pasó a dar 500 hasta que se creó su handler específico, porque Spring elige el handler más específico disponible. La validación corta la petición antes del servicio (`verifyNoInteractions(service)`).