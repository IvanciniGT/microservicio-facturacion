package com.curso.diccionarios.impl.ficheros.formato;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.ServiceConfigurationError;
import java.util.ServiceLoader;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.curso.diccionarios.impl.ficheros.FicheroDeDiccionario;

/**
 * Lo que tiene que cumplir CUALQUIER proyecto que publique un diccionario para que este
 * módulo lo encuentre y lo pueda leer. Son las dos mitades del contrato del README:
 * <ul>
 * <li>que el diccionario esté registrado como {@link FicheroDeDiccionario}, para que
 * se localice solo en el classpath;</li>
 * <li>que su fichero cumpla el formato.</li>
 * </ul>
 *
 * Es abstracta a propósito: aquí no hay ningún diccionario que probar. Cada proyecto
 * que publique uno la extiende en sus pruebas y dice solo de qué idioma es:
 *
 * <pre>
 * class DiccionarioDeEspanolTest extends PruebasDeContratoDeFicheroDeDiccionario {
 *     protected String idiomaDelDiccionario() {
 *         return "ES";
 *     }
 * }
 * </pre>
 *
 * No recibe el fichero: lo busca igual que lo buscará la aplicación, con
 * {@link ServiceLoader}. Si se le entregara en mano, un diccionario sin registrar
 * pasaría todas las pruebas y luego no aparecería.
 *
 * Tampoco usa el lector de este módulo: comprueba el fichero contra el formato, no
 * contra una implementación. Si lo leyera con el lector, un defecto del lector daría
 * por bueno un fichero malo.
 *
 * Cada prueba está escrita en tres pasos:
 * <ul>
 * <li><b>Given</b>: el contexto del que parto.</li>
 * <li><b>When</b>: la acción que pruebo.</li>
 * <li><b>Then</b>: lo que compruebo.</li>
 * </ul>
 */
public abstract class PruebasDeContratoDeFicheroDeDiccionario {

    private static final char SEPARADOR_DE_PALABRA = '=';
    private static final String SEPARADOR_DE_SIGNIFICADOS = "|";
    private static final String COMIENZO_DE_COMENTARIO = "#";
    private static final String FICHERO_DE_REGISTRO = "META-INF/services/" + FicheroDeDiccionario.class.getName();
    private static final String MARCA_BOM = "\uFEFF";

    /** El idioma del diccionario que publica el proyecto, tal y como lo va a pedir la aplicación. */
    protected abstract String idiomaDelDiccionario();

    /** Una línea con su número, para que quien arregle el fichero sepa dónde ir. */
    private record Linea(int numero, String texto) {

        boolean seIgnora() {
            return texto.isBlank() || texto.startsWith(COMIENZO_DE_COMENTARIO);
        }

        boolean tieneSeparadorDePalabra() {
            return texto.indexOf(SEPARADOR_DE_PALABRA) >= 0;
        }

        // El separador es el PRIMER '=': un significado puede llevar otros dentro
        String palabra() {
            return texto.substring(0, texto.indexOf(SEPARADOR_DE_PALABRA));
        }

        List<String> significados() {
            String resto = texto.substring(texto.indexOf(SEPARADOR_DE_PALABRA) + 1);
            // El -1 conserva los huecos del final: sin él, «a=x|» pasaría por tener un solo significado
            return List.of(resto.split("\\" + SEPARADOR_DE_SIGNIFICADOS, -1));
        }

        @Override
        public String toString() {
            return "línea " + numero + ": «" + texto + "»";
        }
    }

    private List<FicheroDeDiccionario> dadosLosFicherosRegistradosDelIdioma() {
        List<FicheroDeDiccionario> delIdioma = new ArrayList<>();
        try {
            for (FicheroDeDiccionario registrado : ServiceLoader.load(FicheroDeDiccionario.class)) {
                if (idiomaDelDiccionario().equals(registrado.getIdioma())) {
                    delIdioma.add(registrado);
                }
            }
        } catch (ServiceConfigurationError e) {
            throw new AssertionError("En " + FICHERO_DE_REGISTRO
                    + " hay registrada una clase que no existe, que no implementa FicheroDeDiccionario"
                    + " o que no tiene constructor público sin argumentos", e);
        }
        return delIdioma;
    }

    private FicheroDeDiccionario dadoElFicheroRegistradoDelIdioma() {
        List<FicheroDeDiccionario> delIdioma = dadosLosFicherosRegistradosDelIdioma();
        assertEquals(1, delIdioma.size(), "No hay exactamente un diccionario de " + idiomaDelDiccionario()
                + " registrado, así que no se sabe qué fichero comprobar");
        return delIdioma.get(0);
    }

