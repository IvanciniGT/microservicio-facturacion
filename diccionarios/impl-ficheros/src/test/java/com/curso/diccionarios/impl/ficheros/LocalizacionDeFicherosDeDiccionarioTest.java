package com.curso.diccionarios.impl.ficheros;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import com.curso.diccionarios.api.SuministradorDeDiccionarios;

/**
 * Lo que es propio de cómo este suministrador consigue sus ficheros: que los localiza
 * solo en el classpath y qué hace cuando lo que encuentra no se puede usar.
 */
class LocalizacionDeFicherosDeDiccionarioTest {

    @Test
    @DisplayName("Dado un diccionario registrado en el classpath, cuando creo el suministrador sin decirle nada, entonces lo encuentra y lo carga")
    void localizaSoloLosFicherosRegistradosEnElClasspath() {
        // Given: FicheroDeDiccionarioDePruebas está registrado en src/test/resources/META-INF/services

        // When
        SuministradorDeDiccionarios suministrador = new SuministradorDeDiccionariosDesdeFicheros();

        // Then
        assertEquals(List.of(FicheroDeDiccionarioDePruebas.IDIOMA), suministrador.getIdiomasDisponibles());
        assertEquals(Optional.of(List.of("Fruto grande.", "Persona con pocas luces.")),
                suministrador.getDiccionarioDe(FicheroDeDiccionarioDePruebas.IDIOMA).orElseThrow()
                        .getSignificados("melón"));
    }

    @Test
    @DisplayName("Dados dos ficheros del mismo idioma, cuando creo el suministrador, entonces lo rechaza en vez de quedarse con uno al azar")
    void rechazaDosFicherosDelMismoIdioma() {
        // Given
        List<FicheroDeDiccionario> ficheros = List.of(
                FicheroDeDiccionarioEnMemoria.conTexto("ES", "melón=Fruto grande."),
                FicheroDeDiccionarioEnMemoria.conTexto("ES", "manzana=Fruto del manzano."));

        // When
        FicheroDeDiccionarioIncorrectoException rechazo = assertThrows(FicheroDeDiccionarioIncorrectoException.class,
                () -> new SuministradorDeDiccionariosDesdeFicheros(ficheros));

        // Then
        assertTrue(rechazo.getMessage().contains("ES"), rechazo.getMessage());
    }

    @ParameterizedTest(name = "idioma «{0}»")
    @NullSource
    @ValueSource(strings = { "", "  " })
    @DisplayName("Dado un fichero que no dice de qué idioma es, cuando creo el suministrador, entonces lo rechaza")
    void rechazaUnFicheroSinIdioma(String idioma) {
        // Given
        List<FicheroDeDiccionario> ficheros = List.of(FicheroDeDiccionarioEnMemoria.conTexto(idioma, "melón=Fruto grande."));

        // When / Then
        assertThrows(FicheroDeDiccionarioIncorrectoException.class,
                () -> new SuministradorDeDiccionariosDesdeFicheros(ficheros));
    }

    @Test
    @DisplayName("Dado un fichero mal formado entre otros correctos, cuando creo el suministrador, entonces falla al crearlo y no al buscar la primera palabra")
    void unFicheroMalFormadoSeDetectaAlArrancar() {
        // Given
        List<FicheroDeDiccionario> ficheros = List.of(
                FicheroDeDiccionarioEnMemoria.conTexto("ES", "melón=Fruto grande."),
                FicheroDeDiccionarioEnMemoria.conTexto("EN", "apple"));

        // When
        FicheroDeDiccionarioIncorrectoException rechazo = assertThrows(FicheroDeDiccionarioIncorrectoException.class,
                () -> new SuministradorDeDiccionariosDesdeFicheros(ficheros));

        // Then
        assertTrue(rechazo.getMessage().contains("Diccionario de EN, línea 1"), rechazo.getMessage());
    }

    @Test
    @DisplayName("Dado un fichero registrado que no entrega nada al abrirlo, cuando creo el suministrador, entonces lo rechaza con un mensaje y no con un NullPointerException")
    void rechazaUnFicheroQueNoSePuedeAbrir() {
        // Given
        FicheroDeDiccionario sinContenido = new FicheroDeDiccionario() {
            @Override
            public String getIdioma() {
                return "ES";
            }

            @Override
            public InputStream abrir() {
                return null;
            }
        };

        // When
        FicheroDeDiccionarioIncorrectoException rechazo = assertThrows(FicheroDeDiccionarioIncorrectoException.class,
                () -> new SuministradorDeDiccionariosDesdeFicheros(List.of(sinContenido)));

        // Then
        assertTrue(rechazo.getMessage().contains("ES"), rechazo.getMessage());
    }

    @Test
    @DisplayName("Dado un fichero registrado que falla al leerse, cuando creo el suministrador, entonces lo rechaza diciendo el idioma y conservando la causa")
    void rechazaUnFicheroQueFallaAlLeerse() {
        // Given
        IOException fallo = new IOException("disco estropeado");
        FicheroDeDiccionario ilegible = new FicheroDeDiccionario() {
            @Override
            public String getIdioma() {
                return "ES";
            }

            @Override
            public InputStream abrir() throws IOException {
                throw fallo;
            }
        };

        // When
        FicheroDeDiccionarioIncorrectoException rechazo = assertThrows(FicheroDeDiccionarioIncorrectoException.class,
                () -> new SuministradorDeDiccionariosDesdeFicheros(List.of(ilegible)));

        // Then
        assertTrue(rechazo.getMessage().contains("ES"), rechazo.getMessage());
        assertSame(fallo, rechazo.getCause(), "Sin la causa no hay forma de saber por qué no se pudo leer");
    }

}
