# cyMAPS - backend

Proyecto desarrollado para la asignatura **Fullstack 1** (2026).

## Miembros

* **Nicolas Oyarzo**
* **Alexander Gutierrrez**

```
cyMAPS API
│
├── API Gateway
│   ├── Login
│   ├── Usuarios
│   ├── Rutas
│   ├── Comentarios
│   ├── Disponibilidad
│   ├── Geolocalización
│   ├── Personalización
│   ├── Historial
│   ├── Imágenes
│   └── Mapas
│
└── Microservicios (Pruebas directas)
    ├── ms-usuarios
    ├── ms-rutas
    ├── ms-comentarios
    ├── ms-disponibilidad
    ├── ms-geolocalización
    ├── ms-personalización
    ├── ms-historial
    ├── ms-imágenes
    └── ms-mapas
```

--------------------------------------

## Tecnologías utilizadas

-   Java 21
-   Spring Boot 3.3
-   Spring Security
-   Spring Cloud Gateway
-   Spring WebClient
-   Spring Data JPA
-   Spring Validation
-   Spring HATEOAS
-   MySQL
-   Flyway
-   JWT (Auth0)
-   Maven
-   Postman

 --------------------------------------
 
# Versiones

| Versión | Estado | Fecha |
|----------|--------|------------|
| 1.0 | Funcional | 18/05/2026 |
| 1.1 | Funcional | 19/05/2026 |
| 1.2 | Funcional | 26/05/2026 |
| **1.3** | **Funcional** | **13/07/2026** |

## Documentación de versiones

### Versión 1.0

-   Versión base del proyecto.
-   Funcionamiento local con Laragon.
-   Microservicios independientes.

### Versión 1.1

-   Comunicación entre microservicios mediante WebClient.
-   Validación entre servicios.

### Versión 1.2

-   Corrección de errores.
-   Mejoras de estabilidad.
-   Actualización de controladores y seguridad.

### Versión 1.3

-   API Gateway.
-   JWT compartido.
-   HATEOAS.
-   Validaciones.
-   GlobalExceptionHandler.
-   Flyway.
-   Logs.
-   Tests (2 endpoints con 5 pruebas por endpoint).
-   Documentación Postman.
  
--------------------------------------

**RECORDATORIO: ESTO FUE PROBADO EN UN PC LOCAL, ESTO PUEDE CONTENER ERRORES EN OTROS COMPUTADORES DE MOMENTO**

--------------------------------------

# Microservicios

```text
| Microservicio | Puerto | Función |
|----------------------|--------|------------------|
| API Gateway          | 8090   | Punto de entrada |
| ms-usuarios          | 8080   | Usuarios y JWT |
| ms-rutas             | 8081   | Gestión de rutas |
| ms-personalizacion   | 8082   | Preferencias |
| ms-mapas             | 8083   | Mapas |
| ms-imagenes          | 8084   | Imágenes |
| ms-historial         | 8085   | Historial |
| ms-geolocalizacion   | 8086   | Geolocalización |
| ms-disponibilidad    | 8087   | Disponibilidad |
| ms-comunidad         | 8088   | Comunidad |
| ms-comentarios       | 8089   | Comentarios |
```
  
--------------------------------------

**RECORDATORIO: ESTO FUE PROBADO EN UN PC LOCAL, ESTO PUEDE CONTENER ERRORES EN OTROS COMPUTADORES DE MOMENTO**

--------------------------------------

## Ejecución

1. Iniciar MySQL (Laragon).
2. Ejecutar los microservicios.
3. Ejecutar el API Gateway.
4. Realizar el login para obtener el JWT.
5. Consumir los endpoints mediante el API Gateway.

--------------------------------------

# API Gateway

Todas las solicitudes se realizan mediante:

``` text
http://localhost:8090
```

--------------------------------------

# Seguridad

Autenticación mediante JWT.

1.  Login:

``` http
POST /auth/login
```

```text
| Correo | Contraseña |
|----------------------|----------------|
| admin@cymaps.cl      | cymaps123      |
| nicolas@cymaps.cl    | nico321        |
| camila@cymaps.cl     | cymap21        |
| diego@cymaps.cl      | 45345346       |
| vale@cymaps.cl       | 5435435435G    |
```

1.1 Extra:
**Puedes modificarlo a tu gusto en el proyecto.**

