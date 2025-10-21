# Multi-stage Dockerfile: build with Maven, run on JRE
FROM maven:3.10.1-eclipse-temurin-21 AS builder
WORKDIR /app
COPY pom.xml mvnw ./
COPY .mvn .mvn
# copy source
COPY src ./src
RUN mvn -B -DskipTests package

# runtime image
FROM eclipse-temurin:21-jre
WORKDIR /app
# copy jar built in builder stage
COPY --from=builder /app/target/jwtproject-0.0.1-SNAPSHOT.jar app.jar

# provide a default JWT secret in case none supplied (override in runtime env)
ENV JWT_SECRET=MyVeryLongSecretKeyForDemoOnlyChangeMeToSomethingSecureAndLongEnough!

EXPOSE 8080
ENTRYPOINT ["java","-jar","/app/app.jar"]
