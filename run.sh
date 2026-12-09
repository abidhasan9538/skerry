#!/bin/sh
# Build and launch Skerry from the terminal:   ./run.sh
# Compiles into out/ (separate from Eclipse's bin/) and reads art and audio straight from resources/.
set -e
cd "$(dirname "$0")"
rm -rf out
javac -d out $(find src -name "*.java")
exec java -cp out:resources main.MainClass