    private byte[] leer(FicheroDeDiccionario registrado) {
        try (InputStream fichero = registrado.abrir()) {
            assertNotNull(fichero, "abrir() no ha entregado ningún fichero");
            return fichero.readAllBytes();
        } catch (IOException e) {
            throw new AssertionError("No se ha podido leer el fichero de diccionario", e);
        }
    }

    private byte[] dadoElContenidoDelFichero() {
        return leer(dadoElFicheroRegistradoDelIdioma());
    }

    private String decodificarComoUtf8(byte[] contenido) throws CharacterCodingException {
        // El decodificador por defecto sustituye en silencio lo que no entiende; este avisa
        return StandardCharsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.REPORT)
                .onUnmappableCharacter(CodingErrorAction.REPORT)
                .decode(ByteBuffer.wrap(contenido))
                .toString();
    }

    private List<Linea> dadasLasLineasDelFichero() {
        String texto;
        try {
            texto = decodificarComoUtf8(dadoElContenidoDelFichero());
        } catch (CharacterCodingException e) {
            throw new AssertionError("El fichero no está en UTF-8, así que no se puede leer por líneas", e);
        }
        List<Linea> lineas = new ArrayList<>();
        for (String linea : texto.lines().toList()) {
            lineas.add(new Linea(lineas.size() + 1, linea));
        }
        return lineas;
    }

    private List<Linea> dadasLasLineasDePalabraDelFichero() {
        return dadasLasLineasDelFichero().stream()
                .filter(linea -> !linea.seIgnora())
                .toList();
    }

    /**
     * Las que tienen separador: de las que no lo tienen ya se queja su propia prueba,
     * y no tiene sentido buscarles palabra ni significados.
     */
    private List<Linea> dadasLasLineasDePalabraConSeparador() {
        return dadasLasLineasDePalabraDelFichero().stream()
                .filter(Linea::tieneSeparadorDePalabra)
                .toList();
    }

    private static List<Linea> lasQue(List<Linea> lineas, Predicate<Linea> condicion) {
        return lineas.stream().filter(condicion).toList();
    }

    private static void assertNinguna(List<Linea> incorrectas, String motivo) {
        assertTrue(incorrectas.isEmpty(), () -> motivo + ":\n"
                + incorrectas.stream().map(Linea::toString).collect(Collectors.joining("\n")));
    }

    private static boolean tieneEspaciosAlrededor(String texto) {
        return !texto.equals(texto.strip());
    }

    @Test
    @DisplayName("Dado un proyecto que publica un diccionario, cuando busco los diccionarios de su idioma en el classpath, entonces aparece el suyo, y solo uno")
    void estaRegistradoParaQueSeLocaliceSolo() {
        // Given
        String idioma = idiomaDelDiccionario();

        // When
        List<FicheroDeDiccionario> delIdioma = dadosLosFicherosRegistradosDelIdioma();

        // Then
        assertFalse(delIdioma.isEmpty(), "No hay ningún diccionario de " + idioma + " registrado. Falta una clase que implemente"
                + " FicheroDeDiccionario, o falta escribir su nombre completo en " + FICHERO_DE_REGISTRO);
        assertEquals(1, delIdioma.size(), "Hay más de un diccionario de " + idioma + " registrado: "
                + delIdioma.stream().map(registrado -> registrado.getClass().getName()).toList());
    }

    @Test
    @DisplayName("Dado un diccionario registrado, cuando lo abro, entonces entrega su fichero")
    void entregaSuFichero() {
        // Given
        FicheroDeDiccionario registrado = dadoElFicheroRegistradoDelIdioma();

        // When
        InputStream fichero = assertDoesNotThrow(registrado::abrir, "abrir() no puede fallar: el fichero viaja con el proyecto");

        // Then
        assertNotNull(fichero, "abrir() no ha entregado ningún fichero: lo normal es que la ruta del recurso esté mal");
        assertDoesNotThrow(fichero::close);
    }

    @Test
    @DisplayName("Dado un diccionario registrado que ya he abierto y leído, cuando lo vuelvo a abrir, entonces entrega otra vez el fichero completo")
    void sePuedeAbrirMasDeUnaVez() {
        // Given
        FicheroDeDiccionario registrado = dadoElFicheroRegistradoDelIdioma();
        byte[] primeraLectura = leer(registrado);

        // When
        byte[] segundaLectura = leer(registrado);

        // Then
        assertArrayEquals(primeraLectura, segundaLectura,
                "Cada llamada a abrir() tiene que entregar el fichero desde el principio, no lo que quedara por leer");
    }

    @Test
    @DisplayName("Dado un fichero de diccionario, cuando lo leo como UTF-8, entonces todo su contenido es UTF-8 válido")
    void estaCodificadoEnUtf8() {
        // Given
        byte[] contenido = dadoElContenidoDelFichero();

        // When / Then
        assertDoesNotThrow(() -> decodificarComoUtf8(contenido),
                "El fichero tiene que estar en UTF-8; así se pierden las eñes y los acentos");
    }

    @Test
    @DisplayName("Dado un fichero de diccionario, cuando miro cómo empieza, entonces no lleva marca BOM")
    void noEmpiezaPorLaMarcaBom() {
        // Given
        List<Linea> lineas = dadasLasLineasDelFichero();

        // When
        boolean empiezaPorBom = !lineas.isEmpty() && lineas.get(0).texto().startsWith(MARCA_BOM);

        // Then
        assertFalse(empiezaPorBom,
                "El fichero empieza por la marca BOM, que es invisible y se pegaría a la primera palabra o estropearía el primer comentario");
    }

    @Test
    @DisplayName("Dado un fichero de diccionario, cuando busco líneas que no sean vacías, ni comentario, ni palabra=significados, entonces no hay ninguna")
    void todaLineaEsVaciaComentarioOPalabraConSusSignificados() {
        // Given
        List<Linea> lineasDePalabra = dadasLasLineasDePalabraDelFichero();

        // When
        List<Linea> sinSeparador = lasQue(lineasDePalabra, linea -> !linea.tieneSeparadorDePalabra());

        // Then
        assertNinguna(sinSeparador, "Hay líneas que no son vacías, ni comentario (#), ni tienen el '=' que separa la palabra de sus significados");
    }

    @Test
    @DisplayName("Dado un fichero de diccionario, cuando busco líneas sin palabra delante del '=', entonces no hay ninguna")
    void ningunaPalabraEstaVacia() {
        // Given
        List<Linea> lineas = dadasLasLineasDePalabraConSeparador();

        // When
        List<Linea> sinPalabra = lasQue(lineas, linea -> linea.palabra().isBlank());

        // Then
        assertNinguna(sinPalabra, "Hay líneas sin palabra delante del '='");
    }

    @Test
    @DisplayName("Dado un fichero de diccionario, cuando busco palabras que contengan '|', entonces no hay ninguna")
    void ningunaPalabraContieneElSeparadorDeSignificados() {
        // Given
        List<Linea> lineas = dadasLasLineasDePalabraConSeparador();

        // When
        List<Linea> conBarraEnLaPalabra = lasQue(lineas, linea -> linea.palabra().contains(SEPARADOR_DE_SIGNIFICADOS));

        // Then
        assertNinguna(conBarraEnLaPalabra, "Hay palabras que contienen '|', que está reservado para separar significados");
    }

    @Test
    @DisplayName("Dado un fichero de diccionario, cuando busco significados vacíos, entonces no hay ninguno")
    void ningunSignificadoEstaVacio() {
        // Given
        List<Linea> lineas = dadasLasLineasDePalabraConSeparador();

        // When
        List<Linea> conSignificadoVacio = lasQue(lineas,
                linea -> linea.significados().stream().anyMatch(String::isBlank));

        // Then
        assertNinguna(conSignificadoVacio, "Hay palabras sin significados o con algún significado vacío (un '|' al final, o dos seguidos)");
    }

    @Test
    @DisplayName("Dado un fichero de diccionario, cuando busco palabras o significados con espacios al principio o al final, entonces no hay ninguno")
    void niPalabrasNiSignificadosTienenEspaciosAlrededor() {
        // Given
        List<Linea> lineas = dadasLasLineasDePalabraConSeparador();

        // When
        List<Linea> conEspaciosSobrantes = lasQue(lineas, linea -> tieneEspaciosAlrededor(linea.palabra())
                || linea.significados().stream().anyMatch(s -> tieneEspaciosAlrededor(s)));

        // Then
        assertNinguna(conEspaciosSobrantes, "Hay palabras o significados con espacios al principio o al final (alrededor del '=' o de algún '|')");
    }

    @Test
    @DisplayName("Dado un fichero de diccionario, cuando busco palabras que aparezcan en más de una línea, entonces no hay ninguna")
    void ningunaPalabraEstaRepetida() {
        // Given
        List<Linea> lineas = dadasLasLineasDePalabraConSeparador();

        // When
        Set<String> vistas = new HashSet<>();
        List<Linea> repetidas = lasQue(lineas, linea -> !vistas.add(linea.palabra()));

        // Then
        assertNinguna(repetidas, "Hay palabras que ya habían aparecido en una línea anterior");
    }

}
