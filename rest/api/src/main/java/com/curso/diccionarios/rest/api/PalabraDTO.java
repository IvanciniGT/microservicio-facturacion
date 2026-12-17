package com.curso.diccionarios.rest.api;

import java.util.List;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "Palabra", description = "Una palabra de un diccionario, con sus significados.")
public record PalabraDTO(

        @Schema(description = "La palabra, tal y como está en el diccionario.", example = "melón",
                requiredMode = Schema.RequiredMode.REQUIRED)
        String palabra,

        @Schema(description = "Código del idioma del diccionario en el que está.", example = "ES",
                requiredMode = Schema.RequiredMode.REQUIRED)
        String idioma,

        @ArraySchema(minItems = 1,
                arraySchema = @Schema(
                        description = "Sus significados, en el orden del diccionario. Siempre hay al menos uno.",
                        requiredMode = Schema.RequiredMode.REQUIRED),
                schema = @Schema(example = "Fruto grande, de corteza dura y pulpa dulce y jugosa."))
        List<String> significados) {
}
