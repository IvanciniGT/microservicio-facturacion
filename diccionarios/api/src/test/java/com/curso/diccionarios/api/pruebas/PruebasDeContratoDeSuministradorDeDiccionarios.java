package com.curso.diccionarios.api.pruebas;

import static com.curso.diccionarios.api.pruebas.DiccionariosDePrueba.DICCIONARIOS;
import static com.curso.diccionarios.api.pruebas.DiccionariosDePrueba.ESPANOL;
import static com.curso.diccionarios.api.pruebas.DiccionariosDePrueba.IDIOMA_SIN_DICCIONARIO;
import static com.curso.diccionarios.api.pruebas.DiccionariosDePrueba.INGLES;
import static com.curso.diccionarios.api.pruebas.DiccionariosDePrueba.PALABRAS_EN_ESPANOL;
import static com.curso.diccionarios.api.pruebas.DiccionariosDePrueba.PALABRAS_EN_INGLES;
import static com.curso.diccionarios.api.pruebas.DiccionariosDePrueba.PALABRA_EN_AMBOS_IDIOMAS;
import static com.curso.diccionarios.api.pruebas.DiccionariosDePrueba.PALABRA_SOLO_EN_ESPANOL;
import static com.curso.diccionarios.api.pruebas.DiccionariosDePrueba.PALABRA_SOLO_EN_INGLES;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.curso.diccionarios.api.Diccionario;
import com.curso.diccionarios.api.SuministradorDeDiccionarios;

/**
 * Lo que tiene que cumplir CUALQUIER implementación de {@link SuministradorDeDiccionarios}.
 *
 * Igual que {@link PruebasDeContratoDeDiccionario}: abstracta, de caja negra y pensada
 * para que cada implementación la extienda en sus pruebas diciendo solo cómo se monta.
 *
 * Cada prueba está escrita en tres pasos:
 * <ul>
 * <li><b>Given</b>: el contexto del que parto.</li>
 * <li><b>When</b>: la acción que pruebo.</li>
 * <li><b>Then</b>: lo que compruebo.</li>
 * </ul>
 */
public abstract class PruebasDeContratoDeSuministradorDeDiccionarios {

    /**
     * Entrega un suministrador que tenga exactamente esos diccionarios
     * (idioma → palabra → significados, en ese orden) y ninguno más.
     * El mapa puede venir vacío: un suministrador sin diccionarios también es válido.
     *
     * Es el Given de todas las pruebas: cada una pide el suyo, así que ninguna
     * hereda lo que otra haya podido hacerle al suministrador.
     */
    protected abstract SuministradorDeDiccionarios crearSuministrador(
            Map<String, Map<String, List<String>>> diccionarios);

    private SuministradorDeDiccionarios dadoUnSuministradorCon(Map<String, Map<String, List<String>>> diccionarios) {
        SuministradorDeDiccionarios suministrador = crearSuministrador(diccionarios);
        assertNotNull(suministrador, "crearSuministrador() no ha entregado ningún suministrador");
        return suministrador;
    }

    private SuministradorDeDiccionarios dadoUnSuministradorConEspanolEIngles() {
        return dadoUnSuministradorCon(DICCIONARIOS);
    }

    @Test
    @DisplayName("Dado un suministrador con español e inglés, cuando pido los idiomas disponibles, entonces entrega esos dos, sin repetir ninguno")
    void informaDeLosIdiomasDisponibles() {
        // Given
        SuministradorDeDiccionarios suministrador = dadoUnSuministradorConEspanolEIngles();

        // When
        List<String> idiomas = suministrador.getIdiomasDisponibles();

        // Then
        assertNotNull(idiomas, "getIdiomasDisponibles() nunca devuelve null");
        assertEquals(Set.of(ESPANOL, INGLES), new HashSet<>(idiomas));
        assertEquals(2, idiomas.size(), "Hay idiomas repetidos: " + idiomas);
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = { ESPANOL, INGLES })
    @DisplayName("Dado un suministrador con diccionario de un idioma, cuando pregunto si lo tiene, entonces contesta que sí")
    void tieneDiccionarioDeLosIdiomasQueHay(String idioma) {
        // Given
        SuministradorDeDiccionarios suministrador = dadoUnSuministradorConEspanolEIngles();

        // When
        boolean loTiene = suministrador.tienesDiccionarioDe(idioma);

        // Then
        assertTrue(loTiene);
    }

