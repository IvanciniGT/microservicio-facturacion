package com.curso.diccionarios.api;

import java.util.List;
import java.util.Optional;

public interface SuministradorDeDiccionarios {

    @Deprecated(since="1.1.0", forRemoval=true  ) 
    List<String> getIdiomasDisponibles();
    default List<String> getIdiomasDisponibles2() throws Exception {
        return getIdiomasDisponibles();
    }

    @Deprecated(since="1.1.0", forRemoval=true) 
    boolean tienesDiccionarioDe(String idioma);
    default boolean tienesDiccionarioDe2(String idioma) throws Exception {
        return tienesDiccionarioDe(idioma);
    }

    /**
     * Devuelve un Optional vacío si no hay diccionario de ese idioma.
     *
     * Mismo motivo que en {@link Diccionario#getSignificados(String)}: que todas
     * las implementaciones respondan igual cuando no pueden entregar lo pedido.
     */
    @Deprecated(since="1.1.0", forRemoval=true) 
    Optional<Diccionario> getDiccionarioDe(String idioma);

    default Optional<Diccionario> getDiccionarioDe2(String idioma) throws Exception {
        return getDiccionarioDe(idioma);
    }

}
