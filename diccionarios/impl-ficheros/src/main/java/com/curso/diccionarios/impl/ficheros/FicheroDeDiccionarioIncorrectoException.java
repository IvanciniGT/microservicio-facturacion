package com.curso.diccionarios.impl.ficheros;

/**
 * Un fichero de diccionario no se puede usar: no cumple el formato, no se puede
 * leer o choca con otro.
 *
 * No es comprobada porque quien usa los diccionarios no puede hacer nada por
 * arreglarlo: hay que corregir el fichero y volver a arrancar.
 */
public class FicheroDeDiccionarioIncorrectoException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public FicheroDeDiccionarioIncorrectoException(String mensaje) {
        super(mensaje);
    }

    public FicheroDeDiccionarioIncorrectoException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }

}
