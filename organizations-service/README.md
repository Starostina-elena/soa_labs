# Сервис организаций

Java 17, JAX-RS, Payara 6, Hibernate 6.6, PostgreSQL. API: `../docs/swagger/organizations-openapi.yaml`.

Сборка: `mvn clean package`. Результат: `target/organizations.war`.

Настройки обоих сервисов лежат в `.env` в корне проекта. Образец — `.env.example`.
`deploy-helios.sh` загружает файл на Helios, а `setup.sh` передаёт переменные Java-сервисам.

Для ручного запуска загрузите переменные в терминале из корня проекта:

```sh
set -a
. ./.env
set +a
```

Таблицы создаются файлом `../db_init.sql`. Пароль PostgreSQL берётся из `~/.pgpass` или файла `PGPASSFILE`.
HTTPS и сертификат настраиваются в Payara; HTTP-listener должен быть отключён.
На Helios все новые слушающие порты должны быть от 16384.

Hibernate работает в режиме `validate`: проверяет схему, не меняя таблицы.
