package com.curso.diccionarios.logica.api.pruebas;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Optional;

import com.curso.diccionarios.ui.api.Busqueda;
import com.curso.diccionarios.ui.api.EntradaDelUsuario;
import com.curso.diccionarios.ui.api.EntradaIncorrectaException;

/**
 * Doble de prueba de la entrada (un STUB): no hay usuario, solo una lista de lo que
 * «el usuario» va a ir pidiendo, decidida de antemano por la prueba.
 *
 * Además cuenta cuántas veces se le ha pedido una búsqueda, para poder comprobar que
 * la lógica no se salta ninguna ni consume de más.
 */
public final class EntradaDelUsuarioProgramada implements EntradaDelUsuario {

    /** Marca en la lista el sitio donde el usuario pide algo que no es una búsqueda. */
    private static final Object ENTRADA_INCORRECTA = new Object();

    private final Deque<Object> pendientes = new ArrayDeque<>();
    private int vecesPedida;

    public EntradaDelUsuarioProgramada queBusca(String palabra, String idioma) {
        pendientes.add(new Busqueda(palabra, idioma));
        return this;
    }

    public EntradaDelUsuarioProgramada quePideAlgoIncorrecto() {
        pendientes.add(ENTRADA_INCORRECTA);
        return this;
    }

    public int vecesQueSeHaPedidoUnaBusqueda() {
        return vecesPedida;
    }

    @Override
    public void inicializar(String[] argumentos) {
        // Lo que va a pedir el usuario ya lo ha decidido la prueba: los argumentos no pintan nada
    }

    @Override
    public Optional<Busqueda> siguienteBusqueda() throws EntradaIncorrectaException {
        vecesPedida++;
        Object siguiente = pendientes.poll();
        if (siguiente == null) {
            return Optional.empty();
        }
        if (siguiente == ENTRADA_INCORRECTA) {
            throw new EntradaIncorrectaException("Entrada incorrecta programada por la prueba");
        }
        return Optional.of((Busqueda) siguiente);
    }

}
