
FROM eclipse-temurin:21-jdk

WORKDIR /app

COPY lib/mysql-connector-j-26.10.0.jar /app/lib/mysql-connector.jar
COPY lab4.java DBConnection.java ./

RUN mkdir -p out && \
    javac -cp lib/mysql-connector.jar -d out DBConnection.java lab4.java

CMD ["java", "-cp", "out:lib/mysql-connector.jar", "lab4"]
