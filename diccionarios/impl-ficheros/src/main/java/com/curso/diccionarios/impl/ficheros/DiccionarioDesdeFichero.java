package com.curso.diccionarios.impl.ficheros;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.curso.diccionarios.api.Diccionario;

/**
 * Un diccionario cuyo contenido se leyó de un fichero.
 *
 * El fichero se lee entero una sola vez, al crearlo: a partir de ahí todas las
 * consultas se contestan de memoria y el diccionario ya no cambia.
 */
final class DiccionarioDesdeFichero implements Diccionario {

    private final String idioma;
    private final Map<String, List<String>> palabras;

    DiccionarioDesdeFichero(FicheroDeDiccionario fichero) {
        this.idioma = fichero.getIdioma();
        this.palabras = LectorDeFicherosDeDiccionario.leer(fichero);
    }

    @Override
    public String getIdioma() {
        return idioma;
    }

    @Override
    public boolean existe(String palabra) {
        try {
            return existe2(palabra);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Optional<List<String>> getSignificados(String palabra) {
        try {
            return getSignificados2(palabra);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }


    @Override
    public boolean existe2(String palabra) throws Exception {
        return palabras.containsKey(palabra);
    }

    @Override
    public Optional<List<String>> getSignificados2(String palabra) throws Exception {
        // Las listas son inmutables desde que se leen, así que se pueden entregar tal cual
        return Optional.ofNullable(palabras.get(palabra));
    }

}