    @Test
    @DisplayName("Dado un suministrador sin diccionario de un idioma, cuando pregunto si lo tiene, entonces contesta que no")
    void noTieneDiccionarioDeUnIdiomaQueNoHay() {
        // Given
        SuministradorDeDiccionarios suministrador = dadoUnSuministradorConEspanolEIngles();

        // When
        boolean loTiene = suministrador.tienesDiccionarioDe(IDIOMA_SIN_DICCIONARIO);

        // Then
        assertFalse(loTiene);
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = { ESPANOL, INGLES })
    @DisplayName("Dado un suministrador con diccionario de un idioma, cuando se lo pido, entonces entrega el de ese idioma y no otro")
    void entregaElDiccionarioDelIdiomaPedido(String idioma) {
        // Given
        SuministradorDeDiccionarios suministrador = dadoUnSuministradorConEspanolEIngles();

        // When
        Optional<Diccionario> diccionario = suministrador.getDiccionarioDe(idioma);

        // Then
        assertNotNull(diccionario, "getDiccionarioDe() nunca devuelve null: para eso está el Optional");
        assertTrue(diccionario.isPresent(), "Hay diccionario de " + idioma + ", así que tiene que entregarlo");
        assertEquals(idioma, diccionario.get().getIdioma());
    }

    @Test
    @DisplayName("Dado un suministrador sin diccionario de un idioma, cuando se lo pido, entonces entrega un Optional vacío: ni null, ni excepción")
    void noEntregaDiccionarioDeUnIdiomaQueNoHay() {
        // Given
        SuministradorDeDiccionarios suministrador = dadoUnSuministradorConEspanolEIngles();

        // When
        Optional<Diccionario> diccionario = assertDoesNotThrow(
                () -> suministrador.getDiccionarioDe(IDIOMA_SIN_DICCIONARIO),
                "Que no haya diccionario de un idioma no es un error: se contesta con un Optional vacío");

        // Then
        assertNotNull(diccionario, "getDiccionarioDe() nunca devuelve null: para eso está el Optional");
        assertTrue(diccionario.isEmpty());
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = { ESPANOL, INGLES, IDIOMA_SIN_DICCIONARIO })
    @DisplayName("Dado un suministrador, cuando pregunto por un idioma de las tres formas posibles, entonces las tres respuestas no se contradicen")
    void lasTresFormasDePreguntarPorUnIdiomaNoSeContradicen(String idioma) {
        // Given
        SuministradorDeDiccionarios suministrador = dadoUnSuministradorConEspanolEIngles();

        // When
        boolean diceQueLoTiene = suministrador.tienesDiccionarioDe(idioma);
        boolean loEntrega = suministrador.getDiccionarioDe(idioma).isPresent();
        boolean loListaComoDisponible = suministrador.getIdiomasDisponibles().contains(idioma);

        // Then
        assertEquals(diceQueLoTiene, loEntrega,
                "Si dice que tiene el diccionario lo entrega, y si no, no");
        assertEquals(diceQueLoTiene, loListaComoDisponible,
                "Si dice que tiene el diccionario, su idioma aparece entre los disponibles, y si no, no");
    }

    @Test
    @DisplayName("Dado un suministrador con español e inglés, cuando pido los dos diccionarios, entonces cada uno trae sus palabras y no las del otro")
    void cadaDiccionarioTraeSoloSusPalabras() {
        // Given
        SuministradorDeDiccionarios suministrador = dadoUnSuministradorConEspanolEIngles();

        // When
        Diccionario espanol = suministrador.getDiccionarioDe(ESPANOL).orElseThrow();
        Diccionario ingles = suministrador.getDiccionarioDe(INGLES).orElseThrow();

        // Then
        assertTrue(espanol.existe(PALABRA_SOLO_EN_ESPANOL));
        assertFalse(espanol.existe(PALABRA_SOLO_EN_INGLES));
        assertTrue(ingles.existe(PALABRA_SOLO_EN_INGLES));
        assertFalse(ingles.existe(PALABRA_SOLO_EN_ESPANOL));
    }

