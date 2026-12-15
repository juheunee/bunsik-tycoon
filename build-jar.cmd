@echo off
setlocal
cd /d "%~dp0"
set "JAVAC=javac"
set "JAR=jar"
if defined JAVA_HOME (
    set "JAVAC=%JAVA_HOME%\bin\javac.exe"
    set "JAR=%JAVA_HOME%\bin\jar.exe"
)
"%JAVAC%" -version
if errorlevel 1 exit /b 1
if not exist out mkdir out
if not exist out\app mkdir out\app
dir /s /b BunsikTycoon\src\*.java > out\jar-sources.txt
"%JAVAC%" --release 21 -encoding UTF-8 -d out\app @out\jar-sources.txt
if errorlevel 1 exit /b 1
"%JAR%" --create --file out\bunsik-tycoon.jar --main-class bunsik.client.ClientMain -C out\app bunsik -C BunsikTycoon\resources emoticons -C BunsikTycoon\resources sprites -C BunsikTycoon\resources fonts -C BunsikTycoon\resources food -C BunsikTycoon\resources sounds
if errorlevel 1 exit /b 1
echo Created: %CD%\out\bunsik-tycoon.jar
exit /b 0
