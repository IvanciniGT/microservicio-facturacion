package com.curso.diccionarios.impl.ficheros;

import java.util.List;
import java.util.Map;

import com.curso.diccionarios.api.Diccionario;
import com.curso.diccionarios.api.pruebas.PruebasDeContratoDeDiccionario;

/** El diccionario leído de fichero cumple el contrato de cualquier diccionario. */
class DiccionarioDesdeFicheroTest extends PruebasDeContratoDeDiccionario {

    @Override
    protected Diccionario crearDiccionario(String idioma, Map<String, List<String>> palabras) {
        return new DiccionarioDesdeFichero(FicheroDeDiccionarioEnMemoria.conPalabras(idioma, palabras));
    }

}
