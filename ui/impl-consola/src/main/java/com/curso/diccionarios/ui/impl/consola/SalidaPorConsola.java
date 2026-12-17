package com.curso.diccionarios.ui.impl.consola;

import java.io.PrintStream;
import java.util.List;
import java.util.Locale;

import com.curso.diccionarios.ui.api.SalidaAlUsuario;

/**
 * Le cuenta al usuario el resultado escribiendo en la consola.
 *
 * Los resultados van por la salida normal y los problemas por la de errores, para que
 * quien encadene el comando con otros («buscarPalabra melón ES | ...») no reciba un
 * mensaje de error mezclado con los significados.
 */
public class SalidaPorConsola implements SalidaAlUsuario {

    private static final Locale ESPANOL = Locale.forLanguageTag("es");

    private final PrintStream resultados;
    private final PrintStream problemas;

    public SalidaPorConsola() {
        this(System.out, System.err);
    }

    public SalidaPorConsola(PrintStream resultados, PrintStream problemas) {
        this.resultados = resultados;
        this.problemas = problemas;
    }

    @Override
    public void mostrarSignificados(String palabra, String idioma, List<String> significados) {
        resultados.println("La palabra «" + palabra + "» existe en el diccionario de " + nombreDe(idioma) + ".");
        resultados.println(significados.size() == 1 ? "Su significado es:" : "Sus significados son:");
        int numero = 1;
        for (String significado : significados) {
            resultados.println("  " + numero++ + ". " + significado);
        }
    }

    @Override
    public void mostrarPalabraNoEncontrada(String palabra, String idioma) {
        resultados.println("La palabra «" + palabra + "» no existe en el diccionario de " + nombreDe(idioma) + ".");
        resultados.println("Revisa que esté bien escrita, con sus acentos.");
    }

    @Override
    public void mostrarIdiomaNoSoportado(String idioma) {
        problemas.println("No tenemos diccionario de " + nombreDe(idioma) + ".");
    }

    @Override
    public void mostrarUsoIncorrecto() {
        problemas.println("Uso incorrecto del comando. Debes proporcionar una palabra y un código de idioma.");
        problemas.println("Ejemplo:");
        problemas.println("    buscarPalabra melón ES");
    }

    @Override
    public void mostrarErrorInesperado(String mensaje) {
        problemas.println("Algo ha fallado y no es culpa tuya: " + mensaje);
        problemas.println("Vuelve a intentarlo y, si se repite, contacta con soporte.");
    }

    /**
     * El idioma como lo diría una persona, con su código al lado: «español (ES)».
     * Si Java no conoce ese código devuelve solo el código, entre comillas: «ELF».
     */
    private static String nombreDe(String idioma) {
        String nombre = Locale.forLanguageTag(idioma.toLowerCase(Locale.ROOT)).getDisplayLanguage(ESPANOL);
        // Para un código que no conoce, Java devuelve el propio código (o nada si ni siquiera es un código)
        if (nombre.isBlank() || nombre.equalsIgnoreCase(idioma)) {
            return "«" + idioma + "»";
        }
        return nombre + " (" + idioma + ")";
    }

}
