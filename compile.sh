#!/bin/sh
cd "$(dirname "$0")"
rm -rf out
find src -name "*.java" > sources.txt
mkdir -p out
javac --release 25 -d out @sources.txt && echo "Compiled successfully." || echo "Compile failed."
