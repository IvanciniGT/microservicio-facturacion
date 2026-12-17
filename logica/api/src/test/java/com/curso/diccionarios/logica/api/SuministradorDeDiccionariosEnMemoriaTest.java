package com.curso.diccionarios.logica.api;

import java.util.List;
import java.util.Map;

import com.curso.diccionarios.api.SuministradorDeDiccionarios;
import com.curso.diccionarios.api.pruebas.PruebasDeContratoDeSuministradorDeDiccionarios;
import com.curso.diccionarios.logica.api.pruebas.SuministradorDeDiccionariosEnMemoria;

/** El suministrador en memoria con el que se prueba la lógica cumple el contrato de cualquier suministrador. */
class SuministradorDeDiccionariosEnMemoriaTest extends PruebasDeContratoDeSuministradorDeDiccionarios {

    @Override
    protected SuministradorDeDiccionarios crearSuministrador(Map<String, Map<String, List<String>>> diccionarios) {
        return new SuministradorDeDiccionariosEnMemoria(diccionarios);
    }

}
