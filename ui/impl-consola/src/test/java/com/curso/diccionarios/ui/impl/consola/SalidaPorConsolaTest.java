package com.curso.diccionarios.ui.impl.consola;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.curso.diccionarios.ui.api.SalidaAlUsuario;

/**
 * Comprueba los mensajes al pie de la letra: en una consola el texto ES la interfaz,
 * y cambiar una palabra es cambiar lo que ve el usuario.
 *
 * Cada prueba está escrita en tres pasos:
 * Given: el contexto del que parto. When: la acción que pruebo. Then: lo que compruebo.
 */
class SalidaPorConsolaTest {

    private final ByteArrayOutputStream resultados = new ByteArrayOutputStream();
    private final ByteArrayOutputStream problemas = new ByteArrayOutputStream();

    private SalidaAlUsuario dadaUnaSalidaPorConsola() {
        return new SalidaPorConsola(
                new PrintStream(resultados, true, StandardCharsets.UTF_8),
                new PrintStream(problemas, true, StandardCharsets.UTF_8));
    }

    private static List<String> lineasDe(ByteArrayOutputStream escrito) {
        return escrito.toString(StandardCharsets.UTF_8).lines().toList();
    }

    @Test
    @DisplayName("Dada una palabra con varios significados, cuando los muestro, entonces salen numerados, en su orden y con el nombre del idioma")
    void muestraVariosSignificadosNumerados() {
        // Given
        SalidaAlUsuario salida = dadaUnaSalidaPorConsola();

        // When
        salida.mostrarSignificados("melón", "ES", List.of("Fruto grande.", "Persona con pocas luces."));

        // Then
        assertEquals(List.of(
                "La palabra «melón» existe en el diccionario de español (ES).",
                "Sus significados son:",
                "  1. Fruto grande.",
                "  2. Persona con pocas luces."), lineasDe(resultados));
        assertEquals(List.of(), lineasDe(problemas));
    }

    @Test
    @DisplayName("Dada una palabra con un solo significado, cuando lo muestro, entonces el texto va en singular")
    void muestraUnSoloSignificadoEnSingular() {
        // Given
        SalidaAlUsuario salida = dadaUnaSalidaPorConsola();

        // When
        salida.mostrarSignificados("apple", "EN", List.of("The round fruit of a tree."));

        // Then
        assertEquals(List.of(
                "La palabra «apple» existe en el diccionario de inglés (EN).",
                "Su significado es:",
                "  1. The round fruit of a tree."), lineasDe(resultados));
    }

    @Test
    @DisplayName("Dada una palabra que no está en el diccionario, cuando lo muestro, entonces lo dice por la salida normal y da una pista")
    void muestraPalabraNoEncontrada() {
        // Given
        SalidaAlUsuario salida = dadaUnaSalidaPorConsola();

        // When
        salida.mostrarPalabraNoEncontrada("melón", "EN");

        // Then
        assertEquals(List.of(
                "La palabra «melón» no existe en el diccionario de inglés (EN).",
                "Revisa que esté bien escrita, con sus acentos."), lineasDe(resultados));
        assertEquals(List.of(), lineasDe(problemas));
    }

    @Test
    @DisplayName("Dado un idioma del que no hay diccionario y cuyo código Java no conoce, cuando lo muestro, entonces sale el código tal cual por la salida de errores")
    void muestraIdiomaNoSoportadoConCodigoDesconocido() {
        // Given
        SalidaAlUsuario salida = dadaUnaSalidaPorConsola();

        // When
        salida.mostrarIdiomaNoSoportado("ELF");

        // Then
        assertEquals(List.of("No tenemos diccionario de «ELF»."), lineasDe(problemas));
        assertEquals(List.of(), lineasDe(resultados));
    }

    @Test
    @DisplayName("Dado un idioma del que no hay diccionario pero cuyo código Java conoce, cuando lo muestro, entonces sale con su nombre")
    void muestraIdiomaNoSoportadoConCodigoConocido() {
        // Given
        SalidaAlUsuario salida = dadaUnaSalidaPorConsola();

        // When
        salida.mostrarIdiomaNoSoportado("FR");

        // Then
        assertEquals(List.of("No tenemos diccionario de francés (FR)."), lineasDe(problemas));
    }

    @Test
    @DisplayName("Dado un idioma que ni siquiera tiene forma de código, cuando lo muestro, entonces sale tal cual y no revienta")
    void muestraIdiomaQueNoEsUnCodigo() {
        // Given
        SalidaAlUsuario salida = dadaUnaSalidaPorConsola();

        // When
        salida.mostrarIdiomaNoSoportado("no es un código");

        // Then
        assertEquals(List.of("No tenemos diccionario de «no es un código»."), lineasDe(problemas));
    }

    @Test
    @DisplayName("Dado un uso incorrecto del comando, cuando lo muestro, entonces explica cómo se usa, con un ejemplo, por la salida de errores")
    void muestraUsoIncorrecto() {
        // Given
        SalidaAlUsuario salida = dadaUnaSalidaPorConsola();

        // When
        salida.mostrarUsoIncorrecto();

        // Then
        assertEquals(List.of(
                "Uso incorrecto del comando. Debes proporcionar una palabra y un código de idioma.",
                "Ejemplo:",
                "    buscarPalabra melón ES"), lineasDe(problemas));
        assertEquals(List.of(), lineasDe(resultados));
    }

    @Test
    @DisplayName("Dado un error inesperado, cuando lo muestro, entonces dice qué ha pasado y qué hacer, por la salida de errores")
    void muestraErrorInesperado() {
        // Given
        SalidaAlUsuario salida = dadaUnaSalidaPorConsola();

        // When
        salida.mostrarErrorInesperado("no se pudo leer el diccionario");

        // Then
        assertEquals(List.of(
                "Algo ha fallado y no es culpa tuya: no se pudo leer el diccionario",
                "Vuelve a intentarlo y, si se repite, contacta con soporte."), lineasDe(problemas));
        assertEquals(List.of(), lineasDe(resultados));
    }

    @Test
    @DisplayName("Dada una salida creada sin decirle dónde escribir, cuando muestro algo, entonces usa la salida y los errores estándar del sistema")
    void porDefectoEscribeEnLaConsolaDelSistema() {
        // Given
        PrintStream salidaOriginal = System.out;
        PrintStream erroresOriginales = System.err;
        System.setOut(new PrintStream(resultados, true, StandardCharsets.UTF_8));
        System.setErr(new PrintStream(problemas, true, StandardCharsets.UTF_8));
        try {
            SalidaAlUsuario salida = new SalidaPorConsola();

            // When
            salida.mostrarPalabraNoEncontrada("melón", "EN");
            salida.mostrarIdiomaNoSoportado("ELF");
        } finally {
            System.setOut(salidaOriginal);
            System.setErr(erroresOriginales);
        }

        // Then
        assertEquals(2, lineasDe(resultados).size());
        assertEquals(List.of("No tenemos diccionario de «ELF»."), lineasDe(problemas));
    }

}
