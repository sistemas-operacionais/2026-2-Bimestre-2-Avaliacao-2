FROM eclipse-temurin:21-jdk
WORKDIR /app
COPY .src/JantarFilosofos.java .
RUN javac JantarFilosofos.java 
ENTRYPOINT ["java", "-cp", "/app"]