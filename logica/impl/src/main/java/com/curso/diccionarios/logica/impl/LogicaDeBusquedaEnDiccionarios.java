package com.curso.diccionarios.logica.impl;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;

import com.curso.diccionarios.api.Diccionario;
import com.curso.diccionarios.api.SuministradorDeDiccionarios;
import com.curso.diccionarios.logica.api.LogicaDeLaAplicacion;
import com.curso.diccionarios.ui.api.Busqueda;
import com.curso.diccionarios.ui.api.EntradaDelUsuario;
import com.curso.diccionarios.ui.api.EntradaIncorrectaException;
import com.curso.diccionarios.ui.api.SalidaAlUsuario;

/**
 * Atiende cada búsqueda en tres tiempos: recogerla, resolverla y contar el resultado.
 *
 * Solo conoce interfaces: no sabe si las búsquedas llegan por consola ni si los
 * diccionarios están en ficheros. Las tres piezas se las dan hechas al crearla.
 */
final class LogicaDeBusquedaEnDiccionarios implements LogicaDeLaAplicacion {

    private final EntradaDelUsuario entrada;
    private final SalidaAlUsuario salida;
    private final SuministradorDeDiccionarios suministrador;

    LogicaDeBusquedaEnDiccionarios(EntradaDelUsuario entrada, SalidaAlUsuario salida,
            SuministradorDeDiccionarios suministrador) {
        // Mejor fallar aquí, al montar la aplicación, que con un NullPointerException en la primera búsqueda
        this.entrada = Objects.requireNonNull(entrada, "La lógica necesita una entrada del usuario");
        this.salida = Objects.requireNonNull(salida, "La lógica necesita una salida al usuario");
        this.suministrador = Objects.requireNonNull(suministrador, "La lógica necesita un suministrador de diccionarios");
    }

    @Override
    public boolean nuevaBusqueda() {
        Optional<Busqueda> busqueda;
        try {
            busqueda = entrada.siguienteBusqueda();
        } catch (EntradaIncorrectaException e) {
            salida.mostrarUsoIncorrecto();
            return true;
        }
        if (busqueda.isEmpty()) {
            return false;
        }
        resolver(busqueda.get()).accept(salida);
        return true;
    }

    /**
     * Decide qué hay que contarle al usuario, sin contárselo todavía.
     *
     * Resolver y mostrar van separados para que el «si falla, es un error inesperado»
     * cubra solo a los diccionarios: un fallo de la salida no debe acabar en otro
     * intento de escribir por esa misma salida.
     */
    private Consumer<SalidaAlUsuario> resolver(Busqueda busqueda) {
        String palabra = busqueda.palabra();
        String idioma = busqueda.idioma();
        try {
            Optional<Diccionario> diccionario = suministrador.getDiccionarioDe(idioma);
            if (diccionario.isEmpty()) {
                return salida -> salida.mostrarIdiomaNoSoportado(idioma); // :: java.util.function
            }
            Optional<List<String>> significados = diccionario.get().getSignificados(palabra);
            if (significados.isEmpty()) {
                // Se le vuelve a preguntar para no decir «no existe» de una palabra que el diccionario dice tener
                if (diccionario.get().existe(palabra)) {
                    return errorInesperado("el diccionario de " + idioma + " dice que la palabra «" + palabra
                            + "» existe, pero no entrega sus significados");
                }
                return salida -> salida.mostrarPalabraNoEncontrada(palabra, idioma);
            }
            if (significados.get().isEmpty()) {
                return errorInesperado("el diccionario de " + idioma + " tiene la palabra «" + palabra
                        + "» sin ningún significado");
            }
            List<String> encontrados = List.copyOf(significados.get());
            return salida -> salida.mostrarSignificados(palabra, idioma, encontrados);
        } catch (RuntimeException e) {
            // Los diccionarios son de otro: si fallan, el usuario tiene que enterarse y la aplicación seguir en pie
            return errorInesperado("no se han podido consultar los diccionarios ("
                    + (e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName()) + ")");
        }
    }

    private static Consumer<SalidaAlUsuario> errorInesperado(String mensaje) {
        return salida -> salida.mostrarErrorInesperado(mensaje);
    }

}
