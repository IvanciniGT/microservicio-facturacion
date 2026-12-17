package com.curso.diccionarios.impl.ficheros;

import com.curso.diccionarios.impl.ficheros.formato.PruebasDeContratoDeFicheroDeDiccionario;

/**
 * Las pruebas de contrato que se exportan, ejecutadas aquí contra el diccionario de
 * pruebas: es justo lo que hará cada proyecto de datos con el suyo.
 */
class DiccionarioDePruebasPublicadoTest extends PruebasDeContratoDeFicheroDeDiccionario {

    @Override
    protected String idiomaDelDiccionario() {
        return FicheroDeDiccionarioDePruebas.IDIOMA;
    }

}
