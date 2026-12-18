#!/bin/bash

# Function to display usage
usage() {
  echo "Usage: $0 -d <database_name> -v <dump_version> -u <username> -p <password> -s <include_schema> -h <host> -o <port> [-a <service_role>]"
  echo "  -d <database_name>    Name of the database to dump"
  echo "  -v <dump_version>     Version of the dump"
  echo "  -u <username>         Username for the database"
  echo "  -p <password>         Password for the database"
  echo "  -s <include_schema>   Include schema in the dump (true/false)"
  echo "  -h <host>             Host address of the database"
  echo "  -o <port>             Port of the database"
  echo "  -a <service_role>     (optional) Actual service DB username if different from lowercased db name"
  exit 1
}

# Parse command line arguments
while getopts ":d:v:u:p:s:h:o:a:" opt; do
  case $opt in
    d) DATABASE=$OPTARG ;;
    v) VERSION=$OPTARG ;;
    u) USERNAME=$OPTARG ;;
    p) PASSWORD=$OPTARG ;;
    s) SCHEMA_ONLY=$OPTARG ;;
    h) HOST=$OPTARG ;;
    o) PORT=$OPTARG ;;
    a) SERVICE_ROLE=$OPTARG ;;
    *) usage ;;
  esac
done

# Check if all required arguments are provided
if [ -z "$DATABASE" ] || [ -z "$VERSION" ] || [ -z "$USERNAME" ] || [ -z "$PASSWORD" ] || [ -z "$SCHEMA_ONLY" ] || [ -z "$HOST" ] || [ -z "$PORT" ]; then
  usage
fi

# Derive the DB username: lowercase the database name, strip dots
DB_ROLE=$(echo "$DATABASE" | tr '[:upper:]' '[:lower:]' | tr -d '.')

# Construct the pg_dump command
# Run pg_dump inside the Docker container to ensure version compatibility
DUMP_FILE="${DATABASE}_dump_v${VERSION}.sql"
DUMP_CMD="pg_dump -h localhost -p 5432 -U $USERNAME --create --no-owner $DATABASE"

# Add the --schema-only flag if specified
if [ "$SCHEMA_ONLY" = "true" ]; then
  DUMP_CMD="$DUMP_CMD --schema-only"
fi

# Run pg_dump inside the container, pipe output to a temp file
TEMP_FILE="${DUMP_FILE}.tmp"
docker exec -e PGPASSWORD=$PASSWORD db $DUMP_CMD > "$TEMP_FILE"

# Post-process the dump:
#   1) Remove all \restrict and \unrestrict <token> lines (security tokens added by pg_dump)
#   2) Inject CREATE USER after the CREATE DATABASE line
#   3) If a service role alias (-a) is provided and differs from DB_ROLE, inject it too
# Post-process the dump:
#   1) Remove all \restrict and \unrestrict <token> lines (security tokens added by pg_dump)
#   2) After CREATE DATABASE, inject idempotent role creation using DO blocks:
#      - The lowercased DB name role (auto-derived owner)
#      - The actual service role passed via -a (what GRANT statements reference)
#      Both use IF NOT EXISTS guards to survive re-runs and 00_create_roles.sql pre-creation.
inject_role() {
  local role_name=$1
  local is_dotted=$2   # pass "dotted" if role name contains a dot (needs ROLE + LOGIN, not USER)
  if [ "$is_dotted" = "dotted" ]; then
    echo "DO \$\$ BEGIN IF NOT EXISTS (SELECT FROM pg_roles WHERE rolname = '${role_name}') THEN CREATE ROLE \"${role_name}\" LOGIN; END IF; END \$\$;"
  else
    echo "DO \$\$ BEGIN IF NOT EXISTS (SELECT FROM pg_roles WHERE rolname = '${role_name}') THEN CREATE USER \"${role_name}\"; END IF; END \$\$;"
  fi
}

DB_ROLE_INJECT=$(inject_role "$DB_ROLE")
if [ -n "$SERVICE_ROLE" ] && [ "$SERVICE_ROLE" != "$DB_ROLE" ]; then
  # Check if the service role contains a dot (e.g. "walletTransfer.cbdc")
  if echo "$SERVICE_ROLE" | grep -q '\.'; then
    ALIAS_INJECT=$(inject_role "$SERVICE_ROLE" "dotted")
  else
    ALIAS_INJECT=$(inject_role "$SERVICE_ROLE")
  fi
else
  ALIAS_INJECT=""
fi

awk -v db_role_inject="$DB_ROLE_INJECT" -v alias_inject="$ALIAS_INJECT" '
  /^\\restrict / { next }
  /^\\unrestrict / { next }
  /^CREATE DATABASE / {
    print
    print db_role_inject
    if (alias_inject != "") print alias_inject
    next
  }
  { print }
' "$TEMP_FILE" > "$DUMP_FILE"

rm -f "$TEMP_FILE"

# Print completion message
echo "Dump completed: $DUMP_FILE"

