# Etapa 1: compilar con Maven
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B -q dependency:go-offline || true
COPY src ./src
# Las pruebas se corren en local con `mvn test`; aquí no se compilan para que el build sea rápido
RUN mvn -B -q package -Dmaven.test.skip=true

# Etapa 2: imagen liviana solo con Java para ejecutar
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/app.jar app.jar
ENV JAVA_OPTS="-Xmx256m -XX:MaxMetaspaceSize=160m -XX:+UseSerialGC -Duser.timezone=America/Bogota"
EXPOSE 8080
CMD ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
