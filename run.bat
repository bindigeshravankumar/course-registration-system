@echo off
cd /d "%~dp0"
dir /s /b src\*.java > sources.txt
javac -d out @sources.txt && java -cp out com.crs.main.Main