    @Test
    @DisplayName("Dado un suministrador con una palabra que está en dos idiomas, cuando la busco en cada diccionario, entonces cada uno entrega sus propios significados")
    void laMismaPalabraTieneEnCadaIdiomaSusSignificados() {
        // Given
        SuministradorDeDiccionarios suministrador = dadoUnSuministradorConEspanolEIngles();
        Diccionario espanol = suministrador.getDiccionarioDe(ESPANOL).orElseThrow();
        Diccionario ingles = suministrador.getDiccionarioDe(INGLES).orElseThrow();

        // When
        Optional<List<String>> enEspanol = espanol.getSignificados(PALABRA_EN_AMBOS_IDIOMAS);
        Optional<List<String>> enIngles = ingles.getSignificados(PALABRA_EN_AMBOS_IDIOMAS);

        // Then
        assertEquals(Optional.of(PALABRAS_EN_ESPANOL.get(PALABRA_EN_AMBOS_IDIOMAS)), enEspanol);
        assertEquals(Optional.of(PALABRAS_EN_INGLES.get(PALABRA_EN_AMBOS_IDIOMAS)), enIngles);
    }

    @Test
    @DisplayName("Dado un suministrador al que ya he pedido un diccionario, cuando se lo vuelvo a pedir, entonces el contenido es el mismo")
    void pedirDosVecesElMismoDiccionarioDaElMismoContenido() {
        // Given
        SuministradorDeDiccionarios suministrador = dadoUnSuministradorConEspanolEIngles();
        Diccionario primero = suministrador.getDiccionarioDe(ESPANOL).orElseThrow();

        // When
        Diccionario segundo = suministrador.getDiccionarioDe(ESPANOL).orElseThrow();

        // Then
        for (String palabra : PALABRAS_EN_ESPANOL.keySet()) {
            assertEquals(primero.getSignificados(palabra), segundo.getSignificados(palabra));
        }
    }

    @Test
    @DisplayName("Dado un suministrador que me ha entregado sus idiomas, cuando modifico la lista recibida, entonces el suministrador sigue intacto")
    void modificarLaListaDeIdiomasNoAlteraElSuministrador() {
        // Given
        SuministradorDeDiccionarios suministrador = dadoUnSuministradorConEspanolEIngles();
        List<String> entregados = suministrador.getIdiomasDisponibles();

        // When
        try {
            entregados.clear();
        } catch (UnsupportedOperationException e) {
            // Entregar una lista inmutable es otra forma válida de protegerse
        }

        // Then
        assertEquals(Set.of(ESPANOL, INGLES), new HashSet<>(suministrador.getIdiomasDisponibles()));
        assertTrue(suministrador.tienesDiccionarioDe(ESPANOL));
        assertTrue(suministrador.getDiccionarioDe(ESPANOL).isPresent());
    }

    @Test
    @DisplayName("Dado un suministrador sin diccionarios, cuando le pregunto qué tiene, entonces contesta que nada, sin null ni excepciones")
    void unSuministradorSinDiccionariosNoTieneNinguno() {
        // Given
        SuministradorDeDiccionarios vacio = dadoUnSuministradorCon(Map.of());

        // When
        List<String> idiomas = assertDoesNotThrow(vacio::getIdiomasDisponibles);
        boolean tieneEspanol = vacio.tienesDiccionarioDe(ESPANOL);
        Optional<Diccionario> espanol = vacio.getDiccionarioDe(ESPANOL);

        // Then
        assertNotNull(idiomas, "getIdiomasDisponibles() nunca devuelve null");
        assertTrue(idiomas.isEmpty());
        assertFalse(tieneEspanol);
        assertNotNull(espanol, "getDiccionarioDe() nunca devuelve null: para eso está el Optional");
        assertTrue(espanol.isEmpty());
    }

}
