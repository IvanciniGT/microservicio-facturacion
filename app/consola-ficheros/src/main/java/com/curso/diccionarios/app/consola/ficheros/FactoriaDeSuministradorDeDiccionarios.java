package com.curso.diccionarios.app.consola.ficheros;

import com.curso.diccionarios.api.SuministradorDeDiccionarios;
import com.curso.diccionarios.impl.ficheros.SuministradorDeDiccionariosDesdeFicheros;

/**
 * Solo existe para decidir QUÉ suministrador de diccionarios usa esta aplicación.
 *
 * Es el único sitio donde se nombra la implementación: el resto de la aplicación solo
 * conoce la interfaz. Cambiar de ficheros a otra cosa es cambiar esta clase y nada más.
 */
final class FactoriaDeSuministradorDeDiccionarios {

    private FactoriaDeSuministradorDeDiccionarios() {
    }

    /** Al crearlo lee todos los diccionarios que haya en el classpath: si alguno está mal, falla aquí. */
    static SuministradorDeDiccionarios crear() {
        return new SuministradorDeDiccionariosDesdeFicheros();
    }

}
