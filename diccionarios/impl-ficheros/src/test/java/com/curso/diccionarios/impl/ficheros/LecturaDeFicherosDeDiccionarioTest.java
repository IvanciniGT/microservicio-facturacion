package com.curso.diccionarios.impl.ficheros;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Lo que es propio de leer diccionarios de ficheros de texto, y que el contrato del
 * API no puede saber: qué se ignora, qué se acepta y qué se rechaza de un fichero.
 */
class LecturaDeFicherosDeDiccionarioTest {

    private static final String IDIOMA = "ES";

    @Test
    @DisplayName("Dado un fichero con comentarios y líneas vacías, cuando lo leo, entonces solo quedan las palabras")
    void ignoraComentariosYLineasVacias() {
        // Given
        FicheroDeDiccionario fichero = FicheroDeDiccionarioEnMemoria.conTexto(IDIOMA, """
                # Diccionario de pruebas

                melón=Fruto grande.|Persona con pocas luces.
                \s\s\s
                # Otra sección
                manzana=Fruto del manzano.
                """);

        // When
        Map<String, List<String>> palabras = LectorDeFicherosDeDiccionario.leer(fichero);

        // Then
        assertEquals(Map.of(
                "melón", List.of("Fruto grande.", "Persona con pocas luces."),
                "manzana", List.of("Fruto del manzano.")), palabras);
    }

    @Test
    @DisplayName("Dado un fichero con un significado que contiene '=', cuando lo leo, entonces la palabra acaba en el primer '=' y el resto es significado")
    void laPalabraAcabaEnElPrimerIgual() {
        // Given
        FicheroDeDiccionario fichero = FicheroDeDiccionarioEnMemoria.conTexto(IDIOMA,
                "igual=Signo = que indica igualdad.|a=b");

        // When
        Map<String, List<String>> palabras = LectorDeFicherosDeDiccionario.leer(fichero);

        // Then
        assertEquals(Map.of("igual", List.of("Signo = que indica igualdad.", "a=b")), palabras);
    }

    @Test
    @DisplayName("Dado un fichero con saltos de línea de Windows, cuando lo leo, entonces el salto no se queda pegado al último significado")
    void aceptaSaltosDeLineaDeWindows() {
        // Given
        FicheroDeDiccionario fichero = FicheroDeDiccionarioEnMemoria.conTexto(IDIOMA,
                "melón=Fruto grande.\r\nmanzana=Fruto del manzano.\r\n");

        // When
        Map<String, List<String>> palabras = LectorDeFicherosDeDiccionario.leer(fichero);

        // Then
        assertEquals(Map.of(
                "melón", List.of("Fruto grande."),
                "manzana", List.of("Fruto del manzano.")), palabras);
    }

    @Test
    @DisplayName("Dado un fichero sin ninguna palabra, cuando lo leo, entonces el diccionario queda vacío y no es un error")
    void unFicheroSinPalabrasEsUnDiccionarioVacio() {
        // Given
        FicheroDeDiccionario fichero = FicheroDeDiccionarioEnMemoria.conTexto(IDIOMA, "# Aún no hay palabras\n");

        // When
        Map<String, List<String>> palabras = LectorDeFicherosDeDiccionario.leer(fichero);

        // Then
        assertTrue(palabras.isEmpty());
    }

    static Stream<Arguments> lineasQueNoCumplenElFormato() {
        return Stream.of(
                Arguments.of("sin '=' que separe palabra y significados", "melón Fruto grande."),
                Arguments.of("comentario que no empieza en la primera columna", "  # comentario"),
                Arguments.of("sin palabra", "=Fruto grande."),
                Arguments.of("palabra con '|'", "me|lón=Fruto grande."),
                Arguments.of("sin significados", "melón="),
                Arguments.of("'|' al final", "melón=Fruto grande.|"),
                Arguments.of("dos '|' seguidos", "melón=Fruto grande.||Persona con pocas luces."),
                Arguments.of("'|' al principio", "melón=|Fruto grande."),
                Arguments.of("espacios alrededor del '='", "melón = Fruto grande."),
                Arguments.of("espacio detrás de un '|'", "melón=Fruto grande.| Persona con pocas luces."),
                Arguments.of("espacio al final de la línea", "melón=Fruto grande. "),
                Arguments.of("palabra repetida", "melón=Persona con pocas luces."));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("lineasQueNoCumplenElFormato")
    @DisplayName("Dado un fichero con una línea que no cumple el formato, cuando lo leo, entonces lo rechaza diciendo el idioma y la línea")
    void rechazaElFicheroDiciendoDondeEstaElFallo(String motivo, String lineaIncorrecta) {
        // Given: la línea incorrecta es la tercera, detrás de una correcta
        FicheroDeDiccionario fichero = FicheroDeDiccionarioEnMemoria.conTexto(IDIOMA,
                "# Diccionario de pruebas\nmelón=Fruto grande.\n" + lineaIncorrecta + "\nmanzana=Fruto del manzano.\n");

        // When
        FicheroDeDiccionarioIncorrectoException rechazo = assertThrows(FicheroDeDiccionarioIncorrectoException.class,
                () -> LectorDeFicherosDeDiccionario.leer(fichero));

        // Then
        assertTrue(rechazo.getMessage().contains("Diccionario de " + IDIOMA + ", línea 3:"), rechazo.getMessage());
        assertTrue(rechazo.getMessage().contains("«" + lineaIncorrecta + "»"), rechazo.getMessage());
    }

    @Test
    @DisplayName("Dado un fichero que no está en UTF-8, cuando lo leo, entonces lo rechaza en vez de cargar palabras con letras estropeadas")
    void rechazaUnFicheroQueNoEstaEnUtf8() {
        // Given
        FicheroDeDiccionario fichero = FicheroDeDiccionarioEnMemoria.conBytes(IDIOMA,
                "melón=Fruto grande.".getBytes(StandardCharsets.ISO_8859_1));

        // When
        FicheroDeDiccionarioIncorrectoException rechazo = assertThrows(FicheroDeDiccionarioIncorrectoException.class,
                () -> LectorDeFicherosDeDiccionario.leer(fichero));

        // Then
        assertTrue(rechazo.getMessage().contains("UTF-8"), rechazo.getMessage());
    }

    @Test
    @DisplayName("Dado un fichero que empieza por la marca BOM, cuando lo leo, entonces lo rechaza en vez de pegarle la marca a la primera palabra")
    void rechazaUnFicheroConMarcaBom() {
        // Given
        FicheroDeDiccionario fichero = FicheroDeDiccionarioEnMemoria.conTexto(IDIOMA, "﻿melón=Fruto grande.");

        // When / Then
        assertThrows(FicheroDeDiccionarioIncorrectoException.class,
                () -> LectorDeFicherosDeDiccionario.leer(fichero));
    }

}
