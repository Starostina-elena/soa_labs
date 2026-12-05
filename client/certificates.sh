#!/bin/sh
set -eu

if [ ! -s /certs/server.p12 ]; then
    openssl req -x509 -newkey rsa:2048 -nodes -days 365 \
        -subj /CN=localhost \
        -addext 'subjectAltName=DNS:localhost,IP:127.0.0.1,DNS:organizations,DNS:people' \
        -keyout /certs/server.key -out /certs/server.crt

    openssl pkcs12 -export -name localhost \
        -inkey /certs/server.key -in /certs/server.crt \
        -out /certs/server.p12 -passout pass:changeit

    chmod 600 /certs/server.key
    chmod 644 /certs/server.crt /certs/server.p12
fi
