# La imagen del servidor REST de diccionarios.
#
# No compila nada: empaqueta el jar que ya ha construido y probado el pipeline. Así lo que se
# despliega es exactamente lo que pasó las pruebas, no algo vuelto a construir después.
FROM eclipse-temurin:17-jre

# Un usuario sin privilegios: el servidor no necesita ser root para nada
RUN useradd --system --no-create-home diccionarios
USER diccionarios

COPY app/servidor-rest-bbdd/target/diccionarios-app-servidor-rest-bbdd-*.jar /app/servidor.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/servidor.jar"]
