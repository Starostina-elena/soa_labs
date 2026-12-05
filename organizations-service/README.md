# Сервис организаций

Java 17, JAX-RS, Payara 6, Hibernate 6.6, PostgreSQL. API: `../docs/swagger/organizations-openapi.yaml`.

Сборка: `mvn package`. Результат: `target/organizations.war`.

Перед запуском сервера задать переменные окружения:

```bash
export DB_URL='jdbc:postgresql://pg:5432/studs?currentSchema=s414257'
export DB_USER=s414257
export PGPASSFILE="$HOME/.pgpass"
```

Таблицы создаются файлом `../db_init.sql`. Пароль JDBC-драйвер читает из `~/.pgpass` (или файла `PGPASSFILE`). В исходники он не записывается.
HTTPS и сертификат настраиваются в Payara; HTTP-listener должен быть отключён.
На Helios все новые слушающие порты должны быть от 16384.

Hibernate работает в режиме `validate`: проверяет схему, не меняя таблицы.
