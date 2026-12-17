package com.curso.diccionarios.impl.ficheros;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.curso.diccionarios.api.SuministradorDeDiccionarios;
import com.curso.diccionarios.api.pruebas.PruebasDeContratoDeSuministradorDeDiccionarios;

/** El suministrador desde ficheros cumple el contrato de cualquier suministrador. */
class SuministradorDeDiccionariosDesdeFicherosTest extends PruebasDeContratoDeSuministradorDeDiccionarios {

    @Override
    protected SuministradorDeDiccionarios crearSuministrador(Map<String, Map<String, List<String>>> diccionarios) {
        List<FicheroDeDiccionario> ficheros = new ArrayList<>();
        diccionarios.forEach((idioma, palabras) -> ficheros
                .add(FicheroDeDiccionarioEnMemoria.conPalabras(idioma, palabras)));
        return new SuministradorDeDiccionariosDesdeFicheros(ficheros);
    }

}
