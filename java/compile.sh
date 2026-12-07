#!/bin/sh
# Compiles and runs the VeriAuto Java program
# run the following commands from the VeriAuto folder
#
# ./java/compile.sh

# goes to the java folder
cd "$(dirname "$0")"

# Export classpath with the postgressql driver
export CLASSPATH=$CLASSPATH:$PWD/pg73jdbc3.jar

# compile the java program
javac VeriAuto.java

# run the java program
java VeriAuto $USER"_project_DB" $PGPORT $USER