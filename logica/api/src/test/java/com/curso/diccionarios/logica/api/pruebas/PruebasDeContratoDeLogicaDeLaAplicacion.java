package com.curso.diccionarios.logica.api.pruebas;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.curso.diccionarios.api.Diccionario;
import com.curso.diccionarios.api.SuministradorDeDiccionarios;
import com.curso.diccionarios.logica.api.FactoriaDeLogicaDeLaAplicacion;
import com.curso.diccionarios.logica.api.LogicaDeLaAplicacion;
import com.curso.diccionarios.logica.api.pruebas.SalidaAlUsuarioEspia.ErrorInesperado;
import com.curso.diccionarios.logica.api.pruebas.SalidaAlUsuarioEspia.IdiomaNoSoportado;
import com.curso.diccionarios.logica.api.pruebas.SalidaAlUsuarioEspia.Mensaje;
import com.curso.diccionarios.logica.api.pruebas.SalidaAlUsuarioEspia.PalabraNoEncontrada;
import com.curso.diccionarios.logica.api.pruebas.SalidaAlUsuarioEspia.Significados;
import com.curso.diccionarios.logica.api.pruebas.SalidaAlUsuarioEspia.UsoIncorrecto;

/**
 * Lo que tiene que cumplir CUALQUIER implementación de la lógica de la aplicación.
 *
 * Es abstracta a propósito: aquí no hay ninguna lógica que probar, solo un contrato.
 * La implementación la extiende en sus pruebas, sin añadir nada:
 *
 * <pre>
 * class LogicaDeLaAplicacionTest extends PruebasDeContratoDeLogicaDeLaAplicacion {
 * }
 * </pre>
 *
 * No hay que decirle qué clase probar: la localiza igual que lo hará la aplicación,
 * con {@link FactoriaDeLogicaDeLaAplicacion#localizar()}. Así una implementación sin
 * registrar no pasa.
 *
 * Son pruebas de caja negra y AISLADAS: la lógica no habla con una consola ni con
 * diccionarios de verdad, sino con dobles de prueba. Si una falla, el defecto está en
 * la lógica y no en lo que tiene alrededor.
 *
 * Cada prueba está escrita en tres pasos:
 * <ul>
 * <li><b>Given</b>: el contexto del que parto.</li>
 * <li><b>When</b>: la acción que pruebo.</li>
 * <li><b>Then</b>: lo que compruebo.</li>
 * </ul>
 */
public abstract class PruebasDeContratoDeLogicaDeLaAplicacion {

    private static final String ESPANOL = "ES";
    private static final String INGLES = "EN";
    private static final String IDIOMA_SIN_DICCIONARIO = "ELF";
    private static final int TOPE_DE_BUSQUEDAS = 100;

    private static final List<String> SIGNIFICADOS_DE_MELON = List.of(
            "Fruto grande, redondeado y de pulpa jugosa.",
            "Persona con pocas luces.");
    private static final List<String> SIGNIFICADOS_DE_APPLE = List.of(
            "The round fruit of a tree of the rose family.");

    private static final Map<String, Map<String, List<String>>> DICCIONARIOS = Map.of(
            ESPANOL, Map.of("melón", SIGNIFICADOS_DE_MELON),
            INGLES, Map.of("apple", SIGNIFICADOS_DE_APPLE));

    private final EntradaDelUsuarioProgramada entrada = new EntradaDelUsuarioProgramada();
    private final SalidaAlUsuarioEspia salida = new SalidaAlUsuarioEspia();

    private LogicaDeLaAplicacion dadaUnaLogicaCon(SuministradorDeDiccionarios suministrador) {
        FactoriaDeLogicaDeLaAplicacion factoria = assertDoesNotThrow(FactoriaDeLogicaDeLaAplicacion::localizar,
                "La implementación no está registrada (o hay más de una) en META-INF/services");
        LogicaDeLaAplicacion logica = factoria.crear(entrada, salida, suministrador);
        assertNotNull(logica, "La factoría no ha entregado ninguna lógica");
        return logica;
    }

    private LogicaDeLaAplicacion dadaUnaLogicaConDiccionariosDeEspanolEIngles() {
        return dadaUnaLogicaCon(new SuministradorDeDiccionariosEnMemoria(DICCIONARIOS));
    }

    @Test
    @DisplayName("Dada una implementación de la lógica, cuando busco su factoría en el classpath, entonces aparece, y solo una")
    void estaRegistradaParaQueSeLocaliceSola() {
        // Given: el classpath de las pruebas de la implementación

        // When / Then
        FactoriaDeLogicaDeLaAplicacion factoria = assertDoesNotThrow(FactoriaDeLogicaDeLaAplicacion::localizar,
                "Falta registrar la factoría en META-INF/services/" + FactoriaDeLogicaDeLaAplicacion.class.getName()
                        + ", o hay más de una registrada");
        assertNotNull(factoria);
    }

