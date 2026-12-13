#!/usr/bin/env sh
set -eu
cd "$(dirname "$0")"
mkdir -p out
find enterprise -name '*.java' -print > sources.txt
javac -encoding UTF-8 -d out @sources.txt
exec java -cp out enterprise.payroll.PayrollMain
