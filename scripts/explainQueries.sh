#!/bin/bash
# Runs sql/explain_queries.sql before and after creating the indexes,
# and saves the results to before.txt and after.txt.
#
# run the following command in the VeriAuto folder
#
# ./scripts/explain_queries.sh

cd "$(dirname "$0")/.."

DB_NAME=$USER'_project_DB'

# 1. start with a database that has no indexes
./scripts/setupDB.sh > /dev/null

# 2. before results
psql -h localhost -p $PGPORT $DB_NAME -f sql/explain-queries.sql > before.txt

# 3. create the indexes
psql -h localhost -p $PGPORT $DB_NAME -f sql/create-indexes.sql > /dev/null 2>&1

# 4. after results
psql -h localhost -p $PGPORT $DB_NAME -f sql/explain-queries.sql > after.txt

# 5. show both
echo "========== BEFORE INDEXES =========="
cat before.txt
echo
echo "========== AFTER INDEXES =========="
cat after.txt