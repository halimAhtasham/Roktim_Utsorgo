#!/usr/bin/env bash
# Used by ci.yml after the site was started on localhost
set -uo pipefail
failed=0
# The test publishes other ports than a real server; the addresses in the checks stay the real ones
curl() { command curl --connect-to localhost:443:localhost:8443 --connect-to localhost:80:localhost:8081 "$@"; }
check() { if [ "$2" = "$3" ]; then echo "PASS $1"; else echo "::error::$1: expected '$2', got '$3'"; failed=1; fi; }
status() { curl -sk -o /dev/null -w '%{http_code}' "$@"; }
port() { (exec 3<>"/dev/tcp/127.0.0.1/$1") 2> /dev/null && echo open || echo closed; }
db() { docker compose exec -T db sh -c 'MYSQL_PWD=$MYSQL_PASSWORD mysql -N -u$MYSQL_USER blood_donation' 2> /dev/null; }
csrf() { curl -sk -b jar -c jar "https://localhost$1" | grep -oE 'name="_csrf"[^>]*value="[^"]+' | sed 's/.*value="//' | head -1; }

check "only ports 80 and 443 are public" "443 443 80" "$(docker compose -f compose.yaml config | sed -nE 's/^ *published: "(.*)"/\1/p' | sort | paste -sd' ')"
check "HTTPS home page" 200 "$(status https://localhost/)"
check "HTTP redirects to HTTPS" 308 "$(status http://localhost/)"
check "app port is closed" closed "$(port 8080)"
check "database port is closed" closed "$(port 3306)"
check "app does not run as root" no "$(docker compose exec -T app sh -c '[ "$(id -u)" = 0 ] && echo yes || echo no')"
check "secure cookie" 1 "$(curl -sk -D - -o /dev/null https://localhost/login | grep -ci 'set-cookie:.*secure')"

token=$(csrf /register)
check "register" 302 "$(status -b jar --data-urlencode "_csrf=$token" -d userName=cidonor -d email=ci@example.com -d password=password1 -d city=Dhaka -d age=30 -d phone=01700000000 --data-urlencode bloodGroup=A+ -d consent=true https://localhost/register)"
token=$(csrf /login)
check "log in" "https://localhost/" "$(curl -sk -b jar -c jar -o /dev/null -w '%{redirect_url}' --data-urlencode "_csrf=$token" -d username=cidonor -d password=password1 https://localhost/login)"
check "search" 1 "$(curl -sk -b jar https://localhost/api/users/search | grep -c cidonor)"
check "database user only sees its own database" 0 "$(echo "select count(*) from information_schema.schemata where schema_name='mysql'" | db)"

docker compose restart backup > /dev/null 2>&1
for _ in $(seq 60); do docker compose exec -T backup bash -c 'gunzip -c /backups/*.sql.gz 2> /dev/null' | grep -q cidonor && break; sleep 1; done
echo "delete from user" | db
check "donor deleted before restore" 0 "$(echo 'select count(*) from user' | db)"
docker compose exec -T backup bash -c 'gunzip -c /backups/*.sql.gz' | db
check "backup restores the donor" 1 "$(echo "select count(*) from user where user_name='cidonor'" | db)"
exit $failed
