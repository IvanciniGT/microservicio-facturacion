package com.curso.diccionarios.ui.api;

/**
 * Lo que ha dado el usuario no llega a ser una búsqueda: falta la palabra, falta el
 * idioma, sobra algo...
 *
 * Es comprobada a propósito: que el usuario se equivoque no es un accidente sino algo
 * que va a pasar, así que quien pide una búsqueda está obligado a decidir qué hace
 * cuando pase.
 */
public class EntradaIncorrectaException extends Exception {

    private static final long serialVersionUID = 1L;

    public EntradaIncorrectaException(String mensaje) {
        super(mensaje);
    }

}
