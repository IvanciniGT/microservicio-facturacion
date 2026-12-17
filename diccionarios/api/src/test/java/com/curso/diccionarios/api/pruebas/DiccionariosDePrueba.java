package com.curso.diccionarios.api.pruebas;

import java.util.List;
import java.util.Map;

/**
 * Los datos con los que las pruebas de contrato piden que se monte cada implementación.
 *
 * Las palabras están elegidas para no prejuzgar nada que el contrato no diga todavía:
 * no hay dos que se diferencien solo en mayúsculas o en acentos, y ninguna prueba
 * busca una palabra escrita de forma distinta a como se cargó.
 */
public final class DiccionariosDePrueba {

    public static final String ESPANOL = "ES";
    public static final String INGLES = "EN";
    public static final String IDIOMA_SIN_DICCIONARIO = "ELF";

    /** No está en ningún diccionario. */
    public static final String PALABRA_INEXISTENTE = "archilococo";

    /** Está en los dos diccionarios, con significados distintos: delata a quien los mezcle. */
    public static final String PALABRA_EN_AMBOS_IDIOMAS = "pie";

    public static final String PALABRA_SOLO_EN_ESPANOL = "manzana";
    public static final String PALABRA_SOLO_EN_INGLES = "apple";

    public static final Map<String, List<String>> PALABRAS_EN_ESPANOL = Map.of(
            "melón", List.of(
                    "Fruto grande, redondeado y de pulpa jugosa, generalmente con cáscara verde o amarilla.",
                    "Persona con pocas luces."),
            "manzana", List.of(
                    "Fruto del manzano."),
            "pie", List.of(
                    "Extremidad de la pierna que sirve para sostener el cuerpo y andar.",
                    "Base o parte en que se apoya algo.",
                    "Medida de longitud."));

    public static final Map<String, List<String>> PALABRAS_EN_INGLES = Map.of(
            "apple", List.of(
                    "The round fruit of a tree of the rose family."),
            "pie", List.of(
                    "A baked dish of fruit, or meat and vegetables, with a top and base of pastry."));

    public static final Map<String, Map<String, List<String>>> DICCIONARIOS = Map.of(
            ESPANOL, PALABRAS_EN_ESPANOL,
            INGLES, PALABRAS_EN_INGLES);

    private DiccionariosDePrueba() {
    }

}
