# Multi-stage Dockerfile for Cloud Deployment of Bookshop Automation System
FROM eclipse-adoptium:17-jdk-jammy AS build
WORKDIR /app

COPY lib/ lib/
COPY src/ src/
COPY data/ data/

# Compile application
RUN mkdir -p build/classes && \
    javac -encoding UTF-8 -cp "lib/*" -d build/classes \
    src/com/bas/config/*.java \
    src/com/bas/model/*.java \
    src/com/bas/service/payment/*.java \
    src/com/bas/dao/*.java \
    src/com/bas/ui/components/*.java \
    src/com/bas/ui/*.java \
    src/com/bas/demo/*.java \
    src/com/bas/web/*.java \
    src/com/bas/*.java

# Run tests to guarantee zero defects before deployment
RUN java -cp "build/classes;lib/*" com.bas.TestSuite

# Package JAR
RUN mkdir -p dist && jar cfe dist/BookshopAutomationSystem.jar com.bas.web.BASWebServer -C build/classes .

# Runtime Stage
FROM eclipse-adoptium:17-jre-jammy
WORKDIR /app

COPY --from=build /app/dist/BookshopAutomationSystem.jar .
COPY --from=build /app/lib/ lib/
COPY --from=build /app/data/ data/

ENV PORT=8080
EXPOSE 8080

CMD ["java", "-cp", "BookshopAutomationSystem.jar:lib/*", "com.bas.web.BASWebServer"]
