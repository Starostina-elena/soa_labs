#!/bin/bash
set -eu

keytool -importkeystore -noprompt \
    -srckeystore /certs/server.p12 -srcstoretype PKCS12 -srcstorepass changeit \
    -destkeystore "$PAYARA_DIR/glassfish/domains/domain1/config/keystore.p12" \
    -deststoretype PKCS12 -deststorepass changeit
