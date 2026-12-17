package com.curso.diccionarios.app.consola.ficheros;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.function.Supplier;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.curso.diccionarios.api.SuministradorDeDiccionarios;
import com.curso.diccionarios.impl.ficheros.FicheroDeDiccionarioIncorrectoException;

/**
 * Pruebas de SISTEMA: la aplicación entera, con todas sus piezas de verdad (la consola,
 * la lógica, el lector de ficheros y los diccionarios reales de español e inglés).
 *
 * Aquí no hay dobles de prueba. Cada pieza ya está probada por separado; lo que se
 * comprueba ahora es que, ensambladas, hacen lo que dicen los casos de uso.
 *
 * Cada prueba está escrita en tres pasos:
 * Given: el contexto del que parto. When: la acción que pruebo. Then: lo que compruebo.
 */
class AplicacionDePuntaAPuntaIT {

    private final ByteArrayOutputStream salidaNormal = new ByteArrayOutputStream();
    private final ByteArrayOutputStream salidaDeErrores = new ByteArrayOutputStream();
    private PrintStream salidaOriginal;
    private PrintStream erroresOriginales;

    @BeforeEach
    void capturarLaConsola() {
        salidaOriginal = System.out;
        erroresOriginales = System.err;
        System.setOut(new PrintStream(salidaNormal, true, StandardCharsets.UTF_8));
        System.setErr(new PrintStream(salidaDeErrores, true, StandardCharsets.UTF_8));
    }

    @AfterEach
    void devolverLaConsola() {
        System.setOut(salidaOriginal);
        System.setErr(erroresOriginales);
    }

    private static List<String> lineasDe(ByteArrayOutputStream escrito) {
        return escrito.toString(StandardCharsets.UTF_8).lines().toList();
    }

    @Test
    @DisplayName("Caso 1. Dada la aplicación con sus diccionarios, cuando busco una palabra que existe en español, entonces muestra sus significados")
    void buscarUnaPalabraQueExiste() {
        // Given: la aplicación ensamblada con los diccionarios de español e inglés

        // When
        int codigo = Aplicacion.ejecutar(new String[] { "melón", "ES" });

        // Then
        List<String> lineas = lineasDe(salidaNormal);
        assertEquals(Aplicacion.TERMINADA_BIEN, codigo);
        assertEquals("La palabra «melón» existe en el diccionario de español (ES).", lineas.get(0));
        assertTrue(lineas.get(1).startsWith("Su"), lineas.get(1));
        assertTrue(lineas.get(2).startsWith("  1. "), lineas.get(2));
        assertEquals(List.of(), lineasDe(salidaDeErrores));
    }

    @Test
    @DisplayName("Caso 2. Dada la aplicación con sus diccionarios, cuando busco en inglés una palabra que solo está en español, entonces dice que no existe")
    void buscarUnaPalabraQueNoExiste() {
        // Given: «melón», con acento, no es una palabra inglesa

        // When
        int codigo = Aplicacion.ejecutar(new String[] { "melón", "EN" });

        // Then
        assertEquals(Aplicacion.TERMINADA_BIEN, codigo);
        assertEquals("La palabra «melón» no existe en el diccionario de inglés (EN).", lineasDe(salidaNormal).get(0));
        assertEquals(List.of(), lineasDe(salidaDeErrores));
    }

    @Test
    @DisplayName("Caso 3. Dada la aplicación con sus diccionarios, cuando busco en un idioma del que no hay diccionario, entonces dice que no lo tiene")
    void buscarEnUnIdiomaNoSoportado() {
        // Given: no hay ningún proyecto de datos de élfico entre las dependencias

        // When
        int codigo = Aplicacion.ejecutar(new String[] { "melón", "ELF" });

        // Then
        assertEquals(Aplicacion.TERMINADA_BIEN, codigo);
        assertEquals(List.of("No tenemos diccionario de «ELF»."), lineasDe(salidaDeErrores));
        assertEquals(List.of(), lineasDe(salidaNormal));
    }

    @Test
    @DisplayName("Caso 4. Dada la aplicación con sus diccionarios, cuando la llamo sin argumentos, entonces explica cómo se usa")
    void llamadaIncorrecta() {
        // Given: una línea de comandos vacía

        // When
        int codigo = Aplicacion.ejecutar(new String[] {});

        // Then
        assertEquals(Aplicacion.TERMINADA_BIEN, codigo);
        assertEquals(List.of(
                "Uso incorrecto del comando. Debes proporcionar una palabra y un código de idioma.",
                "Ejemplo:",
                "    buscarPalabra melón ES"), lineasDe(salidaDeErrores));
        assertEquals(List.of(), lineasDe(salidaNormal));
    }

    @Test
    @DisplayName("Dada la aplicación con sus diccionarios, cuando busco una palabra inglesa en inglés, entonces el diccionario de inglés también está ensamblado")
    void elDiccionarioDeInglesTambienEsta() {
        // Given: «apple» solo está en el diccionario de inglés

        // When
        Aplicacion.ejecutar(new String[] { "apple", "EN" });

        // Then
        assertEquals("La palabra «apple» existe en el diccionario de inglés (EN).", lineasDe(salidaNormal).get(0));
    }

    @Test
    @DisplayName("Dado un diccionario que no se puede cargar, cuando arranco la aplicación, entonces se lo cuenta al usuario y termina con código de error")
    void siLosDiccionariosNoCarganLaAplicacionLoDiceYTerminaMal() {
        // Given: lo que pasaría con un fichero de diccionario mal formado
        Supplier<SuministradorDeDiccionarios> diccionariosEstropeados = () -> {
            throw new FicheroDeDiccionarioIncorrectoException("Diccionario de ES, línea 7: no hay palabra delante del '='");
        };

        // When
        int codigo = Aplicacion.ejecutar(new String[] { "melón", "ES" }, diccionariosEstropeados);

        // Then
        assertEquals(Aplicacion.NO_HA_PODIDO_ARRANCAR, codigo);
        assertEquals(List.of(
                "Algo ha fallado y no es culpa tuya: la aplicación no ha podido arrancar"
                        + " (Diccionario de ES, línea 7: no hay palabra delante del '=')",
                "Vuelve a intentarlo y, si se repite, contacta con soporte."), lineasDe(salidaDeErrores));
        assertEquals(List.of(), lineasDe(salidaNormal));
    }

}
