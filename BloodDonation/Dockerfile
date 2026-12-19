FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src src
RUN mvn -B -ntp -DskipTests package \
 && java -Djarmode=tools -jar target/demo-0.0.1-SNAPSHOT.jar extract --destination extracted

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/extracted/lib lib
COPY --from=build /app/extracted/demo-0.0.1-SNAPSHOT.jar app.jar
# Fits in 512 MB and starts sooner on a small server
ENV JDK_JAVA_OPTIONS="-XX:+UseSerialGC -XX:TieredStopAtLevel=1 -XX:MaxRAMPercentage=40 -Xss512k"
# Starts the app once without a database and saves the loaded classes (app.jsa), which makes later starts faster.
# The values are placeholders and are not kept in the image.
RUN java -XX:ArchiveClassesAtExit=app.jsa -Dspring.context.exit=onRefresh -jar app.jar \
      --app.admin.password=build --app.base-url=http://build \
      --spring.datasource.url=jdbc:mysql://build/build --spring.datasource.password=build \
      --spring.jpa.hibernate.ddl-auto=none \
      --spring.jpa.database-platform=org.hibernate.dialect.MySQLDialect \
      --spring.jpa.properties.hibernate.boot.allow_jdbc_metadata_access=false \
 && test -s app.jsa && useradd --system app
USER app
ENV SPRING_PROFILES_ACTIVE=prod
EXPOSE 8080
ENTRYPOINT ["java", "-XX:SharedArchiveFile=app.jsa", "-jar", "app.jar"]
