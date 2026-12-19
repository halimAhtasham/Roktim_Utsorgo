#!/usr/bin/env bash
# Used by ci.yml: the site runs as it would on Render's free plan, on port 10000
set -uo pipefail
B=http://localhost:10000
failed=0
check() { if [ "$2" = "$3" ]; then echo "PASS $1"; else echo "::error::$1: expected '$2', got '$3'"; failed=1; fi; }
# What Render's proxy adds; the visitor's address is the first argument
as() { local ip=$1; shift; curl -s -H 'X-Forwarded-Proto: https' -H "CF-Connecting-IP: $ip" "$@"; }
# Cookies are Secure, so send the session by hand
open_form() { page=$(as 1.1.1.1 -D head "$B$1"); sid=$(grep -oiE 'JSESSIONID=[A-F0-9]+' head | tail -1); token=$(grep -oE 'name="_csrf"[^>]*value="[^"]+' <<< "$page" | sed 's/.*value="//' | head -1); }
register() { open_form /register; as 1.1.1.1 -H "Cookie: $sid" -o /dev/null -w '%{http_code}' --data-urlencode "_csrf=$token" -d "userName=$1" -d email=ci@example.com -d password=password1 -d city=Dhaka -d age=30 -d phone=01700000000 --data-urlencode bloodGroup=A+ -d consent=true $B/register; }
login() { open_form /login; as 1.1.1.1 -H "Cookie: $sid" -D head -o /dev/null -w '%{redirect_url}' --data-urlencode "_csrf=$token" -d "username=$1" --data-urlencode "password=$2" $B/login; sid=$(grep -oiE 'JSESSIONID=[A-F0-9]+' head | tail -1); echo "$sid" > sid; }

start=$(date -d "$(docker inspect -f '{{.State.StartedAt}}' site)" +%s)
until [ "$(curl -s -o /dev/null -w '%{http_code}' $B/css/account.css)" = 200 ]; do
  [ "$(docker inspect -f '{{.State.Running}}' site)" = true ] || { echo "::error::the app stopped"; docker logs --tail 60 site; exit 1; }
  [ $(($(date +%s) - start)) -lt 600 ] || { echo "::error::not started after 10 minutes"; exit 1; }
  sleep 1
done
echo "::notice::start-up with 0.1 CPU and 512 MB took $(($(date +%s) - start)) seconds"

check "home page" 200 "$(as 1.1.1.1 -o /dev/null -w '%{http_code}' $B/)"
check "secure cookie" 1 "$(as 1.1.1.1 -D - -o /dev/null $B/login | grep -ci 'set-cookie:.*secure')"
check "register" 302 "$(register cidonor)"
check "same name in capitals is refused" 200 "$(register CIDONOR)"
check "log in" "$B/" "$(login cidonor password1 | sed 's#https://localhost:10000/#'$B'/#')"
check "search" 1 "$(as 1.1.1.1 -H "Cookie: $(cat sid)" "$B/api/users/search?bloodGroup=A%2B&city=dhaka" | grep -c cidonor)"
check "log in with capitals" "$B/" "$(login CIDONOR password1 | sed 's#https://localhost:10000/#'$B'/#')"
check "admin log in" "$B/admin" "$(login admin ci-admin-password | sed 's#https://localhost:10000/#'$B'/#')"
check "admin page" 1 "$(as 1.1.1.1 -H "Cookie: $(cat sid)" $B/admin | grep -c '>cidonor<')"
open_form /forgot-password
check "forgot password" 302 "$(as 1.1.1.1 -H "Cookie: $sid" -o /dev/null -w '%{http_code}' --data-urlencode "_csrf=$token" -d email=ci@example.com $B/forgot-password)"
for i in $(seq 31); do last=$(as 2.2.2.2 -H "X-Forwarded-For: 9.9.9.$i" -o /dev/null -w '%{http_code}' -d 'username=a&password=b' $B/login); done
check "too many logins are blocked, whatever address the visitor claims" 429 "$last"
check "other visitors are not blocked" 403 "$(as 3.3.3.3 -o /dev/null -w '%{http_code}' -d 'username=a&password=b' $B/login)"

# 20 visitors at once, then memory
seq 200 | xargs -P 20 -I{} curl -s -o /dev/null -w '%{http_code}\n' -H 'X-Forwarded-Proto: https' $B/ | sort | uniq -c > codes
check "200 page views, 20 at once" "200 200" "$(awk '{print $1, $2}' codes | paste -sd' ')"
check "never ran out of memory" "true false" "$(docker inspect -f '{{.State.Running}} {{.State.OOMKilled}}' site)"
echo "::notice::memory in use after the checks: $(docker stats --no-stream --format '{{.MemUsage}}' site)"
docker restart site > /dev/null; start=$(date +%s)
until [ "$(curl -s -o /dev/null -w '%{http_code}' $B/css/account.css)" = 200 ] || [ $(($(date +%s) - start)) -gt 600 ]; do sleep 1; done
echo "::notice::second start, database already set up: $(($(date +%s) - start)) seconds"
check "donors survive a restart" "$B/" "$(login cidonor password1 | sed 's#https://localhost:10000/#'$B'/#')"
exit $failed
