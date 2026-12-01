@echo off
setlocal
set "JAVA=java"
if defined JAVA_HOME set "JAVA=%JAVA_HOME%\bin\java.exe"
set "APP_JAR=%~dp0out\bunsik-tycoon.jar"
if not exist "%APP_JAR%" (
    echo JAR not found. Run build-jar.cmd first.
    exit /b 1
)
"%JAVA%" -cp "%APP_JAR%" bunsik.server.ServerMain
exit /b %errorlevel%
