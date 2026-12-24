FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY . .
RUN printf '<settings><mirrors><mirror><id>google</id><mirrorOf>central</mirrorOf><url>https://maven-central.storage-download.googleapis.com/maven2/</url></mirror></mirrors></settings>' > /tmp/settings.xml
RUN mvn -q -s /tmp/settings.xml clean package -DskipTests

FROM tomcat:9.0-jdk17
RUN rm -rf /usr/local/tomcat/webapps/*
COPY --from=build /app/target/certverify.war /usr/local/tomcat/webapps/ROOT.war
EXPOSE 8080