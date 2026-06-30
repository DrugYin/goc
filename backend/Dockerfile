# 构建阶段
FROM maven:3.9.11-eclipse-temurin-21 AS build

WORKDIR /build

COPY pom.xml .
COPY .mvn .mvn
COPY mvnw .
COPY src src

RUN mvn -B -DskipTests clean package

# 运行阶段
FROM eclipse-temurin:21-jre-jammy

WORKDIR /app

COPY --from=build /build/target/GoC-Problems-backend-0.1.0.jar app.jar

EXPOSE 8088

ENV TZ="Asia/Shanghai"
ENV JAVA_OPTS="-Xmx512m -Xms256m -Duser.timezone=Asia/Shanghai"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
