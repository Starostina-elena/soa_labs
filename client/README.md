# Клиент

Для локальной разработки из каталога `client`:

```bash
npm ci
npm run dev
```

Откройте `http://localhost:5173`. Vite отправляет запросы к двум HTTPS-сервисам.
Их адреса задаются через `ORG_API_URL` и `PEOPLE_API_URL`, пути к сертификатам —
через `ORG_CA_CERT` и `PEOPLE_CA_CERT`. Значения по умолчанию есть в `vite.config.js`.

## Деплой на Helios

На Mac из корня проекта запустите `bash deploy-helios.sh`. Нужны SSH-доступ к
`s414257@se.ifmo.ru` и настроенная `~/.pgpass` на Helios.

Клиент открывается по адресу `https://se.ifmo.ru/~s414257/soa/`.
`api.php` передаёт запросы по HTTPS двум Java-сервисам на Helios. Для
изменения и удаления браузер отправляет `POST` с заголовком
`X-HTTP-Method-Override`, а шлюз передаёт в Java `PATCH` или `DELETE`.

Скрипт проверяет страницу, оба API и передачу методов на недопустимом ID.
