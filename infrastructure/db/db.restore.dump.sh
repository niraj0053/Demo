#!/bin/bash

# Function to display usage
usage() {
    echo "Usage: $0 -d <database_name> -u <user> -f <dump_file> [-h <host>] [-p <port>]"
    echo "  -d   Name of the database to restore"
    echo "  -u   Username to connect to the database"
    echo "  -f   Path to the SQL dump file"
    echo "  -h   Host of the database (default: localhost)"
    echo "  -p   Port of the database (default: 5432)"
    exit 1
}

# Default values
HOST="localhost"
PORT="5432"

# Parse command-line arguments
while getopts ":d:u:f:h:p:" opt; do
    case "${opt}" in
        d)
            DATABASE_NAME=${OPTARG}
            ;;
        u)
            USERNAME=${OPTARG}
            ;;
        f)
            DUMP_FILE=${OPTARG}
            ;;
        h)
            HOST=${OPTARG}
            ;;
        p)
            PORT=${OPTARG}
            ;;
        *)
            usage
            ;;
    esac
done

# Check if mandatory parameters are provided
if [ -z "${DATABASE_NAME}" ] || [ -z "${USERNAME}" ] || [ -z "${DUMP_FILE}" ]; then
    usage
fi

# Check if dump file exists
if [ ! -f "${DUMP_FILE}" ]; then
    echo "Error: Dump file '${DUMP_FILE}' not found."
    exit 1
fi

# Restore the database
echo "Restoring database '${DATABASE_NAME}' from '${DUMP_FILE}'..."
PGPASSWORD="${PGPASSWORD}" psql -h "${HOST}" -p "${PORT}" -U "${USERNAME}" -d "${DATABASE_NAME}" -f "${DUMP_FILE}"

if [ $? -eq 0 ]; then
    echo "Database restored successfully."
else
    echo "Error occurred during the restore process."
    exit 1
fi

