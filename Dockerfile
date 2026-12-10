# Stage 1: Build bằng JDK 8 để khớp 100% với JRE 8 ở Stage 2
FROM maven:3.9-eclipse-temurin-24 AS build

WORKDIR /app

COPY pom.xml .
RUN mvn dependency:go-offline -B

COPY src ./src
RUN mvn clean package -DskipTests

# Stage 2: Giữ nguyên Tomcat 9 + JRE 8
FROM tomcat:9.0.12-jre8

RUN rm -rf /usr/local/tomcat/webapps/*

# Copy file WAR vào Tomcat
COPY --from=build /app/target/demo-1.0-SNAPSHOT.war /usr/local/tomcat/webapps/ROOT.war

# Copy driver PostgreSQL sang thư mục lib của Tomcat
COPY --from=build /app/target/demo-1.0-SNAPSHOT/WEB-INF/lib/postgresql-*.jar /usr/local/tomcat/lib/

EXPOSE 8080

# Xuất biến môi trường của Render thành System Properties cho Tomcat đọc trong context.xml
CMD ["sh", "-c", "export CATALINA_OPTS=\"-DDB_URL=$DB_URL -DDB_USER=$DB_USER -DDB_PASSWORD=$DB_PASSWORD\" && catalina.sh run"]
