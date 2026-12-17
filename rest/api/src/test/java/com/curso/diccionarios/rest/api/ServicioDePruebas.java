package com.curso.diccionarios.rest.api;

import java.util.List;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

/**
 * El servicio más pequeño que puede implementar el contrato: contesta siempre lo mismo.
 *
 * No es la implementación (esa va en su proyecto). Solo existe para que haya un Spring
 * arrancado con un controlador que herede las anotaciones del contrato, y así poder
 * comprobar qué rutas y qué documentación salen de ellas.
 */
@SpringBootApplication
class ServicioDePruebas {

    @RestController
    static class Controlador implements DiccionariosRestApi {

        @Override
        public ResponseEntity<List<DiccionarioDTO>> listarDiccionarios() {
            return ResponseEntity.ok(List.of(new DiccionarioDTO("ES")));
        }

        @Override
        public ResponseEntity<DiccionarioDTO> obtenerDiccionario(String idioma) {
            return ResponseEntity.ok(new DiccionarioDTO(idioma));
        }

        @Override
        public ResponseEntity<PalabraDTO> buscarPalabra(String idioma, String palabra) {
            return ResponseEntity.ok(new PalabraDTO(palabra, idioma, List.of("Significado de pruebas.")));
        }
    }

}
