FROM eclipse-temurin:21-jdk
WORKDIR /app
COPY ProdutorConsumidor.java ./
RUN javac ProdutorConsumidor.java 
ENTRYPOINT ["java", "-cp", "/app"]