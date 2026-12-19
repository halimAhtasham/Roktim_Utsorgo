#!/usr/bin/env bash
# Runs in the backup container: one backup a day, named by day of the month, so 28 to 31 are kept.
set -uo pipefail
umask 077
while true; do
  file="/backups/donors-day-$(date +%d).sql.gz"
  if mysqldump -hdb -udonor_app --single-transaction --no-tablespaces blood_donation | gzip > "$file.part"; then
    mv "$file.part" "$file"
    echo "$(date -Is) saved $file"
    sleep 86400
  else
    rm -f "$file.part"
    echo "$(date -Is) BACKUP FAILED, trying again in 10 minutes" >&2
    sleep 600
  fi
done
