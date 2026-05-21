FROM maven:3.9-eclipse-temurin-17 AS build

WORKDIR /build

COPY pom.xml .
COPY src ./src

#IA: o build da imagem gera o jar do updater; arquivos publicados ficam fora da imagem, no volume persistente.
RUN mvn -q -DskipTests package

FROM eclipse-temurin:17-jre

COPY --from=build /build/target/*.jar /app/routermanagerupdate.jar

EXPOSE 5050

ENTRYPOINT ["java", "-jar", "/app/routermanagerupdate.jar"]
