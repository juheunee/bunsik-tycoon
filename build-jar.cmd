@echo off
setlocal
cd /d "%~dp0"
if not exist out mkdir out
if not exist out\app mkdir out\app
dir /s /b BunsikTycoon\src\*.java > out\jar-sources.txt
javac --release 21 -encoding UTF-8 -d out\app @out\jar-sources.txt
if errorlevel 1 exit /b 1
jar --create --file out\bunsik-tycoon.jar --main-class bunsik.client.ClientMain -C out\app bunsik -C BunsikTycoon\resources emoticons -C BunsikTycoon\resources sprites -C BunsikTycoon\resources fonts -C BunsikTycoon\resources food
exit /b %errorlevel%
