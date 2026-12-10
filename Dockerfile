# Stage 1: Build bằng JDK 24
FROM maven:3.9-eclipse-temurin-24 AS build

WORKDIR /app

COPY pom.xml .
RUN mvn dependency:go-offline -B

COPY src ./src

RUN mvn clean package -DskipTests

# Stage 2: Tomcat 9
FROM tomcat:9.0.12-jre8

RUN rm -rf /usr/local/tomcat/webapps/*

# Copy file WAR vào Tomcat
COPY --from=build /app/target/demo-1.0-SNAPSHOT.war /usr/local/tomcat/webapps/ROOT.war

# Copy driver PostgreSQL từ thư mục build sang thư mục lib của Tomcat
COPY --from=build /app/target/demo-1.0-SNAPSHOT/WEB-INF/lib/postgresql-*.jar /usr/local/tomcat/lib/

EXPOSE 8080

# Truyền biến môi trường của Render vào System Properties cho Tomcat đọc trong context.xml
CMD ["sh", "-c", "CATALINA_OPTS=\"-DDB_URL=${DB_URL} -DDB_USER=${DB_USER} -DDB_PASSWORD=${DB_PASSWORD}\" catalina.sh run"]