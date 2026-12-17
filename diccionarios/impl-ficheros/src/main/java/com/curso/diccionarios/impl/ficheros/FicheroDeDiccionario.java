package com.curso.diccionarios.impl.ficheros;

import java.io.IOException;
import java.io.InputStream;

/**
 * Un fichero de diccionario que alguien pone a disposición de esta implementación.
 *
 * Es el punto de enganche para quien publique un diccionario. Los ficheros se
 * localizan solos con {@link java.util.ServiceLoader}: el proyecto que trae el
 * fichero implementa esta interfaz (con constructor público sin argumentos) y la
 * registra escribiendo el nombre completo de su clase en
 * {@code META-INF/services/com.curso.diccionarios.impl.ficheros.FicheroDeDiccionario}.
 * Con tener su jar en el classpath basta; aquí no hay que tocar nada.
 */
public interface FicheroDeDiccionario {

    String getIdioma();

    /**
     * Abre el fichero, que debe cumplir el formato descrito en el README.
     * Quien lo abre es quien lo cierra.
     */
    InputStream abrir() throws IOException;

}
