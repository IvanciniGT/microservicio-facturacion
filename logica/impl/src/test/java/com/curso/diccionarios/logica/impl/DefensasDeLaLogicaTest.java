package com.curso.diccionarios.logica.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.curso.diccionarios.api.Diccionario;
import com.curso.diccionarios.api.SuministradorDeDiccionarios;
import com.curso.diccionarios.logica.api.LogicaDeLaAplicacion;
import com.curso.diccionarios.logica.api.pruebas.EntradaDelUsuarioProgramada;
import com.curso.diccionarios.logica.api.pruebas.SalidaAlUsuarioEspia;
import com.curso.diccionarios.logica.api.pruebas.SalidaAlUsuarioEspia.ErrorInesperado;
import com.curso.diccionarios.logica.api.pruebas.SuministradorDeDiccionariosEnMemoria;

/**
 * Lo que es propio de esta implementación y el contrato no fija: qué le dice al
 * usuario en cada error inesperado y cómo se protege de que la monten mal.
 *
 * Cada prueba está escrita en tres pasos:
 * Given: el contexto del que parto. When: la acción que pruebo. Then: lo que compruebo.
 */
class DefensasDeLaLogicaTest {

    private final EntradaDelUsuarioProgramada entrada = new EntradaDelUsuarioProgramada();
    private final SalidaAlUsuarioEspia salida = new SalidaAlUsuarioEspia();
    private final SuministradorDeDiccionarios suministrador = new SuministradorDeDiccionariosEnMemoria(Map.of());

    private LogicaDeLaAplicacion dadaUnaLogicaCon(SuministradorDeDiccionarios suministrador) {
        return new FactoriaDeLogicaDeBusquedaEnDiccionarios().crear(entrada, salida, suministrador);
    }

    /** Un suministrador con un único diccionario de español que contesta lo que diga la prueba. */
    private static SuministradorDeDiccionarios suministradorCuyoDiccionarioContesta(
            Function<String, Optional<List<String>>> significados) {
        Diccionario diccionario = new Diccionario() {
            @Override
            public String getIdioma() {
                return "ES";
            }

            @Override
            public boolean existe(String palabra) {
                return true;
            }

            @Override
            public Optional<List<String>> getSignificados(String palabra) {
                return significados.apply(palabra);
            }
        };
        return new SuministradorDeDiccionarios() {
            @Override
            public List<String> getIdiomasDisponibles() {
                return List.of("ES");
            }

            @Override
            public boolean tienesDiccionarioDe(String idioma) {
                return true;
            }

            @Override
            public Optional<Diccionario> getDiccionarioDe(String idioma) {
                return Optional.of(diccionario);
            }
        };
    }

    private String elUnicoErrorMostrado() {
        assertEquals(1, salida.mensajesMostrados().size(), salida.mensajesMostrados().toString());
        return assertInstanceOf(ErrorInesperado.class, salida.mensajesMostrados().get(0)).mensaje();
    }

    @Test
    @DisplayName("Dada una lógica a la que se intenta montar sin entrada, cuando la creo, entonces falla al crearla diciendo qué falta")
    void noSePuedeMontarSinEntrada() {
        // Given / When
        NullPointerException fallo = assertThrows(NullPointerException.class,
                () -> new FactoriaDeLogicaDeBusquedaEnDiccionarios().crear(null, salida, suministrador));

        // Then
        assertTrue(fallo.getMessage().contains("entrada"), fallo.getMessage());
    }

    @Test
    @DisplayName("Dada una lógica a la que se intenta montar sin salida, cuando la creo, entonces falla al crearla diciendo qué falta")
    void noSePuedeMontarSinSalida() {
        // Given / When
        NullPointerException fallo = assertThrows(NullPointerException.class,
                () -> new FactoriaDeLogicaDeBusquedaEnDiccionarios().crear(entrada, null, suministrador));

        // Then
        assertTrue(fallo.getMessage().contains("salida"), fallo.getMessage());
    }

    @Test
    @DisplayName("Dada una lógica a la que se intenta montar sin suministrador, cuando la creo, entonces falla al crearla diciendo qué falta")
    void noSePuedeMontarSinSuministrador() {
        // Given / When
        NullPointerException fallo = assertThrows(NullPointerException.class,
                () -> new FactoriaDeLogicaDeBusquedaEnDiccionarios().crear(entrada, salida, null));

        // Then
        assertTrue(fallo.getMessage().contains("suministrador"), fallo.getMessage());
    }

    @Test
    @DisplayName("Dado un diccionario que dice tener una palabra y no entrega significados, cuando atiendo la búsqueda, entonces el error nombra la palabra y el idioma")
    void elErrorDeUnDiccionarioQueSeContradiceDiceCualEs() {
        // Given
        LogicaDeLaAplicacion logica = dadaUnaLogicaCon(suministradorCuyoDiccionarioContesta(palabra -> Optional.empty()));
        entrada.queBusca("melón", "ES");

        // When
        logica.nuevaBusqueda();

        // Then
        String error = elUnicoErrorMostrado();
        assertTrue(error.contains("«melón»") && error.contains("ES"), error);
    }

