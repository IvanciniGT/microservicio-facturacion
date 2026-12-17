package com.curso.diccionarios.datos.ingles;

import com.curso.diccionarios.impl.ficheros.formato.PruebasDeContratoDeFicheroDeDiccionario;

/**
 * Las pruebas de contrato de diccionarios-impl-ficheros, ejecutadas contra el
 * diccionario de inglés: que está registrado y que su fichero cumple el formato.
 */
class DiccionarioDeInglesTest extends PruebasDeContratoDeFicheroDeDiccionario {

    @Override
    protected String idiomaDelDiccionario() {
        return DiccionarioDeIngles.IDIOMA;
    }

}
