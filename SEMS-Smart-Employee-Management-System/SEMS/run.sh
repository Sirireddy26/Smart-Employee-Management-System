#!/bin/bash
# Runs the Smart Employee Management System.
# Builds automatically the first time if bin/ doesn't exist yet.

cd "$(dirname "$0")"

if [ ! -d "bin" ] || [ -z "$(find bin -name '*.class' 2>/dev/null)" ]; then
    echo "No build found -- compiling first..."
    ./build.sh
fi

java -cp "bin:lib/sqlite-jdbc-3.42.0.0.jar" com.sems.Main
