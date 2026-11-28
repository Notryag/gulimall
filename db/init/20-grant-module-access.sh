#!/bin/bash

(
    set -eo pipefail

    if [[ ! ${MYSQL_USER:-} =~ ^[A-Za-z0-9_.-]+$ ]]; then
        printf '%s\n' 'MYSQL_USER must contain only letters, digits, underscores, periods, or hyphens.' >&2
        exit 1
    fi

    for schema in sms ums oms wms admin; do
        printf 'GRANT ALL PRIVILEGES ON `gulimall\\_%s`.* TO '\''%s'\''@'\''%%'\'';\n' "$schema" "$MYSQL_USER"
    done | MYSQL_PWD="$MYSQL_ROOT_PASSWORD" mysql --protocol=SOCKET --user=root
)
