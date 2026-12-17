# Cómo se prueba

Hay tres tipos de prueba y se distinguen **por el nombre de la clase**. No hay que configurar
nada: basta con llamar a la clase como toca.

| Tipo | Nombre | Qué arranca | Cuándo se ejecuta |
|---|---|---|---|
| Unitarias | `*Test` | Nada | `mvn test` |
| Integración | `*IT` | Spring, una base de datos o un servidor HTTP | `mvn verify` |
| Sistema | `PruebasDeSistema` | La aplicación entera, comprobada por HTTP con Cucumber | `mvn verify -Psistema` |

Las de sistema están escritas en Gherkin, en castellano, en
`rest/pruebas-de-sistema/src/main/resources/caracteristicas`.

## Cobertura

JaCoCo mide qué parte del código ejecutan las pruebas, y `mvn verify` **falla** si un módulo
no llega al 90 % de instrucciones y de ramas, sumando unitarias e integración.

Los informes quedan en `target/site/jacoco` (unitarias) y `target/site/jacoco-it` (integración
y sistema) de cada módulo.

El mínimo está en el `pom.xml` raíz (`cobertura.minima`). Bajarlo es una decisión que se ve en
el historial de Git.
