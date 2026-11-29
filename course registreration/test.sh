#!/bin/sh
cd "$(dirname "$0")" || exit 1
javac -d out $(find src test -name "*.java") && java -cp out com.crs.test.RegistrationServiceTest
