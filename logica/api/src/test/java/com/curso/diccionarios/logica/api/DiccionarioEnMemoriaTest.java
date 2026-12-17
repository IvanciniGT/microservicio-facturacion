package com.curso.diccionarios.logica.api;

import java.util.List;
import java.util.Map;

import com.curso.diccionarios.api.Diccionario;
import com.curso.diccionarios.api.pruebas.PruebasDeContratoDeDiccionario;
import com.curso.diccionarios.logica.api.pruebas.SuministradorDeDiccionariosEnMemoria.DiccionarioEnMemoria;

/**
 * El diccionario en memoria con el que se prueba la lógica cumple el contrato de
 * cualquier diccionario. Si no, las pruebas de la lógica darían por bueno un
 * comportamiento que ningún diccionario real tiene.
 */
class DiccionarioEnMemoriaTest extends PruebasDeContratoDeDiccionario {

    @Override
    protected Diccionario crearDiccionario(String idioma, Map<String, List<String>> palabras) {
        return new DiccionarioEnMemoria(idioma, palabras);
    }

}
