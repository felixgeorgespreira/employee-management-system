#!/bin/sh
# Compile and run the Employee Management System (Mac/Linux).
# Usage: ./run.sh            normal
#        ./run.sh --dark-bar  use the Windows-style dark title bar (preview on Mac)
cd "$(dirname "$0")" || exit 1

if ! command -v javac >/dev/null 2>&1; then
    echo "Java JDK not found. Install JDK 17 or newer from https://adoptium.net and try again."
    exit 1
fi
if [ ! -f db.properties ]; then
    echo "db.properties is missing. Copy db.properties.example to db.properties and configure your own database."
    exit 1
fi

EXTRA=""
[ "$1" = "--dark-bar" ] && EXTRA="-Dems.customTitleBar=true"

rm -rf out
# -sourcepath compiles Main and every class it uses (works even if the folder path has spaces)
javac -encoding UTF-8 -d out -sourcepath src src/com/companyz/ems/Main.java || exit 1
java $EXTRA -cp "out:lib/mysql-connector-j-9.1.0.jar" com.companyz.ems.Main db.properties
