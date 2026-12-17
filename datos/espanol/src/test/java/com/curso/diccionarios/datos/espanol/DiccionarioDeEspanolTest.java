package com.curso.diccionarios.datos.espanol;

import com.curso.diccionarios.impl.ficheros.formato.PruebasDeContratoDeFicheroDeDiccionario;

/**
 * Las pruebas de contrato de diccionarios-impl-ficheros, ejecutadas contra el
 * diccionario de español: que está registrado y que su fichero cumple el formato.
 */
class DiccionarioDeEspanolTest extends PruebasDeContratoDeFicheroDeDiccionario {

    @Override
    protected String idiomaDelDiccionario() {
        return DiccionarioDeEspanol.IDIOMA;
    }

}
