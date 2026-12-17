package com.curso.diccionarios.rest.api;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "Diccionario", description = "Un diccionario disponible en el servicio.")
public record DiccionarioDTO(

        @Schema(description = "Código del idioma del diccionario.", example = "ES",
                requiredMode = Schema.RequiredMode.REQUIRED)
        String idioma) {
}
