package com.curso.diccionarios.impl.ficheros;

import java.io.InputStream;

/**
 * Un diccionario publicado como lo publicaría un proyecto de datos: con su fichero en
 * el classpath y registrado en META-INF/services. Solo existe en las pruebas.
 */
public class FicheroDeDiccionarioDePruebas implements FicheroDeDiccionario {

    static final String IDIOMA = "PRUEBAS";

    @Override
    public String getIdioma() {
        return IDIOMA;
    }

    @Override
    public InputStream abrir() {
        return getClass().getResourceAsStream("/diccionarios/pruebas.txt");
    }

}
