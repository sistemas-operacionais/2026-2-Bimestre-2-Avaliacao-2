FROM eclipse-temurin:21-jdk
WORKDIR /app
COPY BarbeiroDorminhoco.java LeitorEscritor.java ./
RUN javac BarbeiroDorminhoco.java LeitorEscritor.java
ENTRYPOINT ["java", "-cp", "/app"]