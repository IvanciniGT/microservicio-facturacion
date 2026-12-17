package com.curso.diccionarios.logica.impl;

import com.curso.diccionarios.api.SuministradorDeDiccionarios;
import com.curso.diccionarios.logica.api.FactoriaDeLogicaDeLaAplicacion;
import com.curso.diccionarios.logica.api.LogicaDeLaAplicacion;
import com.curso.diccionarios.ui.api.EntradaDelUsuario;
import com.curso.diccionarios.ui.api.SalidaAlUsuario;

/**
 * La puerta de entrada a esta implementación, y lo único público que tiene.
 *
 * Está registrada en META-INF/services para que se localice sola: nadie de fuera
 * necesita, ni puede, nombrar la clase que implementa la lógica.
 */
public class FactoriaDeLogicaDeBusquedaEnDiccionarios implements FactoriaDeLogicaDeLaAplicacion {

    @Override
    public LogicaDeLaAplicacion crear(EntradaDelUsuario entrada, SalidaAlUsuario salida,
            SuministradorDeDiccionarios suministrador) {
        return new LogicaDeBusquedaEnDiccionarios(entrada, salida, suministrador);
    }

}
