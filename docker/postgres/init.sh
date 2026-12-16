#!/bin/bash
set -e

create() {
psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname postgres -v name="$1" -v password="$2" <<'SQL'
CREATE USER :"name" WITH PASSWORD :'password';
CREATE DATABASE :"name" OWNER :"name";
SQL
}

create games "$GAMES_DB_PASSWORD"
create matches "$MATCHES_DB_PASSWORD"
create users "$USERS_DB_PASSWORD"
create authentication "$AUTHENTICATION_DB_PASSWORD"
create players "$PLAYERS_DB_PASSWORD"
