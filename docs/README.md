# Лабораторная работа №8

Климов Дмитрий, ПИ-241.

Консольная проверка доступа к ресурсам. Spring Boot запускает CLI без веб-сервера. Spring Data JPA и Hibernate работают с файловой H2, а Flyway применяет миграции при запуске.

## Требования и сборка

Нужен JDK 17 и интернет для первого скачивания Maven и зависимостей. Все зависимости и плагины объявлены в pom.xml. Wrapper фиксирует Maven 3.9.11.

```bash
bash mvnw clean install
bash scripts/build.sh
bash scripts/run.sh --login alice --password qwerty --action read --resource A.B.C --volume 10
echo $?
```

В PowerShell можно использовать .\mvnw.cmd clean install. В IntelliJ IDEA откройте pom.xml как Maven-проект. Отдельный kotlinc и ручные JAR-файлы в lib не нужны.

Spring Boot собирает самодостаточный target/kotlinbaza.jar. Скрипт сборки также копирует его в out/app.jar для Docker и релизов.

```bash
java -jar target/kotlinbaza.jar --login alice --password qwerty --action read --resource A.B.C --volume 10
bash mvnw spring-boot:run -Dspring-boot.run.arguments="--login alice --password qwerty --action read --resource A.B.C --volume 10"
```

Запускайте приложение из корня проекта. При первом рабочем запросе база создаётся автоматически.

## Архитектура

Исходники находятся в src/main/kotlin/kotlinbaza, тесты в src/test/kotlin/kotlinbaza, настройки в src/main/resources.

- domain содержит модели, интерфейсы репозиториев, правила доступа и три сущности JPA.
- application и auth содержат сервисы с внедрением зависимостей через конструкторы.
- data содержит интерфейсы JpaRepository и адаптеры доменных репозиториев.
- infrastructure содержит хешер с @Component.
- actions содержит обработчики и реестр действий.
- BootApplication запускает Spring. ApplicationConfiguration объявляет обработчики через @Bean. CliRunner реализует CommandLineRunner.

Явная справка доступна без подключения к БД. Spring управляет пулом соединений и закрывает его вместе с контекстом.

При замене JDBC на JPA изменился слой хранения и его конфигурация. Авторизация, проверка прав и обработчики по-прежнему работают через доменные интерфейсы. Адаптеры преобразуют сущности JPA в прежние доменные модели.

## База и коды завершения

Flyway автоматически создаёт схему в `data/access.mv.db`. V1 создаёт таблицы, V2 добавляет внешние ключи и индексы, V3 переносит записи из базы прошлой версии или загружает начальные данные для новой базы. Перед обновлением рабочей базы скопируйте файл при закрытом приложении. После миграции приложение читает новые таблицы `access_*`, старые таблицы остаются в файле. Переменная `KOTLINBAZA_DB_PATH` задаёт файловый путь без расширения `.mv.db`.

Старые `scripts/init.sql` и `scripts/fill.sql` используются тестом для воспроизведения базы прошлой версии.

| Код | Результат |
|---|---|
| 0 | Доступ разрешён |
| 1 | Справка или отсутствуют обязательные аргументы |
| 2 | Неверный пароль |
| 3 | Неизвестный пользователь |
| 4 | Неизвестное действие |
| 5 | Доступ запрещён |
| 6 | Ресурс не найден |
| 7 | Некорректный формат |
| 8 | Превышен объём |
| 9 | Ошибка подключения к БД |
| 10 | Ошибка SQL |

## Логи и тесты

Вывод приложения в консоль ограничен справкой. Banner Spring отключён. SLF4J и Logback пишут в logs/kotlinbaza.log с ротацией. Пароли и аргументы запроса в журнал не записываются.

```bash
bash scripts/test.sh
bash scripts/smoke-test.sh
bash scripts/coverage.sh
```

Перед отдельным smoke-запуском соберите приложение. coverage.sh выполняет сборку Maven, JUnit, CLI-проверки и формирует target/site/jacoco/jacoco.xml. CLI-тесты используют отдельную базу в out. Команды сборки Maven показывают свой технический вывод; собранное приложение работает без логов в консоли.

## Docker и CI/CD

Основная ветка main. CI запускается для PR в main, CD для push в main. Проверки того же коммита включают Maven, JUnit, CLI, покрытие и SonarCloud Quality Gate. CD проверяет контейнер на коды 0, 5, 1 до публикации. Образ и архив релиза содержат один проверенный JAR.

```bash
bash scripts/build.sh
docker build -t kotlinbaza:local .
bash scripts/docker-test.sh kotlinbaza:local
docker run --rm kotlinbaza:local --login alice --password qwerty --action read --resource A.B.C --volume 10
```

Docker Hub: https://hub.docker.com/r/skebobv7/kolek

Secrets: SONAR_TOKEN, DOCKERHUB_USERNAME, DOCKERHUB_TOKEN, TELEGRAM_BOT_TOKEN, TELEGRAM_CHAT_ID. Variable DOCKERHUB_REPOSITORY: skebobv7/kolek. Уведомления отправляются в Telegram при успехе и ошибке. Архив out/release/kotlinbaza.tar.gz содержит fat JAR с миграциями и скрипт запуска. В контейнере Flyway применяет миграции так же, как при локальном запуске.
