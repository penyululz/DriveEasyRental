@echo off
REM Compiles every .java file in src into the out folder.
cd /d "%~dp0"
if not exist out mkdir out
javac -d out src\*.java
if %errorlevel%==0 echo Compiled successfully.
