#!/bin/bash
set -euo pipefail
cd "$(dirname "$0")"

public_path='/~s414257/soa/'
public_url="https://se.ifmo.ru$public_path"
package=/private/tmp/soa-lab2-native
mkdir -p "$package"

mvn -q -f organizations-service/pom.xml clean package
mvn -q -f people-service/pom.xml clean package
(
    cd client
    npm ci
    npm run build -- --base="$public_path"
    printf 'window.LAB_API = { gateway: "%sapi.php" };\n' "$public_path" > dist/config.js
    cp ../deploy/helios/api.php dist/
    jar --create --no-manifest --file "$package/client.zip" -C dist .
)
cp organizations-service/target/organizations.war people-service/target/orgmanager.war \
    setup.sh db_init.sql "$package/"

helios='s414257@se.ifmo.ru'
ssh_dir=$(mktemp -d /tmp/soa-ssh.XXXXXX)
ssh_opts=(-o "ControlPath=$ssh_dir/control" -o ControlMaster=auto -o ControlPersist=120
    -o ServerAliveInterval=15 -o ServerAliveCountMax=4)
cleanup() {
    ssh -p 2222 "${ssh_opts[@]}" -O exit "$helios" >/dev/null 2>&1 || true
    rm -rf "$ssh_dir"
}
trap cleanup EXIT

remote() {
    ssh -p 2222 "${ssh_opts[@]}" "$helios" "$@"
}

check_space() {
    remote 'quota -s || true; df -h "$HOME"; du -sh "$HOME/soa-lab2"' || true
}

runtime=$(remote 'sh -s' <<'SH'
set -eu
mkdir -p "$HOME/soa-lab2"
cd "$HOME/soa-lab2"

rm -f wildfly27.tar.gz
if [ ! -x wildfly-27.0.1.Final/bin/standalone.sh ] || [ ! -s wildfly-27.0.1.Final/jboss-modules.jar ]; then
    if [ -e wildfly-27.0.1.Final ]; then
        printf '%s\n' 'Incomplete WildFly installation in ~/soa-lab2/wildfly-27.0.1.Final' >&2
        exit 1
    fi
    printf '%s\n' wildfly
fi
if ! unzip -tq payara-micro.jar >/dev/null 2>&1; then
    printf '%s\n' payara
fi
SH
)

if grep -Fxq wildfly <<<"$runtime"; then
    if [ ! -s "$package/wildfly27.tar.gz" ]; then
        curl -fL https://repo.maven.apache.org/maven2/org/wildfly/wildfly-dist/27.0.1.Final/wildfly-dist-27.0.1.Final.tar.gz \
            -o "$package/wildfly27.tar.gz.tmp"
        mv "$package/wildfly27.tar.gz.tmp" "$package/wildfly27.tar.gz"
    fi

    if ! ssh -p 2222 "${ssh_opts[@]}" "$helios" '
        set -eu
        cd "$HOME/soa-lab2"
        stage=$(mktemp -d .wildfly.XXXXXX)
        trap '\''rm -rf "$stage"'\'' EXIT
        tar -xzf - -C "$stage"
        test -x "$stage/wildfly-27.0.1.Final/bin/standalone.sh"
        mv "$stage/wildfly-27.0.1.Final" .
    ' < "$package/wildfly27.tar.gz"; then
        check_space
        exit 1
    fi
fi

files=("$package/"{organizations.war,orgmanager.war,client.zip,setup.sh,db_init.sql})
if grep -Fxq payara <<<"$runtime"; then
    if [ ! -s "$package/payara-micro.jar" ]; then
        curl -fL https://repo.maven.apache.org/maven2/fish/payara/extras/payara-micro/6.2025.1/payara-micro-6.2025.1.jar \
            -o "$package/payara-micro.jar.tmp"
        mv "$package/payara-micro.jar.tmp" "$package/payara-micro.jar"
    fi
    files=("$package/payara-micro.jar" "${files[@]}")
fi
if ! scp -P 2222 "${ssh_opts[@]}" "${files[@]}" "$helios:soa-lab2/"; then
    check_space
    exit 1
fi
env_file=.env
keep_remote_env=no
if [[ ! -f "$env_file" ]]; then
    env_file=.env.example
    keep_remote_env=yes
fi
remote "
    set -eu
    cd \"\$HOME/soa-lab2\"
    if [ '$keep_remote_env' = yes ] && [ -f .env ]; then
        exit 0
    fi
    umask 077
    config=\$(mktemp .env.XXXXXX)
    trap 'rm -f \"\$config\"' EXIT
    cat > \"\$config\"
    mv -f \"\$config\" .env
" < "$env_file"
remote 'sh "$HOME/soa-lab2/setup.sh"'

remote 'sh "$HOME/soa-lab2/setup.sh" publish'
curl -fsS --max-time 15 "$public_url" | grep -F 'id="root"' > /dev/null
curl -fsS --max-time 15 "${public_url}config.js" | grep -F "${public_path}api.php" > /dev/null

gateway_url="${public_url}api.php"
check_api() {
    local service=$1
    local path=$2
    local root=$3
    shift 3
    local body
    body=$(curl -fsS --max-time 45 "$@" "$gateway_url?service=$service&path=$path")
    if ! grep -Eq "<${root}([[:space:]]|>)" <<<"$body"; then
        printf 'Unexpected response for %s from %s\n' "$service" "$gateway_url" >&2
        return 1
    fi
}

check_override() {
    local service=$1
    local path=$2
    local method=$3
    shift 3
    local status
    local body="$ssh_dir/override.xml"
    # ID 0 is rejected by both services before any database write.
    status=$(curl -sS --max-time 45 -o "$body" -w '%{http_code}' -X POST \
        -H "X-HTTP-Method-Override: $method" "$@" "$gateway_url?service=$service&path=$path")
    if [[ "$status" != 400 ]] || ! grep -Fq 'int64' "$body"; then
        printf 'Expected validation error for %s %s, got HTTP %s\n' "$method" "$service" "$status" >&2
        return 1
    fi
}

check_api org '%2Forganizations%2Fsearch' organizations \
    -H 'Content-Type: application/xml' --data '<organizationListRequest/>'
check_api people '%2Fpersons' persons
check_override org '%2Forganizations%2F0' PATCH -H 'Content-Type: application/xml' --data '<organization/>'
check_override org '%2Forganizations%2F0' DELETE
check_override people '%2Fpersons%2F0' PATCH -H 'Content-Type: application/xml' --data '<person/>'
check_override people '%2Fpersons%2F0' DELETE

printf '\nClient: %s\n' "$public_url"
