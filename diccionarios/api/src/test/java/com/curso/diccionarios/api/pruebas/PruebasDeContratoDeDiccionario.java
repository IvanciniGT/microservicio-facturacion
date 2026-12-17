package com.curso.diccionarios.api.pruebas;

import static com.curso.diccionarios.api.pruebas.DiccionariosDePrueba.ESPANOL;
import static com.curso.diccionarios.api.pruebas.DiccionariosDePrueba.PALABRAS_EN_ESPANOL;
import static com.curso.diccionarios.api.pruebas.DiccionariosDePrueba.PALABRA_INEXISTENTE;
import static com.curso.diccionarios.api.pruebas.DiccionariosDePrueba.PALABRA_SOLO_EN_INGLES;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import com.curso.diccionarios.api.Diccionario;

/**
 * Lo que tiene que cumplir CUALQUIER implementación de {@link Diccionario}.
 *
 * Es abstracta a propósito: aquí no hay nada que probar, solo un contrato. Cada
 * implementación la extiende en sus propias pruebas y dice cómo se monta:
 *
 * <pre>
 * class DiccionarioDesdeFicherosTest extends PruebasDeContratoDeDiccionario {
 *     protected Diccionario crearDiccionario(String idioma, Map&lt;String, List&lt;String&gt;&gt; palabras) {
 *         // escribir las palabras en su formato de fichero y abrir el diccionario
 *     }
 * }
 * </pre>
 *
 * Son pruebas de caja negra: solo hablan con el diccionario a través de la interfaz,
 * así que valen igual para ficheros, base de datos o un servicio remoto.
 *
 * Cada prueba está escrita en tres pasos:
 * <ul>
 * <li><b>Given</b>: el contexto del que parto.</li>
 * <li><b>When</b>: la acción que pruebo.</li>
 * <li><b>Then</b>: lo que compruebo.</li>
 * </ul>
 */
public abstract class PruebasDeContratoDeDiccionario {

    /**
     * Entrega un diccionario del idioma indicado que contenga exactamente esas palabras
     * (palabra → significados, en ese orden) y ninguna más.
     *
     * Es el Given de todas las pruebas: cada una pide el suyo, así que ninguna
     * hereda lo que otra haya podido hacerle al diccionario.
     */
    protected abstract Diccionario crearDiccionario(String idioma, Map<String, List<String>> palabras);

    private Diccionario dadoUnDiccionarioDeEspanol() {
        Diccionario diccionario = crearDiccionario(ESPANOL, PALABRAS_EN_ESPANOL);
        assertNotNull(diccionario, "crearDiccionario() no ha entregado ningún diccionario");
        return diccionario;
    }

    static Stream<String> palabrasQueExisten() {
        return PALABRAS_EN_ESPANOL.keySet().stream();
    }

    static Stream<String> palabrasQueNoExisten() {
        return Stream.of(PALABRA_INEXISTENTE, PALABRA_SOLO_EN_INGLES);
    }

    static Stream<String> todasLasPalabras() {
        return Stream.concat(palabrasQueExisten(), palabrasQueNoExisten());
    }

    @Test
    @DisplayName("Dado un diccionario de español, cuando le pregunto su idioma, entonces contesta español")
    void diceSuIdioma() {
        // Given
        Diccionario diccionario = dadoUnDiccionarioDeEspanol();

        // When
        String idioma = diccionario.getIdioma();

        // Then
        assertEquals(ESPANOL, idioma);
    }

    @ParameterizedTest(name = "«{0}»")
    @MethodSource("palabrasQueExisten")
    @DisplayName("Dado un diccionario que contiene una palabra, cuando pregunto si existe, entonces contesta que sí")
    void laPalabraQueEstaExiste(String palabra) {
        // Given
        Diccionario diccionario = dadoUnDiccionarioDeEspanol();

        // When
        boolean existe = diccionario.existe(palabra);

        // Then
        assertTrue(existe);
    }

    @ParameterizedTest(name = "«{0}»")
    @MethodSource("palabrasQueNoExisten")
    @DisplayName("Dado un diccionario que no contiene una palabra, cuando pregunto si existe, entonces contesta que no")
    void laPalabraQueNoEstaNoExiste(String palabra) {
        // Given
        Diccionario diccionario = dadoUnDiccionarioDeEspanol();

        // When
        boolean existe = diccionario.existe(palabra);

        // Then
        assertFalse(existe);
    }

