FROM eclipse-temurin:21

WORKDIR /app

COPY target/thor-*-SNAPSHOT.jar app.jar

COPY config.yml .

EXPOSE 8086

CMD [ "java", "-jar", "app.jar", "server", "config.yml" ]



