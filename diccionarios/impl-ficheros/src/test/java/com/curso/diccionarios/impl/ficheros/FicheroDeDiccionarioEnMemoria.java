package com.curso.diccionarios.impl.ficheros;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Un fichero de diccionario que no está en disco: lo que haría falta escribir, ya escrito. */
final class FicheroDeDiccionarioEnMemoria implements FicheroDeDiccionario {

    private final String idioma;
    private final byte[] contenido;

    private FicheroDeDiccionarioEnMemoria(String idioma, byte[] contenido) {
        this.idioma = idioma;
        this.contenido = contenido;
    }

    static FicheroDeDiccionarioEnMemoria conTexto(String idioma, String texto) {
        return conBytes(idioma, texto.getBytes(StandardCharsets.UTF_8));
    }

    static FicheroDeDiccionarioEnMemoria conBytes(String idioma, byte[] contenido) {
        return new FicheroDeDiccionarioEnMemoria(idioma, contenido);
    }

    /** Escribe las palabras en el formato del README, una por línea. */
    static FicheroDeDiccionarioEnMemoria conPalabras(String idioma, Map<String, List<String>> palabras) {
        String texto = palabras.entrySet().stream()
                .map(palabra -> palabra.getKey() + "=" + String.join("|", palabra.getValue()))
                .collect(Collectors.joining("\n"));
        return conTexto(idioma, texto);
    }

    @Override
    public String getIdioma() {
        return idioma;
    }

    @Override
    public InputStream abrir() {
        return new ByteArrayInputStream(contenido);
    }

}
