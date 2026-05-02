@echo off
echo Compiling MediTrack...
if not exist out mkdir out
dir /s /b src\*.java > sources.txt
javac -encoding UTF-8 -d out @sources.txt
if %errorlevel% == 0 (
    echo Compilation successful!
    echo.
    echo Run main app  : java -cp out com.airtribe.meditrack.Main
    echo Run tests     : java -cp out com.airtribe.meditrack.test.TestRunner
    echo Load CSV data : java -cp out com.airtribe.meditrack.Main --loadData
) else (
    echo Compilation failed.
)
