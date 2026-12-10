#! /bin/bash
# Rebuilds the VeriAuto database from scratch
#
# run the following commands from the VeriAuto folder
#
# for the first time run the following commands first
#   source ./scripts/startPostgreSQL.sh
#   source ./scripts/createPostgreDB.sh
#
# then run ./scripts/setupDB.sh
#
# if you see --More-- before the "Done." just press space to finish loading the rest of the output.

set -e

# goes to the VeriAuto folder if we arent already
cd "$(dirname "$0")/.."

DB_NAME="${DB_NAME:-${USER}_project_DB}"
PSQL="psql -h ${PGHOST:-localhost} -p ${PGPORT:-5432} -d $DB_NAME -q -v ON_ERROR_STOP=1"

# runs create-tables.sql which drops and creates the tables and loads the data
echo "Creating tables and loading data in $DB_NAME ..."
$PSQL -1 -f sql/create-tables.sql

echo "Row counts:"
$PSQL -c "
SELECT 'users' AS table_name, COUNT(*) AS row_count FROM users
UNION ALL SELECT 'vehicle', COUNT(*) FROM vehicle
UNION ALL SELECT 'listing', COUNT(*) FROM listing
UNION ALL SELECT 'vehicle_history_report', COUNT(*) FROM vehicle_history_report
UNION ALL SELECT 'service_record', COUNT(*) FROM service_record
UNION ALL SELECT 'saves', COUNT(*) FROM saves
UNION ALL SELECT 'flags', COUNT(*) FROM flags;"

echo "Done."