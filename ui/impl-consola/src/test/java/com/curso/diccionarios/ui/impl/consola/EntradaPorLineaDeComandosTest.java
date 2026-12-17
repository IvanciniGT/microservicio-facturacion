package com.curso.diccionarios.ui.impl.consola;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Optional;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import com.curso.diccionarios.ui.api.Busqueda;
import com.curso.diccionarios.ui.api.EntradaDelUsuario;
import com.curso.diccionarios.ui.api.EntradaIncorrectaException;

/**
 * Cada prueba está escrita en tres pasos:
 * Given: el contexto del que parto. When: la acción que pruebo. Then: lo que compruebo.
 */
class EntradaPorLineaDeComandosTest {

    private static EntradaDelUsuario dadaUnaEntradaArrancadaCon(String... argumentos) {
        EntradaDelUsuario entrada = new EntradaPorLineaDeComandos();
        entrada.inicializar(argumentos);
        return entrada;
    }

    @Test
    @DisplayName("Dada una línea de comandos con palabra e idioma, cuando pido la búsqueda, entonces entrega esa palabra y ese idioma")
    void entregaLaBusquedaDeLosArgumentos() throws EntradaIncorrectaException {
        // Given
        EntradaDelUsuario entrada = dadaUnaEntradaArrancadaCon("melón", "ES");

        // When
        Optional<Busqueda> busqueda = entrada.siguienteBusqueda();

        // Then
        assertEquals(Optional.of(new Busqueda("melón", "ES")), busqueda);
    }

    @Test
    @DisplayName("Dada una línea de comandos cuya búsqueda ya he recibido, cuando pido otra, entonces no hay más")
    void soloEntregaUnaBusqueda() throws EntradaIncorrectaException {
        // Given
        EntradaDelUsuario entrada = dadaUnaEntradaArrancadaCon("melón", "ES");
        entrada.siguienteBusqueda();

        // When
        Optional<Busqueda> otra = entrada.siguienteBusqueda();

        // Then
        assertEquals(Optional.empty(), otra);
    }

    static Stream<Arguments> lineasDeComandosIncorrectas() {
        return Stream.of(
                Arguments.of("sin argumentos", new String[] {}),
                Arguments.of("solo la palabra", new String[] { "melón" }),
                Arguments.of("argumentos de más", new String[] { "melón", "ES", "EN" }),
                Arguments.of("palabra vacía", new String[] { "", "ES" }),
                Arguments.of("palabra en blanco", new String[] { "  ", "ES" }),
                Arguments.of("palabra nula", new String[] { null, "ES" }),
                Arguments.of("idioma vacío", new String[] { "melón", "" }),
                Arguments.of("idioma en blanco", new String[] { "melón", " " }),
                Arguments.of("idioma nulo", new String[] { "melón", null }),
                Arguments.of("argumentos nulos", null));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("lineasDeComandosIncorrectas")
    @DisplayName("Dada una línea de comandos que no trae una palabra y un idioma, cuando pido la búsqueda, entonces avisa de que la entrada es incorrecta")
    void avisaDeUnaLineaDeComandosIncorrecta(String caso, String[] argumentos) {
        // Given
        EntradaDelUsuario entrada = dadaUnaEntradaArrancadaCon(argumentos);

        // When / Then
        assertThrows(EntradaIncorrectaException.class, entrada::siguienteBusqueda);
    }

    @Test
    @DisplayName("Dada una línea de comandos incorrecta de la que ya se ha avisado, cuando pido otra búsqueda, entonces no hay más: no avisa dos veces")
    void trasUnaEntradaIncorrectaNoHayMasBusquedas() throws EntradaIncorrectaException {
        // Given
        EntradaDelUsuario entrada = dadaUnaEntradaArrancadaCon("melón");
        assertThrows(EntradaIncorrectaException.class, entrada::siguienteBusqueda);

        // When
        Optional<Busqueda> otra = entrada.siguienteBusqueda();

        // Then
        assertEquals(Optional.empty(), otra);
    }

    @Test
    @DisplayName("Dados unos argumentos ya entregados a la entrada, cuando alguien los cambia después, entonces la búsqueda sigue siendo la original")
    void noLeAfectaQueCambienLosArgumentosDespues() throws EntradaIncorrectaException {
        // Given
        String[] argumentos = { "melón", "ES" };
        EntradaDelUsuario entrada = dadaUnaEntradaArrancadaCon(argumentos);

        // When
        argumentos[0] = "sandía";

        // Then
        assertEquals(Optional.of(new Busqueda("melón", "ES")), entrada.siguienteBusqueda());
    }

    @Test
    @DisplayName("Dada una entrada que ya entregó su búsqueda, cuando la vuelvo a inicializar con otros argumentos, entonces entrega la nueva")
    void sePuedeVolverAInicializar() throws EntradaIncorrectaException {
        // Given
        EntradaDelUsuario entrada = dadaUnaEntradaArrancadaCon("melón", "ES");
        entrada.siguienteBusqueda();

        // When
        entrada.inicializar(new String[] { "apple", "EN" });

        // Then
        assertEquals(Optional.of(new Busqueda("apple", "EN")), entrada.siguienteBusqueda());
    }

    @Test
    @DisplayName("Dada una entrada sin inicializar, cuando pido la búsqueda, entonces falla como error de montaje y no como despiste del usuario")
    void sinInicializarEsUnErrorDeMontaje() {
        // Given
        EntradaDelUsuario entrada = new EntradaPorLineaDeComandos();

        // When / Then
        assertThrows(IllegalStateException.class, entrada::siguienteBusqueda);
    }

}
