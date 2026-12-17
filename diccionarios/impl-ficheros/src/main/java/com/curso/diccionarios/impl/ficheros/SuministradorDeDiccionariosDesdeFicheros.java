package com.curso.diccionarios.impl.ficheros;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.ServiceLoader;

import com.curso.diccionarios.api.Diccionario;
import com.curso.diccionarios.api.SuministradorDeDiccionarios;

/**
 * Suministra los diccionarios que haya en ficheros de texto.
 *
 * Los lee todos al crearse. Así, si un fichero está mal, se sabe al arrancar y no
 * cuando a alguien se le ocurra buscar una palabra en ese idioma.
 */
public class SuministradorDeDiccionariosDesdeFicheros implements SuministradorDeDiccionarios {

    private final Map<String, Diccionario> diccionarios = new LinkedHashMap<>();

    /**
     * Usa todos los ficheros de diccionario que encuentre en el classpath.
     *
     * No hay que decirle cuáles: cada proyecto que trae un fichero lo registra como
     * {@link FicheroDeDiccionario} y el {@link ServiceLoader} de Java los localiza.
     */
    public SuministradorDeDiccionariosDesdeFicheros() {
        this(ServiceLoader.load(FicheroDeDiccionario.class));
    }

    /** Usa exactamente los ficheros que se le entregan, sin buscar ninguno más. */
    public SuministradorDeDiccionariosDesdeFicheros(Iterable<FicheroDeDiccionario> ficheros) {
        for (FicheroDeDiccionario fichero : ficheros) {
            String idioma = fichero.getIdioma();
            if (idioma == null || idioma.isBlank()) {
                throw new FicheroDeDiccionarioIncorrectoException(
                        "Hay un fichero de diccionario que no dice de qué idioma es: " + fichero.getClass().getName());
            }
            // Quedarse con uno de los dos sería elegir a ciegas: depende del orden del classpath
            if (diccionarios.containsKey(idioma)) {
                throw new FicheroDeDiccionarioIncorrectoException(
                        "Hay más de un fichero de diccionario para el idioma " + idioma);
            }
            diccionarios.put(idioma, new DiccionarioDesdeFichero(fichero));
        }
    }

    @Override
    public List<String> getIdiomasDisponibles() {
        try {
            return getIdiomasDisponibles2();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean tienesDiccionarioDe(String idioma) {
        try {
            return tienesDiccionarioDe2(idioma);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<Diccionario> getDiccionarioDe(String idioma) {
        try {
            return getDiccionarioDe2(idioma);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }



    @Override
    public List<String> getIdiomasDisponibles2() throws Exception {
        return List.copyOf(diccionarios.keySet());
    }

    @Override
    public boolean tienesDiccionarioDe2(String idioma) throws Exception {
        return diccionarios.containsKey(idioma);
    }

    @Override
    public Optional<Diccionario> getDiccionarioDe2(String idioma) throws Exception {
        return Optional.ofNullable(diccionarios.get(idioma));
    }

}
