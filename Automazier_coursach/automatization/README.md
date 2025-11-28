# Automazier - Automatization Service

Мікросервіс для автоматизації та виконання скриптів з підтримкою CRON та ручного запуску.

## Швидкий старт

### Через Docker (рекомендовано):
```bash
# З кореня проєкту
docker build -t automazier-automatization:latest -f automatization/Dockerfile .
docker run -d -p 8082:8082 --name automazier-automatization automazier-automatization:latest
```

Відкрийте: http://localhost:8082

### Через Maven:
```bash
cd automatization
../mvnw spring-boot:run
```

## Основні функції

- 📁 **Завантаження JSON скриптів** через веб-інтерфейс
- ⏰ **CRON планування** - автоматичне виконання за розкладом
- ▶️ **Ручне виконання** - запуск скриптів на вимогу
- 🔄 **Управління станом** - увімкнення/вимкнення скриптів
- 📊 **Інтеграція зі Statistics** - автоматична відправка метрик

## Підтримувані Actions

| Action | Опис | Параметри |
|--------|------|-----------|
| `LOG` | Вивід в лог | `message` |
| `OPEN_FILE` | Відкриття файлу | `filePath` |
| `DOWNLOAD` | Завантаження файлу | `url`, `savePath` |
| `EMAIL` | Відправка email | `to`, `subject`, `content` |

## Патерни проєктування

✅ **Strategy** - Різні типи actions
✅ **Command** - Керування скриптами
✅ **Abstract Factory** - Створення тасків
✅ **Facade** - Email wrapper
✅ **Interpreter** - Парсинг JSON

## Конфігурація

### Змінні оточення:
```env
AUTOMATIZATION_PORT=8082
STATISTICS_PORT=8081
SMTP_HOST=smtp.gmail.com
SMTP_PORT=587
SMTP_USER=your-email@gmail.com
SMTP_PASSWORD=your-app-password
```

## Документація

- [Docker Instructions](../DOCKER.md)
- [Test Scripts](../test-scripts/README.md)
- [Architecture](../architecture.md)
- [Development Guide](../claude.md)

## Endpoints

### Web Interface:
- `GET /` - Головна сторінка
- `POST /upload` - Завантаження JSON
- `POST /execute/{id}` - Виконання скрипта
- `POST /toggle/{id}` - Увімкнути/вимкнути
- `POST /delete/{id}` - Видалити

### REST API:
- `GET /api/scripts` - Список скриптів
- `GET /api/scripts/{id}` - Інфо про скрипт
- `POST /api/scripts/execute/{id}` - Виконати скрипт

## Технології

- Java 17
- Spring Boot 3.5.6
- Thymeleaf
- Maven
- Docker
