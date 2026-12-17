package com.curso.diccionarios.ui.api;

import java.util.Optional;

/**
 * Por dónde llega lo que el usuario quiere buscar.
 *
 * Está separada de {@link SalidaAlUsuario} porque son dos cosas que pueden cambiar por
 * su cuenta: de dónde salen las búsquedas y cómo se enseñan los resultados.
 *
 * Quien la usa no sabe, ni debe saber, si las búsquedas vienen de los argumentos con
 * los que se arrancó la aplicación (una sola) o de una conversación con el usuario
 * (las que quiera hacer). Por eso se piden de una en una hasta que no quedan: el mismo
 * bucle sirve para los dos casos.
 */
public interface EntradaDelUsuario {

    /**
     * Recibe los argumentos con los que se arrancó la aplicación.
     *
     * Se llama una sola vez, antes de pedir ninguna búsqueda. Cada implementación hace
     * con ellos lo que necesite; puede que nada. Aquí no se juzga si son correctos: si
     * no lo son, se dirá al pedir la búsqueda.
     */
    void inicializar(String[] argumentos);

    /**
     * Entrega la siguiente búsqueda que quiere hacer el usuario, o un Optional vacío
     * si ya no quiere hacer ninguna más.
     *
     * @throws EntradaIncorrectaException si lo que ha dado el usuario no es una búsqueda.
     *         Se puede seguir pidiendo después: una entrada incorrecta no cierra la entrada.
     */
    Optional<Busqueda> siguienteBusqueda() throws EntradaIncorrectaException;

}
