package com.curso.diccionarios.logica.api.pruebas;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.curso.diccionarios.api.Diccionario;
import com.curso.diccionarios.api.SuministradorDeDiccionarios;

/**
 * Doble de prueba del suministrador (un FAKE): funciona de verdad, pero con los
 * diccionarios metidos en memoria en vez de leídos de ningún sitio.
 *
 * Como funciona de verdad, también tiene que cumplir el contrato de
 * {@code diccionarios-api}: este módulo le pasa esas pruebas de contrato, para que
 * la lógica no se pruebe contra un suministrador que se comporta como ninguno real.
 */
public final class SuministradorDeDiccionariosEnMemoria implements SuministradorDeDiccionarios {

    private final Map<String, Diccionario> diccionarios = new LinkedHashMap<>();

    /** Recibe los diccionarios como idioma → palabra → significados. */
    public SuministradorDeDiccionariosEnMemoria(Map<String, Map<String, List<String>>> contenido) {
        contenido.forEach((idioma, palabras) -> diccionarios.put(idioma, new DiccionarioEnMemoria(idioma, palabras)));
    }

    @Override
    public List<String> getIdiomasDisponibles() {
        return List.copyOf(diccionarios.keySet());
    }

    @Override
    public boolean tienesDiccionarioDe(String idioma) {
        return diccionarios.containsKey(idioma);
    }

    @Override
    public Optional<Diccionario> getDiccionarioDe(String idioma) {
        return Optional.ofNullable(diccionarios.get(idioma));
    }

    /** El diccionario que entrega este suministrador. */
    public static final class DiccionarioEnMemoria implements Diccionario {

        private final String idioma;
        private final Map<String, List<String>> palabras = new LinkedHashMap<>();

        public DiccionarioEnMemoria(String idioma, Map<String, List<String>> palabras) {
            this.idioma = idioma;
            palabras.forEach((palabra, significados) -> this.palabras.put(palabra, List.copyOf(significados)));
        }

        @Override
        public String getIdioma() {
            return idioma;
        }

        @Override
        public boolean existe(String palabra) {
            return palabras.containsKey(palabra);
        }

        @Override
        public Optional<List<String>> getSignificados(String palabra) {
            return Optional.ofNullable(palabras.get(palabra));
        }

    }

}
