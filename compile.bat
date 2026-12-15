@echo off
cd /d "%~dp0"
if exist out rmdir /s /q out
mkdir out
dir /s /b src\*.java > sources.txt
javac --release 25 -cp "lib\*" -d out @sources.txt
if %errorlevel%==0 (echo Compiled successfully.) else (echo Compile failed.)
