#!/bin/bash
# Compiles the Smart Employee Management System.
# Requires a JDK (17 or newer) on your PATH -- run `java -version` / `javac -version` to check.

set -e
cd "$(dirname "$0")"

echo "Compiling SEMS..."
rm -rf bin
mkdir -p bin

find src/main/java -name "*.java" > sources.txt
javac --release 17 -cp "lib/sqlite-jdbc-3.42.0.0.jar" -d bin @sources.txt
rm sources.txt

cp src/main/resources/schema.sql bin/

echo "Build successful. Run ./run.sh to start the application."
