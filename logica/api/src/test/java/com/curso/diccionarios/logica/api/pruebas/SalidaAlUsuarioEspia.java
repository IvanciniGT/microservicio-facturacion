package com.curso.diccionarios.logica.api.pruebas;

import java.util.ArrayList;
import java.util.List;

import com.curso.diccionarios.ui.api.SalidaAlUsuario;

/**
 * Doble de prueba de la salida (un SPY): no enseña nada a nadie, solo apunta, en orden,
 * todo lo que se le ha pedido mostrar, para que la prueba lo pueda revisar después.
 */
public final class SalidaAlUsuarioEspia implements SalidaAlUsuario {

    /** Cada cosa que se puede mostrar al usuario, con los datos con los que se pidió. */
    public sealed interface Mensaje {
    }

    public record Significados(String palabra, String idioma, List<String> significados) implements Mensaje {
    }

    public record PalabraNoEncontrada(String palabra, String idioma) implements Mensaje {
    }

    public record IdiomaNoSoportado(String idioma) implements Mensaje {
    }

    public record UsoIncorrecto() implements Mensaje {
    }

    public record ErrorInesperado(String mensaje) implements Mensaje {
    }

    private final List<Mensaje> mostrados = new ArrayList<>();

    public List<Mensaje> mensajesMostrados() {
        return List.copyOf(mostrados);
    }

    @Override
    public void mostrarSignificados(String palabra, String idioma, List<String> significados) {
        mostrados.add(new Significados(palabra, idioma, List.copyOf(significados)));
    }

    @Override
    public void mostrarPalabraNoEncontrada(String palabra, String idioma) {
        mostrados.add(new PalabraNoEncontrada(palabra, idioma));
    }

    @Override
    public void mostrarIdiomaNoSoportado(String idioma) {
        mostrados.add(new IdiomaNoSoportado(idioma));
    }

    @Override
    public void mostrarUsoIncorrecto() {
        mostrados.add(new UsoIncorrecto());
    }

    @Override
    public void mostrarErrorInesperado(String mensaje) {
        mostrados.add(new ErrorInesperado(mensaje));
    }

}
