# --- ЭТАП СБОРКИ (BUILD STAGE) ---
# Используем образ с JDK 17 для компиляции
FROM eclipse-temurin:17-jdk AS build

# Устанавливаем рабочую директорию внутри контейнера
WORKDIR /app

# Копируем исходный Java-файл в правильную структуру папок для пакета sentimentServer
# Это критически важно: src/sentimentServer/sentimentServer.java -> /app/sentimentServer/sentimentServer.java
COPY src/sentimentServer/sentimentServer.java /app/sentimentServer/

# Компилируем Java-файл. Мы запускаем javac из каталога /app,
# чтобы он правильно обработал структуру пакетов.
# Файл .class будет создан по пути /app/sentimentServer/sentimentServer.class
RUN javac -d /app /app/sentimentServer/sentimentServer.java && echo "Компиляция успешна"


# --- ЭТАП ВЫПОЛНЕНИЯ (RUNNING STAGE) ---
# Используем легковесный образ с JRE 17 (например, alpine для меньшего размера) для запуска
FROM eclipse-temurin:17-jre-alpine

# Устанавливаем рабочую директорию
WORKDIR /app

# Копируем скомпилированные файлы классов из этапа сборки в текущий образ
COPY --from=build /app/sentimentServer /app/sentimentServer

# Открываем порт, который слушает ваше приложение
EXPOSE 8080

# Определяем команду для запуска приложения.
# Используем JSON-нотацию для лучшей обработки сигналов ОС.
# -cp /app добавляет /app в classpath.
# sentimentServer.sentimentServer — это полное квалифицированное имя класса (FQCN),
# включающее имя пакета и имя класса.
CMD ["java", "-cp", "/app", "sentimentServer.sentimentServer"]