# Build one service:  docker build --build-arg APP=shopkube-orders -t shopkube-orders:1.0.0 .
FROM eclipse-temurin:25-jre AS extract
ARG APP
WORKDIR /build
COPY ${APP}/target/${APP}.jar application.jar
RUN java -Djarmode=tools -jar application.jar extract --layers --destination layers

FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=extract /build/layers/dependencies/ ./
COPY --from=extract /build/layers/spring-boot-loader/ ./
COPY --from=extract /build/layers/snapshot-dependencies/ ./
COPY --from=extract /build/layers/application/ ./
USER 10001:10001
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "application.jar"]
