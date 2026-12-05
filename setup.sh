#!/bin/sh
set -eu
umask 077

LAB_DIR=$(CDPATH= cd -P "$(dirname "$0")" && pwd)
JAVA_HOME=${JAVA_HOME:-/usr/local/openjdk17}
PATH="$JAVA_HOME/bin:$HOME/.local/bin:$PATH"
if [ ! -r "$LAB_DIR/.env" ]; then
    printf '%s\n' "Missing configuration: $LAB_DIR/.env" >&2
    exit 1
fi
set -a
. "$LAB_DIR/.env"
set +a
PGPASSFILE=${PGPASSFILE:-"$HOME/.pgpass"}
WILDFLY_HOME="$LAB_DIR/wildfly-27.0.1.Final"
ORG_API_URL=https://localhost:32481
PEOPLE_API_URL=https://localhost:32484/orgmanager
PUBLIC_ORIGIN=https://se.ifmo.ru
WEB_DIR="$HOME/public_html/soa"
_JAVA_OPTIONS='-Xms32m -Xmx256m -Xss512k -XX:ActiveProcessorCount=2 -XX:+UseSerialGC'
JAVA_OPTS='-Djava.net.preferIPv4Stack=true -Dorg.jboss.as.server.max-threads=8 -Djboss.msc.max.threads=2'
export LAB_DIR JAVA_HOME PATH PGPASSFILE _JAVA_OPTIONS JAVA_OPTS

fail() { printf '%s\n' "$*" >&2; exit 1; }
pause() { sleep 3; }
phase() { printf '\n=== %s ===\n' "$1"; }
small_java() { env _JAVA_OPTIONS='-Xms16m -Xmx64m -XX:ActiveProcessorCount=2 -XX:+UseSerialGC' "$@"; }

for tool in java keytool jar unzip tar psql curl nc; do
    command -v "$tool" >/dev/null || fail "Missing command: $tool"
done
for file in payara-micro.jar organizations.war orgmanager.war client.zip db_init.sql; do
    test -r "$LAB_DIR/$file" || fail "Missing file: $LAB_DIR/$file"
