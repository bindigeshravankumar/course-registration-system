#!/bin/sh
# Compile and start the application (Linux / macOS)
cd "$(dirname "$0")" || exit 1
javac -d out $(find src -name "*.java") && java -cp out com.crs.main.Main
