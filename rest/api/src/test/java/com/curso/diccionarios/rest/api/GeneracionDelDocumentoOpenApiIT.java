package com.curso.diccionarios.rest.api;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Deja escrito en target/openapi el documento OpenAPI del contrato, en JSON y en YAML.
 *
 * Se hace desde una prueba porque el documento no se puede sacar leyendo el código:
 * lo genera springdoc con Spring arrancado, y aquí el único Spring que hay es el de las
 * pruebas. Como las pruebas van antes del empaquetado, un «mvn package» ya lo deja
 * hecho. (Con -DskipTests no se genera.)
 *
 * El documento es lo que se le entrega a quien vaya a llamar al servicio sin usar
 * Java: con él se puede generar un cliente en cualquier lenguaje.
 */
@SpringBootTest(classes = ServicioDePruebas.class,
        // Con sangrado, para que se pueda leer y para que sus cambios se vean bien en un diff
        properties = "springdoc.writer-with-default-pretty-printer=true")
@AutoConfigureMockMvc
class GeneracionDelDocumentoOpenApiIT {

    private static final Path CARPETA = Path.of("target", "openapi");

    @Autowired
    private MockMvc servicio;

    @ParameterizedTest(name = "{1}")
    @CsvSource({ "/v3/api-docs, openapi.json", "/v3/api-docs.yaml, openapi.yaml" })
    @DisplayName("Dado el contrato, cuando pido su documentación, entonces queda escrita en target/openapi")
    void dejaEscritoElDocumento(String ruta, String fichero) throws Exception {
        // Given
        Files.createDirectories(CARPETA);

        // When
        String documento = servicio.perform(get(ruta)).andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        Files.writeString(CARPETA.resolve(fichero), documento, StandardCharsets.UTF_8);

        // Then
        String escrito = Files.readString(CARPETA.resolve(fichero), StandardCharsets.UTF_8);
        assertTrue(escrito.contains("/api/v1/diccionarios/{idioma}/palabras/{palabra}"),
                "El documento generado no recoge las rutas del contrato");
    }

}