done
if [ "${1:-}" = publish ]; then
    phase 'Publishing client'
    client_dir=$(mktemp -d "$LAB_DIR/client.XXXXXX")
    trap 'rm -rf "$client_dir"' EXIT
    unzip -q "$LAB_DIR/client.zip" -d "$client_dir"
    install -d -m 755 "$HOME/public_html" "$WEB_DIR" "$WEB_DIR/assets"
    install -m 644 "$client_dir"/assets/* "$WEB_DIR/assets/"
    install -m 644 "$client_dir/api.php" "$WEB_DIR/api.php"
    install -m 644 "$client_dir/config.js" "$WEB_DIR/config.js"
    install -m 644 "$client_dir/index.html" "$WEB_DIR/index.html"
    exit 0
fi
test -r "$PGPASSFILE" || fail "Missing password file: $PGPASSFILE"

phase 'Stopping previous lab servers'
if command -v helios-container >/dev/null; then
    helios-container stop
    pause
fi
pids=$(ps -ww -U "$(id -un)" -o pid,args | \
    awk -v physical="$LAB_DIR/" -v logical="$HOME/soa-lab2/" \
    '$2 ~ /(^|\/)java$/ && (index($0, physical) || index($0, logical)) && /payara-micro[.]jar|\/payara6\/|\/wildfly-/ {print $1}')
for pid in $pids; do
    printf 'Stopping lab Java PID %s\n' "$pid"
    kill -TERM "$pid" 2>/dev/null || true
done
for pid in $pids; do
    count=0
    while kill -0 "$pid" 2>/dev/null; do
        count=$((count + 1))
        test "$count" -le 10 || fail "PID $pid did not stop; setup cancelled"
        pause
    done
done
pause

for port in 32481 32484 34031; do
    if nc -z -w 1 127.0.0.1 "$port" >/dev/null 2>&1; then
        fail "Port $port is occupied; setup cancelled"
    fi
done

if [ ! -x "$WILDFLY_HOME/bin/standalone.sh" ]; then
    test -r "$LAB_DIR/wildfly27.tar.gz" || fail 'Missing wildfly27.tar.gz'
    tar -xzf "$LAB_DIR/wildfly27.tar.gz" -C "$LAB_DIR"
fi
rm -f "$LAB_DIR/wildfly27.tar.gz"

phase 'Initializing database'
env PGOPTIONS='-c lock_timeout=5000 -c statement_timeout=30000' \
    psql -X --no-password -h "$PGHOST" -p "$PGPORT" -U "$DB_USER" -d "$PGDATABASE" \
    -v ON_ERROR_STOP=1 -f "$LAB_DIR/db_init.sql"
pause

mkdir -p "$LAB_DIR/tls" "$LAB_DIR/micro-runtime"
if [ ! -f "$LAB_DIR/tls/direct-api.p12" ]; then
    small_java keytool -genkeypair -alias localhost -keyalg RSA -keysize 2048 \
        -validity 365 -dname CN=se.ifmo.ru -ext SAN=dns:se.ifmo.ru,dns:localhost,ip:127.0.0.1 \
        -storetype PKCS12 -keystore "$LAB_DIR/tls/direct-api.p12" \
        -storepass changeit -keypass changeit
fi
small_java keytool -exportcert -rfc -alias localhost \
    -keystore "$LAB_DIR/tls/direct-api.p12" -storepass changeit \
    -file "$LAB_DIR/server-cert.pem"
trust_dir=$(mktemp -d "$LAB_DIR/tls/trust.XXXXXX")
trap 'rm -rf "$trust_dir"' EXIT
small_java keytool -importcert -noprompt -alias organizations -file "$LAB_DIR/server-cert.pem" \
    -keystore "$trust_dir/organizations-trust.p12" -storetype PKCS12 -storepass changeit
mv -f "$trust_dir/organizations-trust.p12" "$LAB_DIR/tls/organizations-trust.p12"
pause

unzip -p "$LAB_DIR/payara-micro.jar" MICRO-INF/domain/domain.xml | awk '
    /<network-listener / {
        gsub(/ address="[^"]*"/, "")
        sub(/<network-listener /, "<network-listener address=\"127.0.0.1\" ")
        if (/name="http-listener"/) {
            gsub(/ enabled="[^"]*"/, "")
            sub(/<network-listener /, "<network-listener enabled=\"false\" ")
        }
    }
    /<cdi-service / {sub(/enable-concurrent-deployment="true"/, "enable-concurrent-deployment=\"false\"")}
    {print}
' > "$LAB_DIR/micro-domain.xml"
printf '%s\n' 'set configs.config.server-config.network-config.network-listeners.network-listener.http-listener.enabled=false' \
    > "$LAB_DIR/micro-preboot.txt"

phase 'Configuring WildFly 27'
cp "$WILDFLY_HOME/standalone/configuration/standalone.xml" \
    "$WILDFLY_HOME/standalone/configuration/standalone-lab.xml"
cat > "$LAB_DIR/wildfly-setup.cli" <<EOF
embed-server --server-config=standalone-lab.xml --std-out=echo
/subsystem=elytron/key-store=labKS:add(path="$LAB_DIR/tls/direct-api.p12",type=PKCS12,credential-reference={clear-text=changeit})
/subsystem=elytron/key-manager=labKM:add(key-store=labKS,credential-reference={clear-text=changeit})
/subsystem=elytron/server-ssl-context=labSSC:add(key-manager=labKM)
/subsystem=undertow/server=default-server/https-listener=https:write-attribute(name=ssl-context,value=labSSC)
/subsystem=remoting/http-connector=http-remoting-connector:write-attribute(name=connector-ref,value=https)
/subsystem=undertow/server=default-server/http-listener=default:remove
/subsystem=io/worker=default:write-attribute(name=io-threads,value=1)
/subsystem=io/worker=default:write-attribute(name=task-core-threads,value=2)
/subsystem=io/worker=default:write-attribute(name=task-max-threads,value=8)
stop-embedded-server
EOF
small_java "$WILDFLY_HOME/bin/jboss-cli.sh" --file="$LAB_DIR/wildfly-setup.cli"
pause

phase 'Starting Payara Micro'
nohup java -Duser.language=en -Duser.country=US -Djavax.net.ssl.keyStore="$LAB_DIR/tls/direct-api.p12" \
    -Djavax.net.ssl.keyStorePassword=changeit -Djavax.net.ssl.keyStoreType=PKCS12 \
    -jar "$LAB_DIR/payara-micro.jar" --noHazelcast --disablephonehome \
    --rootdir "$LAB_DIR/micro-runtime" --domainconfig "$LAB_DIR/micro-domain.xml" \
    --prebootcommandfile "$LAB_DIR/micro-preboot.txt" \
    --port 32480 --sslport 32481 --sslcert localhost --minhttpthreads 1 --maxhttpthreads 8 \
    --deploy "$LAB_DIR/organizations.war:/" \
    > "$LAB_DIR/micro.log" 2>&1 < /dev/null &
micro_pid=$!
pause

phase 'Starting WildFly 27'
deployments="$WILDFLY_HOME/standalone/deployments"
for marker in deployed failed undeployed pending isdeploying skipdeploy; do
    rm -f "$deployments/orgmanager.war.$marker"
done
cp "$LAB_DIR/orgmanager.war" "$deployments/orgmanager.war.tmp"
mv "$deployments/orgmanager.war.tmp" "$deployments/orgmanager.war"
touch "$deployments/orgmanager.war.dodeploy"
JAVA_OPTS="$JAVA_OPTS -Djavax.net.ssl.trustStore=$LAB_DIR/tls/organizations-trust.p12 -Djavax.net.ssl.trustStorePassword=changeit -Djavax.net.ssl.trustStoreType=PKCS12" \
    nohup "$WILDFLY_HOME/bin/standalone.sh" -c standalone-lab.xml -b 127.0.0.1 -bmanagement 127.0.0.1 \
    -Djboss.socket.binding.port-offset=24041 \
    -Dorganizations.url="$ORG_API_URL" \
    -Dclient.origin="$PUBLIC_ORIGIN" > "$LAB_DIR/wildfly.log" 2>&1 < /dev/null &
wildfly_pid=$!
pause

phase 'Checking HTTPS APIs'
wait_api() {
    label=$1
    url=$2
    pid=$3
    body=$4
    count=0
    while :; do
        if [ -n "$body" ]; then
            status=$(curl -sS --connect-timeout 3 --max-time 15 --cacert "$LAB_DIR/server-cert.pem" \
                -H 'Content-Type: application/xml' -d "$body" -o "$LAB_DIR/check-response.xml" -w '%{http_code}' "$url" 2>/dev/null) || status=000
        else
            status=$(curl -sS --connect-timeout 3 --max-time 15 --cacert "$LAB_DIR/server-cert.pem" \
                -o "$LAB_DIR/check-response.xml" -w '%{http_code}' "$url" 2>/dev/null) || status=000
        fi
        [ "$status" != 200 ] || { printf '%s: HTTP 200\n' "$label"; return; }
        count=$((count + 1))
        if ! kill -0 "$pid" 2>/dev/null || [ "$count" -ge 30 ] || \
            grep -q 'WFLYSRV0026' "$LAB_DIR/wildfly.log"; then
            printf '%s failed, HTTP %s\n' "$label" "$status" >&2
            tail -n 60 "$LAB_DIR/micro.log" >&2
            tail -n 60 "$LAB_DIR/wildfly.log" >&2
            exit 1
        fi
        pause
    done
}
wait_api Organizations "$ORG_API_URL/organizations/search" "$micro_pid" '<organizationListRequest/>'
wait_api People "$PEOPLE_API_URL/persons" "$wildfly_pid" ''
install -d -m 755 "$HOME/public_html" "$WEB_DIR"
install -m 644 "$LAB_DIR/server-cert.pem" "$WEB_DIR/server-cert.pem"

cat > "$LAB_DIR/lab-env.sh" <<EOF
export LAB_DIR='$LAB_DIR'
export ORG_API_URL='$ORG_API_URL'
export PEOPLE_API_URL='$PEOPLE_API_URL'
export CLIENT_ORIGIN='$PUBLIC_ORIGIN'
EOF
