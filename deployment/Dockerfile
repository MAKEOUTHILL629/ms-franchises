
FROM eclipse-temurin:21-jre-alpine

VOLUME /tmp

WORKDIR /app
COPY app-franchises.jar Franchises.jar
COPY rds-truststore.jks rds-truststore.jks

RUN ls -la Franchises.jar

ENV JAVA_OPTS=" -Xshareclasses:name=cacheapp,cacheDir=/cache,nonfatal -XX:+UseContainerSupport -XX:MaxRAMPercentage=70 -Djava.security.egd=file:/dev/./urandom"
ENV SPRING_PROFILES_ACTIVE=docker

RUN apk add --no-cache curl

RUN addgroup -S appgroup && adduser -S appuser -G appgroup

RUN chown appuser:appgroup Franchises.jar

USER appuser

EXPOSE 8080

HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
    CMD curl -f http://localhost:8080/actuator/health || exit 1

ENTRYPOINT [ "sh", "-c", "java $JAVA_OPTS -jar Franchises.jar" ]