    @ParameterizedTest(name = "«{0}»")
    @MethodSource("palabrasQueExisten")
    @DisplayName("Dado un diccionario que contiene una palabra, cuando pido sus significados, entonces los entrega todos y en su orden")
    void entregaLosSignificadosDeLaPalabraQueExiste(String palabra) {
        // Given
        Diccionario diccionario = dadoUnDiccionarioDeEspanol();
        List<String> significadosCargados = PALABRAS_EN_ESPANOL.get(palabra);

        // When
        Optional<List<String>> significados = diccionario.getSignificados(palabra);

        // Then
        assertNotNull(significados, "getSignificados() nunca devuelve null: para eso está el Optional");
        assertTrue(significados.isPresent(), "La palabra existe, así que tiene que traer significados");
        assertEquals(significadosCargados, significados.get());
    }

    @ParameterizedTest(name = "«{0}»")
    @MethodSource("palabrasQueNoExisten")
    @DisplayName("Dado un diccionario que no contiene una palabra, cuando pido sus significados, entonces entrega un Optional vacío: ni null, ni lista vacía, ni excepción")
    void noEntregaSignificadosDeLaPalabraQueNoExiste(String palabra) {
        // Given
        Diccionario diccionario = dadoUnDiccionarioDeEspanol();

        // When
        Optional<List<String>> significados = assertDoesNotThrow(() -> diccionario.getSignificados(palabra),
                "Que la palabra no exista no es un error: se contesta con un Optional vacío");

        // Then
        assertNotNull(significados, "getSignificados() nunca devuelve null: para eso está el Optional");
        assertTrue(significados.isEmpty(),
                "Si la palabra no existe no puede contestar lo mismo que si existiera sin significados");
    }

    @ParameterizedTest(name = "«{0}»")
    @MethodSource("todasLasPalabras")
    @DisplayName("Dado un diccionario, cuando pregunto por una palabra de las dos formas, entonces las dos respuestas no se contradicen")
    void existeYGetSignificadosNoSeContradicen(String palabra) {
        // Given
        Diccionario diccionario = dadoUnDiccionarioDeEspanol();

        // When
        boolean existe = diccionario.existe(palabra);
        boolean traeSignificados = diccionario.getSignificados(palabra).isPresent();

        // Then
        assertEquals(existe, traeSignificados,
                "Si una palabra existe trae significados, y si trae significados es que existe");
    }

    @ParameterizedTest(name = "«{0}»")
    @MethodSource("todasLasPalabras")
    @DisplayName("Dado un diccionario al que ya he preguntado por una palabra, cuando vuelvo a preguntar, entonces contesta lo mismo")
    void preguntarDosVecesDaLaMismaRespuesta(String palabra) {
        // Given
        Diccionario diccionario = dadoUnDiccionarioDeEspanol();
        boolean existia = diccionario.existe(palabra);
        Optional<List<String>> significadosDeAntes = diccionario.getSignificados(palabra);

        // When
        boolean existe = diccionario.existe(palabra);
        Optional<List<String>> significados = diccionario.getSignificados(palabra);

        // Then
        assertEquals(existia, existe);
        assertEquals(significadosDeAntes, significados);
    }

    @Test
    @DisplayName("Dado un diccionario que me ha entregado los significados de una palabra, cuando modifico la lista recibida, entonces el diccionario sigue intacto")
    void modificarLaListaEntregadaNoAlteraElDiccionario() {
        // Given
        Diccionario diccionario = dadoUnDiccionarioDeEspanol();
        String palabra = "melón";
        List<String> entregados = diccionario.getSignificados(palabra).orElseThrow();

        // When
        try {
            entregados.clear();
        } catch (UnsupportedOperationException e) {
            // Entregar una lista inmutable es otra forma válida de protegerse
        }

        // Then
        assertEquals(Optional.of(PALABRAS_EN_ESPANOL.get(palabra)), diccionario.getSignificados(palabra));
    }

}
