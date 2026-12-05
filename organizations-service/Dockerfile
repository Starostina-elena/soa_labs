FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build
COPY organizations-service/pom.xml .
COPY organizations-service/src src
RUN --mount=type=cache,target=/root/.m2 mvn -q package

FROM payara/server-full:6.2025.1-jdk17
USER root
RUN apt-get update && apt-get install -y --no-install-recommends curl && rm -rf /var/lib/apt/lists/*
USER payara
COPY --from=build /build/target/organizations.war /opt/payara/deployments/
COPY --chmod=755 organizations-service/docker-init.sh /opt/payara/scripts/init.d/01-certificate.sh
COPY organizations-service/preboot.asadmin /opt/payara/config/pre-boot-commands.asadmin
