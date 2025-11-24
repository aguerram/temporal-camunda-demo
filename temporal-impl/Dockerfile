FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build

# Copy everything
COPY . .

# Build the application
RUN mvn clean package -pl temporal-impl -am -DskipTests

# Runtime stage
FROM eclipse-temurin:21-jre
WORKDIR /app

COPY --from=build /build/temporal-impl/target/*.jar app.jar

EXPOSE 8081

ENTRYPOINT ["java", "-jar", "app.jar"]
