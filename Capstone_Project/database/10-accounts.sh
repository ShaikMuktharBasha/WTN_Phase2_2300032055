#!/bin/sh
set -eu
case "$MYSQL_PASSWORD" in *[!a-zA-Z0-9_.!@%+=:-]*|'') echo "MYSQL_PASSWORD contains unsupported characters" >&2; exit 1;; esac
for name in auth student faculty course attendance result; do
    mysql --protocol=socket -uroot -p"$MYSQL_ROOT_PASSWORD" <<SQL
CREATE USER IF NOT EXISTS 'portal_${name}'@'%' IDENTIFIED BY '${MYSQL_PASSWORD}';
GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, INDEX, REFERENCES ON ${name}db.* TO 'portal_${name}'@'%';
SQL
done
