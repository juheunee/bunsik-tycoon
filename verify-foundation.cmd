@echo off
setlocal
cd /d "%~dp0"
if not exist out mkdir out
dir /s /b BunsikTycoon\src\*.java > out\foundation-sources.txt
echo BunsikTycoon\test\bunsik\common\FoundationTest.java>> out\foundation-sources.txt
javac --release 21 -encoding UTF-8 -d out @out\foundation-sources.txt
if errorlevel 1 exit /b 1
if not exist out\emoticons mkdir out\emoticons
copy /Y BunsikTycoon\resources\emoticons\*.png out\emoticons\ >nul
if errorlevel 1 exit /b 1
if not exist out\sprites mkdir out\sprites
copy /Y BunsikTycoon\resources\sprites\*.png out\sprites\ >nul
if errorlevel 1 exit /b 1
if not exist out\fonts mkdir out\fonts
copy /Y BunsikTycoon\resources\fonts\DOSMyungjo.ttf out\fonts\ >nul
if errorlevel 1 exit /b 1
if not exist out\food mkdir out\food
copy /Y BunsikTycoon\resources\food\*.png out\food\ >nul
if errorlevel 1 exit /b 1
java -cp out bunsik.common.FoundationTest
exit /b %errorlevel%
