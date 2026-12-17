# microservicio-facturacion

Para facturar

Creado desde la plantilla **Microservicio Java con Spring Boot**. La documentación está en la
carpeta [docs](docs/index.md) y se lee, ya montada, en la ficha del servicio en Backstage.

```
./mvnw verify                          # compila y pasa las pruebas unitarias y de integración
./mvnw verify -Psistema                # las de sistema, con Cucumber
./mvnw -pl app/servidor-rest-bbdd spring-boot:run    # arranca el servidor en http://localhost:8080
```
