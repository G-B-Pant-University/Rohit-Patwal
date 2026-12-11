
# Stage 1: Compile Java source code
FROM eclipse-temurin:21-jdk AS build

WORKDIR /app

COPY lib/ lib/
COPY src/ src/

RUN mkdir -p out && \
    javac -cp "lib/*" -d out src/*.java

# Stage 2: Run the application
FROM eclipse-temurin:21-jre

WORKDIR /app

COPY --from=build /app/out/ out/
COPY lib/ lib/

CMD ["java", "-cp", "out:lib/*", "Main"]
