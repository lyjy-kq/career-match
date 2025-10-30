# Backend Dockerfile with LaTeX (Spring Boot)

# 1) Build stage
FROM maven:3.9.9-eclipse-temurin-17 AS builder
WORKDIR /build
COPY pom.xml .
COPY .mvn .mvn
COPY mvnw mvnw
COPY src src
RUN mvn -B -q -DskipTests clean package

# 2) Runtime stage with TeX Live
FROM eclipse-temurin:17-jre-jammy
ENV TZ=Asia/Shanghai
RUN apt-get update && apt-get install -y --no-install-recommends \
    texlive-latex-recommended texlive-fonts-recommended texlive-latex-extra texlive-lang-chinese \
    ghostscript fonts-noto-cjk && \
    rm -rf /var/lib/apt/lists/*
WORKDIR /app
COPY --from=builder /build/target/*.jar /app/app.jar
VOLUME ["/app/temp"]
EXPOSE 8080
ENV JAVA_OPTS="-Xmx1g -Xms512m"
ENTRYPOINT ["sh","-c","java $JAVA_OPTS -jar /app/app.jar"]
