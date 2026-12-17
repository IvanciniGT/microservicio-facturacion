package com.curso.diccionarios.api;

import java.util.List;
import java.util.Optional;

public interface Diccionario {

    String getIdioma();

    @Deprecated(since = "1.1.0", forRemoval = true) 
    boolean existe(String palabra) ;

    default boolean existe2(String palabra) throws Exception{
        return existe(palabra);
    }


    /**
     * Devuelve un Optional vacío si la palabra no existe en el diccionario.
     *
     * El Optional está para cerrar el contrato: sin él, una implementación podría
     * devolver null, otra una lista vacía y otra lanzar una excepción, y cambiar
     * una por otra alteraría el comportamiento de quien las usa (Liskov).
     */
    @Deprecated(since = "1.1.0", forRemoval = true) 
    Optional<List<String>> getSignificados(String palabra);

    default Optional<List<String>> getSignificados2(String palabra) throws Exception{ // JAVA 1.9 métodos default en interfaces... ESTAN NO PARA METER CODIGO COMUN
        return getSignificados(palabra);                                              // Asegura que no jodo un contrato
    }

}