    @Test
    @DisplayName("Dado un usuario que busca una palabra que existe, cuando atiendo la búsqueda, entonces le muestro sus significados y nada más")
    void muestraLosSignificadosDeUnaPalabraQueExiste() {
        // Given
        LogicaDeLaAplicacion logica = dadaUnaLogicaConDiccionariosDeEspanolEIngles();
        entrada.queBusca("melón", ESPANOL);

        // When
        boolean habiaBusqueda = logica.nuevaBusqueda();

        // Then
        assertTrue(habiaBusqueda);
        assertEquals(List.of(new Significados("melón", ESPANOL, SIGNIFICADOS_DE_MELON)), salida.mensajesMostrados());
    }

    @Test
    @DisplayName("Dado un usuario que busca una palabra que no está en el diccionario de ese idioma, cuando atiendo la búsqueda, entonces le digo que no existe")
    void avisaDeQueLaPalabraNoExiste() {
        // Given: «melón» existe, pero en español
        LogicaDeLaAplicacion logica = dadaUnaLogicaConDiccionariosDeEspanolEIngles();
        entrada.queBusca("melón", INGLES);

        // When
        boolean habiaBusqueda = logica.nuevaBusqueda();

        // Then
        assertTrue(habiaBusqueda);
        assertEquals(List.of(new PalabraNoEncontrada("melón", INGLES)), salida.mensajesMostrados());
    }

    @Test
    @DisplayName("Dado un usuario que busca en un idioma del que no hay diccionario, cuando atiendo la búsqueda, entonces le digo que ese idioma no está soportado")
    void avisaDeQueElIdiomaNoEstaSoportado() {
        // Given
        LogicaDeLaAplicacion logica = dadaUnaLogicaConDiccionariosDeEspanolEIngles();
        entrada.queBusca("melón", IDIOMA_SIN_DICCIONARIO);

        // When
        boolean habiaBusqueda = logica.nuevaBusqueda();

        // Then
        assertTrue(habiaBusqueda);
        assertEquals(List.of(new IdiomaNoSoportado(IDIOMA_SIN_DICCIONARIO)), salida.mensajesMostrados());
    }

    @Test
    @DisplayName("Dado un usuario que pide algo que no es una búsqueda, cuando lo atiendo, entonces le explico cómo se usa y no se propaga ningún error")
    void explicaElUsoCuandoLaEntradaEsIncorrecta() {
        // Given
        LogicaDeLaAplicacion logica = dadaUnaLogicaConDiccionariosDeEspanolEIngles();
        entrada.quePideAlgoIncorrecto();

        // When
        boolean habiaBusqueda = assertDoesNotThrow(logica::nuevaBusqueda);

        // Then
        assertTrue(habiaBusqueda, "Una petición mal hecha también es una petición atendida");
        assertEquals(List.of(new UsoIncorrecto()), salida.mensajesMostrados());
    }

    @Test
    @DisplayName("Dado un usuario que ya no quiere buscar nada más, cuando intento atender otra búsqueda, entonces contesto que no había y no muestro nada")
    void contestaQueNoHayMasBusquedas() {
        // Given: una entrada sin nada programado
        LogicaDeLaAplicacion logica = dadaUnaLogicaConDiccionariosDeEspanolEIngles();

        // When
        boolean habiaBusqueda = logica.nuevaBusqueda();

        // Then
        assertFalse(habiaBusqueda);
        assertEquals(List.of(), salida.mensajesMostrados());
    }

    @Test
    @DisplayName("Dado un usuario con varias búsquedas, cuando atiendo una, entonces solo recojo una de la entrada")
    void cadaLlamadaAtiendeUnaSolaBusqueda() {
        // Given
        LogicaDeLaAplicacion logica = dadaUnaLogicaConDiccionariosDeEspanolEIngles();
        entrada.queBusca("melón", ESPANOL).queBusca("apple", INGLES);

        // When
        logica.nuevaBusqueda();

        // Then
        assertEquals(1, entrada.vecesQueSeHaPedidoUnaBusqueda());
        assertEquals(1, salida.mensajesMostrados().size());
    }

