#!/bin/sh
# Builds EmployeeManagementSystem.jar: one double-clickable file containing the app,
# the MySQL driver. Keep db.properties external. Re-run after changing the code.
set -e
cd "$(dirname "$0")"

rm -rf build
mkdir -p build/classes build/driver

# --release 17 lets teammates with Java 17 or newer run it
javac -encoding UTF-8 --release 17 -d build/classes -sourcepath src src/com/companyz/ems/Main.java

# put the MySQL driver classes inside the app jar
(cd build/driver && jar xf ../../lib/mysql-connector-j-9.1.0.jar)
rm -f build/driver/META-INF/MANIFEST.MF
cp -R build/driver/. build/classes/

# Database settings remain external to avoid embedding credentials.


printf 'Main-Class: com.companyz.ems.Main\n' > build/manifest.txt
jar cfm EmployeeManagementSystem.jar build/manifest.txt -C build/classes .
rm -rf build

echo "Built EmployeeManagementSystem.jar. Keep your local db.properties beside it."
