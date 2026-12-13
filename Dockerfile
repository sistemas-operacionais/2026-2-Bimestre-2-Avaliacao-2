FROM eclipse-temurin:21-jdk-alpine
WORKDIR /app
COPY src ./src
RUN mkdir out && javac -d out src/concorrencia/*.java
ENTRYPOINT ["java", "-cp", "out"]
CMD ["concorrencia"]