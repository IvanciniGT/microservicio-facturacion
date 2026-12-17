package com.curso.diccionarios.ui.api;

/** Lo que el usuario quiere buscar: una palabra en el diccionario de un idioma. */
public record Busqueda(String palabra, String idioma) {
}

// Los recors que aparecen en java 15 -> LTS 17
// ofrecen una forma COMPACTA de definir clases inmutables.
// El código equivalente en java tradicional sería:
//
// public final class Busqueda {
//     private final String miPalabra;
//     private final String miIdioma;
//
//     public Busqueda(String palabra, String idioma) {
//         this.miPalabra = palabra;
//         this.miIdioma = idioma;
//     }
//
//     public String palabra() {
//         return miPalabra;
//     }
//
//     public String idioma() {
//         return miIdioma;
//     }
// }