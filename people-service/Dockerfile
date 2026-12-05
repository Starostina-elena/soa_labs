FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build
COPY people-service/pom.xml .
COPY people-service/src src
RUN --mount=type=cache,target=/root/.m2 mvn -q package

FROM quay.io/wildfly/wildfly:35.0.1.Final-jdk17
COPY --from=build --chown=jboss:root /build/target/orgmanager.war /opt/jboss/wildfly/standalone/deployments/
COPY --chown=jboss:root people-service/docker.cli /opt/jboss/docker.cli
COPY --chmod=755 people-service/docker-start.sh /opt/jboss/docker-start.sh
CMD ["/opt/jboss/docker-start.sh"]
