# diccionarios-app-consola-ficheros

La aplicación de consola que busca palabras en diccionarios guardados en ficheros.

Este proyecto es el **ensamblado**: no tiene lógica propia. Su `pom.xml` dice qué
piezas forman la aplicación y su clase `Aplicacion` las junta y las pone a funcionar.

## Qué piezas lleva

| Pieza | Implementación | Quién la elige |
|---|---|---|
| Entrada del usuario | `EntradaPorLineaDeComandos`, de `diccionarios-ui-impl-consola` | `FactoriaDeEntradaDelUsuario` |
| Salida al usuario | `SalidaPorConsola`, de `diccionarios-ui-impl-consola` | `FactoriaDeSalidaAlUsuario` |
| Suministrador de diccionarios | `SuministradorDeDiccionariosDesdeFicheros`, de `diccionarios-impl-ficheros` | `FactoriaDeSuministradorDeDiccionarios` |
| Lógica | La de `diccionarios-logica-impl` | `FactoriaDeLogica`, que la localiza en el classpath |
| Diccionarios | `diccionarios-datos-espanol`, `diccionarios-datos-ingles` | El `pom.xml`: se localizan solos |

Las cuatro factorías están en este proyecto y son el único sitio de toda la aplicación
donde se nombran implementaciones. `Aplicacion` y todas las demás piezas solo conocen
interfaces. Cambiar una pieza por otra es cambiar su factoría (y la dependencia en el
`pom.xml`), sin tocar nada más.

Para añadir un idioma basta con añadir su proyecto de datos como dependencia en el
`pom.xml`. No hay que tocar código.

## Cómo se usa

```
buscarPalabra <palabra> <código de idioma>
```

| Llamada | Resultado |
|---|---|
| `buscarPalabra melón ES` | Los significados de «melón» en español |
| `buscarPalabra melón EN` | «melón» no existe en el diccionario de inglés |
| `buscarPalabra melón ELF` | No hay diccionario de ese idioma |
| `buscarPalabra` | Explica cómo se usa el comando |

La búsqueda es exacta: `melón`, `Melón` y `melon` son palabras distintas, y `es` no es
lo mismo que `ES`.

Los resultados salen por la salida normal; los problemas (idioma sin diccionario, uso
incorrecto, errores) por la de errores.

El proceso termina con código `0`, salvo que la aplicación no pueda arrancar (por
ejemplo, por un fichero de diccionario mal formado), que termina con `1`.

## Cómo lanzarla

Todos los comandos se ejecutan **desde la carpeta raíz del proyecto** (`diccionario/`),
no desde esta.

No hace falta tener Maven instalado: el proyecto trae el *wrapper* de Maven, que se
descarga la versión correcta la primera vez. Solo hace falta un JDK 17 o posterior.
En Linux y macOS es `./mvnw`; en Windows, `mvnw.cmd`.

### Mientras se desarrolla: con Maven

```
./mvnw -q package exec:java -Dexec.args="melón ES"
```

Compila todo, pasa las pruebas y lanza la aplicación con esos argumentos. Para no
esperar a las pruebas en cada ejecución:

```
./mvnw -q package exec:java -DskipTests -Dexec.args="melón ES"
```

Para lanzarla sin argumentos se quita `-Dexec.args`.

Hace falta `package` (y no solo `compile`) porque la aplicación usa los jar de las
demás piezas, y esos jar se generan en esa fase.

### Ya empaquetada: sin Maven

Después de un `./mvnw package`, en Linux y macOS:

```
app/consola-ficheros/buscarPalabra melón ES
```

Y en Windows:

```
app\consola-ficheros\buscarPalabra.cmd melón ES
```

Los dos scripts solo hacen esto, que también se puede escribir a mano:

```
java -jar app/consola-ficheros/target/diccionarios-app-consola-ficheros-1.0.0.jar melón ES
```

El jar de la aplicación no lleva las piezas dentro: las busca en la carpeta `lib/` que
Maven deja a su lado, en `target/lib`. Para llevarse la aplicación a otro sitio hay que
copiar el jar **y** esa carpeta.

## Pruebas

Las de este proyecto son pruebas de **sistema**: ejecutan la aplicación entera, con
todas sus piezas de verdad y los diccionarios reales, y comprueban los cuatro casos de
uso. No usan dobles de prueba: cada pieza ya está probada por separado en su proyecto.
