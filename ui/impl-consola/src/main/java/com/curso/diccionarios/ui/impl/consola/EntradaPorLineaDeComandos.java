package com.curso.diccionarios.ui.impl.consola;

import java.util.Optional;

import com.curso.diccionarios.ui.api.Busqueda;
import com.curso.diccionarios.ui.api.EntradaDelUsuario;
import com.curso.diccionarios.ui.api.EntradaIncorrectaException;

/**
 * La búsqueda viene en los argumentos con los que se arrancó la aplicación:
 * la palabra y el código de idioma, en ese orden.
 *
 * Como una línea de comandos solo se escribe una vez, entrega una única búsqueda
 * (o un único error) y a partir de ahí contesta que no hay más.
 */
public class EntradaPorLineaDeComandos implements EntradaDelUsuario {

    private static final int ARGUMENTOS_ESPERADOS = 2;

    private String[] argumentos;
    private boolean yaEntregada;

    @Override
    public void inicializar(String[] argumentos) {
        // Sin argumentos y con «null» es lo mismo para el usuario: no ha pedido nada
        this.argumentos = argumentos == null ? new String[0] : argumentos.clone();
        this.yaEntregada = false;
    }

    @Override
    public Optional<Busqueda> siguienteBusqueda() throws EntradaIncorrectaException {
        if (argumentos == null) {
            // No es un despiste del usuario sino de quien monta la aplicación: que se note
            throw new IllegalStateException("Hay que llamar a inicializar() antes de pedir una búsqueda");
        }
        if (yaEntregada) {
            return Optional.empty();
        }
        // Se marca antes de validar: una línea de comandos incorrecta tampoco se puede volver a leer
        yaEntregada = true;
        if (argumentos.length != ARGUMENTOS_ESPERADOS) {
            throw new EntradaIncorrectaException("Se esperaban " + ARGUMENTOS_ESPERADOS
                    + " argumentos (palabra e idioma) y han llegado " + argumentos.length);
        }
        String palabra = argumentos[0];
        String idioma = argumentos[1];
        if (palabra == null || palabra.isBlank()) {
            throw new EntradaIncorrectaException("La palabra está vacía");
        }
        if (idioma == null || idioma.isBlank()) {
            throw new EntradaIncorrectaException("El idioma está vacío");
        }
        return Optional.of(new Busqueda(palabra, idioma));
    }

}
