#!/bin/bash
#
set -e

# read database username and password
read -p "Username: " DB_USERNAME
read -sp "Password: " DB_PASSWORD
echo ""


# Prompt the user for the host
read -p "Enter Database Host (default : 127.0.0.1)" DB_HOST
# Assign default value if host is not provided
DB_HOST=${DB_HOST:-"127.0.0.1"}

read -p "Enter Database Port (default : 5433)" DB_PORT
DB_PORT=${DB_PORT:-"5433"}

read -p "Enter Dump Version: " VERSION
VERSION=${VERSION}

# save the generate scripts
save_dump() {
  local DATABASE_NAME=$1
  local VERSION=$2
  local INIT_DB=$3

  mkdir -p ./db-scripts/$DATABASE_NAME
  mkdir -p $INIT_DB

  # Replace only the init.db copy (only latest version needed for DB init)
  echo "Removing old dumps for $DATABASE_NAME from init.db..."
  rm -f $INIT_DB/${DATABASE_NAME}_dump_v*.sql

  echo "${DATABASE_NAME}_dump_v$VERSION.sql"
  cp "${DATABASE_NAME}_dump_v$VERSION.sql" ./db-scripts/$DATABASE_NAME
  cp "${DATABASE_NAME}_dump_v$VERSION.sql" $INIT_DB
  rm "${DATABASE_NAME}_dump_v$VERSION.sql"

}

# Function to split an item by a delimiter and store the parts in variables
split_and_store() {
  local item=$1
  local delimiter=$2

  IFS=$delimiter read -ra parts <<< "$item"
  db_name="${parts[0]}"
  dump_version="${parts[1]}"
}

# Simulate a tuple using an array
 tuple=("customerMgmt" "iam" "programMngrMgmt" "walletCompliance" "walletCommission" "walletmgmt" "walletTransfer" "eventLogging"  "walletTransfer.cbdc" "walletinforetrieval")

# Hardcoded mapping: database name -> actual service DB username
# These must match the *_db_user values in .env and the GRANT statements in each dump
declare -A SERVICE_USERNAMES
SERVICE_USERNAMES["customerMgmt"]="customermgmt"
SERVICE_USERNAMES["iam"]="iam"
SERVICE_USERNAMES["programMngrMgmt"]="programmngr"
SERVICE_USERNAMES["walletCompliance"]="walletcompliance"
SERVICE_USERNAMES["walletCommission"]="walletcommission"
SERVICE_USERNAMES["walletmgmt"]="walletmgmt"
SERVICE_USERNAMES["walletTransfer"]="wallettransfer"
SERVICE_USERNAMES["eventLogging"]="eventlogging"
SERVICE_USERNAMES["walletTransfer.cbdc"]="walletTransfer.cbdc"
SERVICE_USERNAMES["walletinforetrieval"]="walletinforetrieval"

# Iterate over each element in the tuple
#for item in "${tuple[@]}"; do
for db_name in "${tuple[@]}"; do
  echo "Dumping database: $db_name version: $VERSION"
  SERVICE_USER="${SERVICE_USERNAMES[$db_name]}"
  ./db.dump.sh -d $db_name -v $VERSION -s true -u $DB_USERNAME -p $DB_PASSWORD -h $DB_HOST -o $DB_PORT -a "$SERVICE_USER"
  save_dump $db_name $VERSION "./db-scripts/init.db/"
echo "___________________________________"
done

