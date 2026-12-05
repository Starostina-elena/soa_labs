#!/bin/sh
set -eu

cp "$JBOSS_HOME/standalone/configuration/standalone.xml" \
    "$JBOSS_HOME/standalone/configuration/standalone-local.xml"

"$JBOSS_HOME/bin/jboss-cli.sh" --file=/opt/jboss/docker.cli

exec "$JBOSS_HOME/bin/standalone.sh" -c standalone-local.xml -b 0.0.0.0 \
    -Dorganizations.url=https://organizations:8181 \
    -Dorganizations.caCert=/certs/server.crt \
    -Dclient.origin="${CLIENT_ORIGIN:-https://localhost:22443}"