2.  Enviar el token:

``` text
Authorization: Bearer <TOKEN>
```

--------------------------------------
## Funcionamiento Microservicios
* Todos los http de los Microservicios.

* **ms-comentarios**
* GET http://localhost:8089/api/comentarios
* POST http://localhost:8089/api/comentarios
* GET http://localhost:8089/api/comentarios/{id}
* GET http://localhost:8089/api/comentarios/ruta/{rutaId}
* PUT http://localhost:8089/api/comentarios/{id}
* DELETE http://localhost:8089/api/comentarios/{id}

* **ms-comunidad**
* GET http://localhost:8088/api/comunidad
* POST http://localhost:8088/api/comunidad
* GET http://localhost:8088/api/comunidad/{id}
* GET http://localhost:8088/api/comunidad/usuario/{usuarioId}
* PUT http://localhost:8088/api/comunidad/{id}
* DELETE http://localhost:8088/api/comunidad/{id}

* **ms-disponibilidad**
* GET http://localhost:8087/api/disponibilidad
* GET http://localhost:8087/api/disponibilidad/ruta/{rutaId}
* POST http://localhost:8087/api/disponibilidad
* GET http://localhost:8087/api/disponibilidad/{id}
* PUT http://localhost:8087/api/disponibilidad/{id}
* DELETE http://localhost:8087/api/disponibilidad/{id}

*  **ms-geolocalizacion**
*  GET http://localhost:8086/api/geolocalizacion
*  GET http://localhost:8086/api/geolocalizacion/usuario/{usuarioId}
*  POST http://localhost:8086/api/geolocalizacion
*  PUT http://localhost:8086/api/geolocalizacion/{id}
*  DELETE http://localhost:8086/api/geolocalizacion/{id}

*   **ms-historial**
*   GET http://localhost:8085/api/historial
*   POST http://localhost:8085/api/historial
*   GET http://localhost:8085/api/historial/usuario/{usuarioId}
*   GET http://localhost:8085/api/historial/{id}
*   PUT http://localhost:8085/api/historial/{id}
*   DELETE http://localhost:8085/api/historial/{id}

*    **ms-imagenes**
*    GET http://localhost:8084/api/imagenes
*    POST http://localhost:8084/api/imagenes
*    GET http://localhost:8084/api/imagenes/ruta/{id}
*    GET http://localhost:8084/api/imagenes/{id}
*    PUT http://localhost:8084/api/imagenes/ruta/{id}
*    DELETE http://localhost:8084/api/imagenes/{id}

*    **ms-mapas**
*    GET http://localhost:8083/api/mapas
*    POST http://localhost:8083/api/mapas
*    GET http://localhost:8083/api/mapas/{id}
*    PUT http://localhost:8083/api/mapas/{id}
*    DELETE http://localhost:8083/api/mapas/{id}

*    **ms-personalizacion**
*    GET http://localhost:8082/api/personalizacion
*    POST http://localhost:8082/api/personalizacion
*    GET http://localhost:8082/api/personalizacion/{id}
*    GET http://localhost:8082/api/personalizacion/usuario/{usuarioId}
*    PUT http://localhost:8082/api/personalizacion/{id}
*    DELETE http://localhost:8082/api/personalizacion/{id}

*    **ms-rutas**
*    GET http://localhost:8081/rutas
*    POST http://localhost:8081/rutas
*    GET http://localhost:8081/rutas/{id}
*    PUT http://localhost:8081/rutas/{id}
*    DELETE http://localhost:8081/rutas/{id}

*    **ms-usuario**
*    GET http://localhost:8080/api/usuarios
*    GET http://localhost:8080/api/usuarios/{id}
*    POST http://localhost:8080/api/usuarios
*    PUT http://localhost:8080/api/usuarios/{id}
*    DELETE http://localhost:8080/api/usuarios/{id}

## Recomendaciones

- Comprobar que cada microservicio funciona de manera independiente.
- Identificar si un error pertenece al Gateway o al microservicio.
- Probar los endpoints mediante Postman.
- Revisar los logs para facilitar la depuración.
- Verificar que el JWT sea válido antes de consumir endpoints protegidos.
  
-------------------------------------------

**Proyecto desarrollado para la asignatura de Desarrollo Fullstack.**

**Duoc UC - 2026**
