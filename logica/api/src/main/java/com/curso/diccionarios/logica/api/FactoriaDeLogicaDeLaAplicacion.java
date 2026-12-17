package com.curso.diccionarios.logica.api;

import java.util.List;
import java.util.ServiceLoader;

import com.curso.diccionarios.api.SuministradorDeDiccionarios;
import com.curso.diccionarios.ui.api.EntradaDelUsuario;
import com.curso.diccionarios.ui.api.SalidaAlUsuario;

/**
 * Crea la lógica de la aplicación entregándole lo que necesita para funcionar.
 *
 * Existe para que nadie tenga que nombrar la clase que implementa la lógica: quien la
 * necesita pide la factoría con {@link #localizar()} y le da las piezas. La
 * implementación se registra escribiendo el nombre completo de su factoría en
 * {@code META-INF/services/com.curso.diccionarios.logica.api.FactoriaDeLogicaDeLaAplicacion};
 * su clase necesita un constructor público sin argumentos.
 */
public interface FactoriaDeLogicaDeLaAplicacion {

    /**
     * Crea una lógica que recoge las búsquedas de esa entrada, las resuelve con ese
     * suministrador y cuenta los resultados por esa salida.
     *
     * La lógica usa las tres piezas tal y como se le dan: no las inicializa ni las cierra.
     */
    LogicaDeLaAplicacion crear(EntradaDelUsuario entrada, SalidaAlUsuario salida,
            SuministradorDeDiccionarios suministrador);

    /**
     * Entrega la factoría de la implementación que haya en el classpath.
     *
     * @throws IllegalStateException si no hay ninguna registrada o hay más de una:
     *         elegir entre varias dependería del orden del classpath.
     */
    static FactoriaDeLogicaDeLaAplicacion localizar() {
        List<FactoriaDeLogicaDeLaAplicacion> registradas = ServiceLoader.load(FactoriaDeLogicaDeLaAplicacion.class)
                .stream()
                .map(ServiceLoader.Provider::get)
                .toList();
        if (registradas.isEmpty()) {
            throw new IllegalStateException("No hay ninguna implementación de la lógica de la aplicación en el classpath");
        }
        if (registradas.size() > 1) {
            throw new IllegalStateException("Hay más de una implementación de la lógica de la aplicación en el classpath: "
                    + registradas.stream().map(factoria -> factoria.getClass().getName()).toList());
        }
        return registradas.get(0);
    }

}
