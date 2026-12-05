# Сервис сотрудников

Java 17, Spring MVC, WildFly, Hibernate 6.6, PostgreSQL. API: `../docs/swagger/people-openapi.yaml`.

Сборка: `mvn clean package`. Результат: `target/orgmanager.war`, контекст `/orgmanager`.
Настройки базы находятся в общем `.env` в корне проекта. Порядок запуска описан в [README сервиса организаций](../organizations-service/README.md).
Таблицы создаются файлом `../db_init.sql`.

Адрес сервиса организаций (`ORG_API_URL`) и разрешённый адрес фронтенда (`CLIENT_ORIGIN`) задаются в общем `.env`.
Для запуска на Гелиосе используются значения из `.env.example`. При локальном запуске укажите адреса локальных сервисов и экспортируйте переменные из файла перед запуском WildFly.

Если сертификат сервиса организаций самоподписанный, импортируйте его в truststore:

```sh
keytool -importcert -alias organizations -file organizations-cert.pem \
    -keystore organizations-trust.p12 -storetype PKCS12
```

Передайте WildFly параметры `-Djavax.net.ssl.trustStore=/path/to/organizations-trust.p12`, `-Djavax.net.ssl.trustStoreType=PKCS12` и `-Djavax.net.ssl.trustStorePassword=...` через `JAVA_OPTS`.
На Гелиосе `setup.sh` делает это при развёртывании.

Объединение: проверить организации, создать новую, перенести сотрудников, удалить исходные.
Перенос связей выполняется одной транзакцией. При ошибке часть шагов может быть уже выполнена.
HTTPS и сертификат настраиваются в WildFly; HTTP-listener должен быть отключён.
На Helios все новые слушающие порты должны быть от 16384.

Hibernate работает в режиме `validate`: проверяет схему, не меняя таблицы.
