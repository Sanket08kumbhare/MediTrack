#!/bin/bash
echo "Compiling MediTrack..."
mkdir -p out
find src -name "*.java" > sources.txt
javac -encoding UTF-8 -d out @sources.txt
if [ $? -eq 0 ]; then
    echo "Compilation successful!"
    echo ""
    echo "Run main app  : java -cp out com.airtribe.meditrack.Main"
    echo "Run tests     : java -cp out com.airtribe.meditrack.test.TestRunner"
    echo "Load CSV data : java -cp out com.airtribe.meditrack.Main --loadData"
else
    echo "Compilation failed."
fi