    @Test
    @DisplayName("Dado un diccionario que entrega una palabra con cero significados, cuando atiendo la búsqueda, entonces es un error inesperado y no una lista vacía")
    void unaPalabraSinSignificadosEsUnErrorInesperado() {
        // Given
        LogicaDeLaAplicacion logica = dadaUnaLogicaCon(
                suministradorCuyoDiccionarioContesta(palabra -> Optional.of(List.of())));
        entrada.queBusca("melón", "ES");

        // When
        logica.nuevaBusqueda();

        // Then
        String error = elUnicoErrorMostrado();
        assertTrue(error.contains("«melón»") && error.contains("sin ningún significado"), error);
    }

    @Test
    @DisplayName("Dado un diccionario que devuelve null en vez de un Optional, cuando atiendo la búsqueda, entonces es un error inesperado y no un NullPointerException")
    void unDiccionarioQueDevuelveNullEsUnErrorInesperado() {
        // Given
        LogicaDeLaAplicacion logica = dadaUnaLogicaCon(suministradorCuyoDiccionarioContesta(palabra -> null));
        entrada.queBusca("melón", "ES");

        // When
        boolean habiaBusqueda = logica.nuevaBusqueda();

        // Then
        assertTrue(habiaBusqueda);
        assertTrue(elUnicoErrorMostrado().contains("no se han podido consultar los diccionarios"));
    }

    @Test
    @DisplayName("Dado un diccionario que falla con un motivo, cuando atiendo la búsqueda, entonces el error le cuenta ese motivo al usuario")
    void elErrorInesperadoIncluyeElMotivoDelFallo() {
        // Given
        LogicaDeLaAplicacion logica = dadaUnaLogicaCon(suministradorCuyoDiccionarioContesta(palabra -> {
            throw new IllegalStateException("se ha perdido la conexión");
        }));
        entrada.queBusca("melón", "ES");

        // When
        logica.nuevaBusqueda();

        // Then
        assertEquals("no se han podido consultar los diccionarios (se ha perdido la conexión)", elUnicoErrorMostrado());
    }

    @Test
    @DisplayName("Dado un diccionario que falla sin dar ningún motivo, cuando atiendo la búsqueda, entonces el error dice al menos qué tipo de fallo ha sido")
    void elErrorInesperadoSinMotivoDiceElTipoDeFallo() {
        // Given
        LogicaDeLaAplicacion logica = dadaUnaLogicaCon(suministradorCuyoDiccionarioContesta(palabra -> {
            throw new UnsupportedOperationException();
        }));
        entrada.queBusca("melón", "ES");

        // When
        logica.nuevaBusqueda();

        // Then
        assertEquals("no se han podido consultar los diccionarios (UnsupportedOperationException)", elUnicoErrorMostrado());
    }

    @Test
    @DisplayName("Dada una salida que falla al mostrar, cuando atiendo la búsqueda, entonces el fallo se propaga y no se intenta escribir otra vez por la salida rota")
    void unFalloDeLaSalidaNoSeTapaConOtroMensaje() {
        // Given
        int[] intentos = { 0 };
        SalidaAlUsuarioRota salidaRota = new SalidaAlUsuarioRota(intentos);
        LogicaDeLaAplicacion logica = new FactoriaDeLogicaDeBusquedaEnDiccionarios().crear(entrada, salidaRota,
                new SuministradorDeDiccionariosEnMemoria(Map.of("ES", Map.of("melón", List.of("Fruto grande.")))));
        entrada.queBusca("melón", "ES");

        // When
        assertThrows(IllegalStateException.class, logica::nuevaBusqueda);

        // Then
        assertEquals(1, intentos[0]);
    }

    /** Una salida que falla siempre, y cuenta cuántas veces se ha intentado usar. */
    private static final class SalidaAlUsuarioRota implements com.curso.diccionarios.ui.api.SalidaAlUsuario {

        private final int[] intentos;

        SalidaAlUsuarioRota(int[] intentos) {
            this.intentos = intentos;
        }

        private void fallar() {
            intentos[0]++;
            throw new IllegalStateException("La salida está rota");
        }

        @Override
        public void mostrarSignificados(String palabra, String idioma, List<String> significados) {
            fallar();
        }

        @Override
        public void mostrarPalabraNoEncontrada(String palabra, String idioma) {
            fallar();
        }

        @Override
        public void mostrarIdiomaNoSoportado(String idioma) {
            fallar();
        }

        @Override
        public void mostrarUsoIncorrecto() {
            fallar();
        }

        @Override
        public void mostrarErrorInesperado(String mensaje) {
            fallar();
        }
    }

}
