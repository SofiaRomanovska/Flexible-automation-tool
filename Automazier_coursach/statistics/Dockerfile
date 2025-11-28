# ===== Build stage =====
FROM eclipse-temurin:17-jdk AS builder
WORKDIR /app

# Тепер ці команди спрацюють, бо контекст - корінь проєкту
COPY .mvn/ .mvn/
COPY mvnw ./
COPY mvnw.cmd ./

# Копіюємо pom.xml та src нашого сервісу
COPY statistics/pom.xml ./pom.xml
COPY statistics/src ./src

# Запускаємо збірку. Команда та сама, бо ми все скопіювали в корінь WORKDIR
RUN ./mvnw -q -DskipTests package

# ===== Runtime stage =====
FROM eclipse-temurin:17-jre
WORKDIR /app

# Копіюємо зібраний jar. Шлях до нього не змінився
COPY --from=builder /app/target/*.jar /app/app.jar

ENTRYPOINT ["java", "-jar", "/app/app.jar"]