package com.curso.diccionarios.ui.api;

import java.util.List;

/**
 * Por dónde se le cuenta al usuario el resultado de lo que ha pedido.
 *
 * Hay un método por cada cosa que puede pasar, y no un «mostrar(texto)» genérico:
 * así quien decide QUÉ ha pasado no decide CÓMO se dice, y la misma lógica sirve para
 * una consola, una ventana o una página web.
 */
public interface SalidaAlUsuario {

    /** La palabra existe en el diccionario del idioma, y estos son sus significados. */
    void mostrarSignificados(String palabra, String idioma, List<String> significados);

    /** Hay diccionario del idioma, pero la palabra no está en él. */
    void mostrarPalabraNoEncontrada(String palabra, String idioma);

    /** No hay diccionario de ese idioma. */
    void mostrarIdiomaNoSoportado(String idioma);

    /** El usuario no ha pedido las cosas como hay que pedirlas: toca explicarle cómo. */
    void mostrarUsoIncorrecto();

    /** Ha fallado algo que no es culpa del usuario ni puede arreglar él. */
    void mostrarErrorInesperado(String mensaje);

}
