# El pipeline

Está en el `Jenkinsfile` de la raíz. Jenkins lo ejecuta con cada cambio en `main`; cada etapa
corre en un contenedor que se crea para ella.

| Etapa | Qué hace | Si falla |
|---|---|---|
| Compilar | Compila el código y las pruebas | No compila |
| Pruebas unitarias | `mvn test` | Alguna prueba `*Test` no pasa |
| Pruebas de integración | `mvn verify`, y exige la cobertura mínima | Alguna `*IT` no pasa, o falta cobertura |
| Pruebas de sistema | Cucumber contra la aplicación, con un PostgreSQL de usar y tirar | Algún escenario no se cumple |
| Cobertura | Publica en Jenkins lo que midió JaCoCo | — |
| Calidad del código | Manda el código y los informes a SonarQube | — |
| Umbral de calidad | Espera el veredicto de SonarQube | El código nuevo no supera el umbral |
| Publicar la imagen | Construye la imagen con el jar ya probado y la sube al registry | — |

Las etapas van de la más rápida a la más lenta y la primera que falla para el pipeline.

## Dónde mirar

- **Jenkins**: [el pipeline](http://localhost:8080/job/microservicio-facturacion/), con las pruebas,
  la cobertura y el informe de Cucumber de cada construcción.
- **SonarQube**: [el proyecto](http://localhost:9000/dashboard?id=microservicio-facturacion).
- **La imagen**: `localhost:5001/microservicio-facturacion`, etiquetada con el número de construcción.

```
docker run --rm -p 8081:8080 localhost:5001/microservicio-facturacion:latest
```
