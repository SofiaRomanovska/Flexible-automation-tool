# ===== Build stage =====
FROM eclipse-temurin:17-jdk AS builder
WORKDIR /app

# Копіюємо Maven wrapper з кореня проєкту (context має бути корінь)
COPY .mvn/ .mvn/
COPY mvnw ./
COPY mvnw.cmd ./

# Копіюємо pom.xml та src для automatization сервісу
COPY automatization/pom.xml ./
COPY automatization/src ./src

# Даємо права на виконання для mvnw (для Linux)
RUN chmod +x ./mvnw || true

# Збірка проєкту
RUN ./mvnw clean package -DskipTests -q

# ===== Runtime stage =====
FROM eclipse-temurin:17-jre
WORKDIR /app

# Копіюємо зібраний jar з build stage
COPY --from=builder /app/target/*.jar app.jar

# Встановлюємо змінні оточення за замовчуванням
ENV AUTOMATIZATION_PORT=8082
ENV STATISTICS_PORT=8081
ENV SMTP_HOST=smtp.gmail.com
ENV SMTP_PORT=587
ENV SMTP_USER=test@example.com
ENV SMTP_PASSWORD=test

# Expose порт
EXPOSE 8082

# Запуск додатку
ENTRYPOINT ["java", "-jar", "app.jar"]
