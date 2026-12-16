# ---------- stage 1 build the jar ----------
# full jdk because this stage compiles the code
# AS build gives the stage a name so stage 2 can copy from it
FROM eclipse-temurin:25-jdk AS build
WORKDIR /app

# copy only the maven wrapper and pom first then download dependencies
# docker caches each step as a layer and reuses it if the files didnt change
# so dependencies only download again when the pom changes not on every code change
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
# windows doesnt keep the executable flag so chmod it first
RUN chmod +x mvnw && ./mvnw dependency:go-offline -B

# now the source code this layer changes all the time so it comes last
COPY src/ src/
# tests already run locally and will run in ci so skip them here
# -B is batch mode less noisy logs
RUN ./mvnw package -DskipTests -B

# ---------- stage 2 run the jar ----------
# jre only no compiler no maven no source code
# only this stage ends up in the final image
FROM eclipse-temurin:25-jre
WORKDIR /app

# run as a normal user not root
# if someone ever broke into the app they wouldnt have root inside the container
RUN groupadd --system spring && useradd --system --gid spring spring
USER spring

# take just the jar from the build stage everything else from stage 1 is left behind
COPY --from=build /app/target/*.jar app.jar

# documents which port the app listens on (server.port in application.properties)
# it doesnt actually open anything thats what -p does in docker run
EXPOSE 8081

# exec form (the json array) so java runs as the main process and gets the stop signal directly
ENTRYPOINT ["java", "-jar", "app.jar"]