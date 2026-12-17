package com.curso.diccionarios.logica.api;

/**
 * Lo que la aplicación sabe hacer: atender búsquedas de palabras.
 *
 * No recibe ni la palabra ni el idioma, y no devuelve los significados: de dónde llega
 * lo que se busca y cómo se enseña el resultado es asunto de la interfaz de usuario,
 * que la implementación ya conoce. Así quien arranca la aplicación solo tiene que
 * decir «atiende otra búsqueda», sea por consola, por ventana o por web.
 */
public interface LogicaDeLaAplicacion {

    /**
     * Atiende la siguiente búsqueda del usuario, de principio a fin: la recoge, busca
     * la palabra y le cuenta el resultado, sea el que sea (significados, palabra que
     * no existe, idioma sin diccionario o petición mal hecha).
     *
     * @return true si había una búsqueda que atender, aunque acabara mal; false si el
     *         usuario ya no quería buscar nada más. Quien llama puede repetir mientras
     *         devuelva true, sin saber si las búsquedas son una o muchas.
     */
    boolean nuevaBusqueda();

}
