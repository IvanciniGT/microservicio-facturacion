# microservicio-facturacion

Para facturar

## Qué trae de partida

Un servicio REST de consulta de diccionarios, completo y funcionando: sirve de ejemplo de cómo
se organiza el código y de dónde va cada cosa. Lo normal es ir sustituyéndolo por lo propio.

| Ruta | Qué devuelve |
|---|---|
| `GET /api/v1/diccionarios` | Los diccionarios que hay |
| `GET /api/v1/diccionarios/{idioma}` | Un diccionario |
| `GET /api/v1/diccionarios/{idioma}/palabras/{palabra}` | Los significados de una palabra |

La documentación interactiva del API está en `/swagger-ui.html` del servidor arrancado.

## Cómo está organizado

Cada carpeta es un tipo de componente y, dentro, su contrato (`api`) y sus implementaciones:

| Carpeta | Qué hay |
|---|---|
| `diccionarios/` | De dónde salen los diccionarios: ficheros, base de datos u otro servicio REST |
| `logica/` | Qué se hace con ellos |
| `rest/` | El contrato HTTP, el controlador y las pruebas de sistema |
| `app/` | Los ensamblados: qué piezas se juntan para dar una aplicación |

El que se despliega es `app/servidor-rest-bbdd`.

## Arrancarlo

```
./mvnw install -DskipTests
./mvnw -pl app/servidor-rest-bbdd spring-boot:run
```

Por defecto usa una base de datos H2 en memoria. Con PostgreSQL:

```
SPRING_PROFILES_ACTIVE=postgres \
BBDD_URL=jdbc:postgresql://localhost:5432/diccionarios BBDD_USUARIO=postgres BBDD_CLAVE=... \
./mvnw -pl app/servidor-rest-bbdd spring-boot:run
```
