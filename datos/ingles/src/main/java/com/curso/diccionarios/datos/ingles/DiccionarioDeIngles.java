package com.curso.diccionarios.datos.ingles;

import java.io.InputStream;

import com.curso.diccionarios.impl.ficheros.FicheroDeDiccionario;

/**
 * El diccionario de inglés que publica este proyecto.
 *
 * Nadie la instancia a mano: está registrada en META-INF/services y la encuentra
 * diccionarios-impl-ficheros con ServiceLoader. Por eso necesita el constructor
 * público sin argumentos que Java le pone por defecto.
 */
public class DiccionarioDeIngles implements FicheroDeDiccionario {

    static final String IDIOMA = "EN";

    // Con la barra inicial la ruta es absoluta en el classpath; sin ella se buscaría en el paquete de esta clase
    private static final String FICHERO = "/diccionario.en.txt";

    @Override
    public String getIdioma() {
        return IDIOMA;
    }

    @Override
    public InputStream abrir() {
        return getClass().getResourceAsStream(FICHERO);
    }

}
