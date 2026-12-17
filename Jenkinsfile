// Integración continua del microservicio.
//
// Cada etapa corre dentro de un contenedor que se crea para ella y se tira al acabar: Jenkins no
// tiene instalado ni Java ni Maven. Qué versión de cada cosa se usa está escrito aquí, en el
// repositorio, y es la misma en cualquier Jenkins.
//
// Las etapas van de la más rápida a la más lenta, y la primera que falla para el pipeline:
// no se arranca una base de datos para probar un código que no pasa sus pruebas unitarias.

pipeline {
    // Un nodo cualquiera hace de anfitrión: guarda el código y lanza los contenedores
    agent any

    environment {
        // Imagen con la que se construye. La misma versión de Java que pide el pom.
        IMAGEN_DE_MAVEN = 'maven:3.9-eclipse-temurin-17'
        // -B: sin preguntar nada ni pintar barras de progreso; -ntp: sin el ruido de las descargas
        MVN = 'mvn -B -ntp'
        // El contenedor se tira, pero lo que Maven descarga se guarda en un volumen que comparten
        // todas las construcciones. Y se enchufa a la red del entorno, para ver a SonarQube.
        // RED_CI y REGISTRY los define el Jenkins del entorno: son suyos, no del proyecto.
        EN_CONTENEDOR = "-v cache-maven:/root/.m2 --network ${RED_CI}"
        IMAGEN = "${REGISTRY}/${JOB_BASE_NAME}"
    }

    options {
        timestamps()
        timeout(time: 30, unit: 'MINUTES')
        // Dos construcciones a la vez del mismo proyecto se pisarían la carpeta de trabajo
        disableConcurrentBuilds()
        buildDiscarder(logRotator(numToKeepStr: '10'))
    }

    stages {

        stage('Compilar') {
            agent { docker { image env.IMAGEN_DE_MAVEN; args env.EN_CONTENEDOR; reuseNode true } }
            steps {
                sh '$MVN clean test-compile'
            }
        }

        stage('Pruebas unitarias') {
            agent { docker { image env.IMAGEN_DE_MAVEN; args env.EN_CONTENEDOR; reuseNode true } }
            steps {
                sh '$MVN test'
            }
            post {
                always {
                    junit testResults: '**/target/surefire-reports/TEST-*.xml', allowEmptyResults: true
                }
            }
        }

        stage('Pruebas de integración') {
            agent { docker { image env.IMAGEN_DE_MAVEN; args env.EN_CONTENEDOR; reuseNode true } }
            steps {
                // "verify" empaqueta, lanza las pruebas *IT y exige la cobertura mínima sobre la
                // suma de unitarias e integración. Las unitarias ya han pasado: no se repiten.
                sh '$MVN verify -Dsaltar.unitarias=true'
            }
            post {
                always {
                    junit testResults: '**/target/failsafe-reports/TEST-*.xml', allowEmptyResults: true
                }
            }
        }

        stage('Pruebas de sistema') {
            steps {
                script {
                    // La aplicación entera, contra un PostgreSQL de verdad que se arranca para esta
                    // construcción y se tira al acabar, pase lo que pase. El nombre lleva el de la
                    // construcción para que dos proyectos a la vez no se encuentren la base del otro.
                    def bbdd = "bbdd-${env.BUILD_TAG}".toLowerCase().replaceAll('[^a-z0-9-]', '-')
                    docker.image('postgres:17-alpine').withRun(
                            "--network ${env.RED_CI} --network-alias ${bbdd} " +
                            '-e POSTGRES_PASSWORD=pruebas -e POSTGRES_DB=diccionarios') { contenedor ->
                        // Que el contenedor exista no significa que la base de datos ya atienda
                        sh "until docker exec ${contenedor.id} pg_isready -U postgres; do sleep 1; done"
                        docker.image(env.IMAGEN_DE_MAVEN).inside(env.EN_CONTENEDOR) {
                            withEnv(['SPRING_PROFILES_ACTIVE=postgres',
                                     "BBDD_URL=jdbc:postgresql://${bbdd}:5432/diccionarios",
                                     'BBDD_USUARIO=postgres',
                                     'BBDD_CLAVE=pruebas']) {
                                sh '$MVN verify -Psistema -Dsaltar.unitarias=true'
                            }
                        }
                    }
                }
            }
            post {
                always {
                    // Solo los de sistema: los de integración ya se publicaron en su etapa
                    junit testResults: '**/target/failsafe-reports/TEST-*PruebasDeSistema.xml', allowEmptyResults: true
                    // El informe de Cucumber: los escenarios, en el idioma en que están escritos
                    publishHTML(target: [
                        reportName: 'Pruebas de sistema',
                        reportDir: 'app/servidor-rest-bbdd/target/cucumber',
                        reportFiles: 'informe.html',
                        keepAll: true, alwaysLinkToLastBuild: true, allowMissing: true])
                }
            }
        }

        stage('Cobertura') {
            steps {
                // Lo que ha medido JaCoCo en todas las etapas anteriores, a la vista en Jenkins
                recordCoverage(tools: [[parser: 'JACOCO', pattern: '**/target/site/jacoco*/jacoco.xml']],
                               // Solo las cifras: el código línea a línea se mira en SonarQube
                               sourceCodeRetention: 'NEVER')
            }
        }

        stage('Calidad del código') {
            agent { docker { image env.IMAGEN_DE_MAVEN; args env.EN_CONTENEDOR; reuseNode true } }
            steps {
                // Manda a SonarQube el código y los informes de pruebas y cobertura ya generados.
                // La dirección y el token los pone Jenkins: aquí solo se nombra el servidor.
                withSonarQubeEnv('sonarqube') {
                    sh '$MVN sonar:sonar -Dsonar.projectKey=$JOB_BASE_NAME -Dsonar.projectName=$JOB_BASE_NAME'
                }
            }
        }

        stage('Umbral de calidad') {
            steps {
                // SonarQube analiza en segundo plano y avisa a Jenkins cuando acaba. Si el proyecto
                // no supera el umbral de calidad, el pipeline se para aquí y no se publica nada.
                timeout(time: 10, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: true
                }
            }
        }

        stage('Publicar la imagen') {
            steps {
                // Con el jar que ya se ha probado: no se vuelve a compilar para empaquetar
                sh '''
                    docker build -t $IMAGEN:$BUILD_NUMBER -t $IMAGEN:latest .
                    docker push $IMAGEN:$BUILD_NUMBER
                    docker push $IMAGEN:latest
                '''
            }
        }
    }

    post {
        always {
            // Lo que se ha construido se queda en el registry; aquí no hace falta guardarlo
            sh 'docker image rm -f $IMAGEN:$BUILD_NUMBER $IMAGEN:latest || true'
            cleanWs()
        }
    }
}