    @Test
    @DisplayName("Dado un usuario que hace varias búsquedas seguidas, alguna mal hecha, cuando las atiendo hasta que no quedan, entonces cada una recibe su respuesta y en su orden")
    void atiendeUnaConversacionCompleta() {
        // Given
        LogicaDeLaAplicacion logica = dadaUnaLogicaConDiccionariosDeEspanolEIngles();
        entrada.queBusca("melón", ESPANOL)
                .quePideAlgoIncorrecto()
                .queBusca("apple", ESPANOL)
                .queBusca("apple", INGLES)
                .queBusca("apple", IDIOMA_SIN_DICCIONARIO);

        // When
        int atendidas = 0;
        // El tope es para que una lógica que nunca dice «no hay más» falle en vez de colgar las pruebas
        while (atendidas <= TOPE_DE_BUSQUEDAS && logica.nuevaBusqueda()) {
            atendidas++;
        }

        // Then
        assertEquals(5, atendidas);
        assertEquals(List.of(
                new Significados("melón", ESPANOL, SIGNIFICADOS_DE_MELON),
                new UsoIncorrecto(),
                new PalabraNoEncontrada("apple", ESPANOL),
                new Significados("apple", INGLES, SIGNIFICADOS_DE_APPLE),
                new IdiomaNoSoportado(IDIOMA_SIN_DICCIONARIO)), salida.mensajesMostrados());
    }

    @Test
    @DisplayName("Dado un suministrador de diccionarios que falla, cuando atiendo una búsqueda, entonces se lo cuento al usuario como error inesperado y no se propaga")
    void cuentaAlUsuarioQueLosDiccionariosHanFallado() {
        // Given
        LogicaDeLaAplicacion logica = dadaUnaLogicaCon(new SuministradorAveriado());
        entrada.queBusca("melón", ESPANOL);

        // When
        boolean habiaBusqueda = assertDoesNotThrow(logica::nuevaBusqueda,
                "Un fallo de los diccionarios no puede tirar la aplicación: se le cuenta al usuario");

        // Then
        assertTrue(habiaBusqueda);
        assertSoloUnErrorInesperado();
    }

    @Test
    @DisplayName("Dado un diccionario que dice tener una palabra y luego no entrega sus significados, cuando atiendo la búsqueda, entonces se lo cuento al usuario como error inesperado")
    void cuentaAlUsuarioQueElDiccionarioSeContradice() {
        // Given
        LogicaDeLaAplicacion logica = dadaUnaLogicaCon(new SuministradorConDiccionarioQueSeContradice());
        entrada.queBusca("melón", ESPANOL);

        // When
        boolean habiaBusqueda = assertDoesNotThrow(logica::nuevaBusqueda);

        // Then: ni «no existe» (el diccionario dice que sí) ni significados inventados
        assertTrue(habiaBusqueda);
        assertSoloUnErrorInesperado();
    }

    private void assertSoloUnErrorInesperado() {
        List<Mensaje> mostrados = salida.mensajesMostrados();
        assertEquals(1, mostrados.size(), "Se esperaba un único mensaje y se han mostrado: " + mostrados);
        ErrorInesperado error = assertInstanceOf(ErrorInesperado.class, mostrados.get(0));
        // El texto es cosa de cada implementación; lo que no vale es no decir nada
        assertNotNull(error.mensaje());
        assertFalse(error.mensaje().isBlank(), "El error inesperado tiene que decir algo");
    }

    /** Un suministrador que revienta se le pregunte lo que se le pregunte. */
    private static final class SuministradorAveriado implements SuministradorDeDiccionarios {

        private static RuntimeException averia() {
            return new IllegalStateException("Avería programada por la prueba");
        }

        @Override
        public List<String> getIdiomasDisponibles() {
            throw averia();
        }

        @Override
        public boolean tienesDiccionarioDe(String idioma) {
            throw averia();
        }

        @Override
        public Optional<Diccionario> getDiccionarioDe(String idioma) {
            throw averia();
        }
    }

    /**
     * Un suministrador cuyo diccionario incumple su contrato: dice que la palabra existe
     * y luego no entrega significados. La lógica no puede fiarse a ciegas de lo que le llega.
     */
    private static final class SuministradorConDiccionarioQueSeContradice implements SuministradorDeDiccionarios {

        @Override
        public List<String> getIdiomasDisponibles() {
            return List.of(ESPANOL);
        }

        @Override
        public boolean tienesDiccionarioDe(String idioma) {
            return ESPANOL.equals(idioma);
        }

        @Override
        public Optional<Diccionario> getDiccionarioDe(String idioma) {
            if (!ESPANOL.equals(idioma)) {
                return Optional.empty();
            }
            return Optional.of(new Diccionario() {
                @Override
                public String getIdioma() {
                    return ESPANOL;
                }

                @Override
                public boolean existe(String palabra) {
                    return true;
                }

                @Override
                public Optional<List<String>> getSignificados(String palabra) {
                    return Optional.empty();
                }
            });
        }
    }

}
