@echo off
REM Compiles the project into the out folder.
REM Works with both layouts: .java files inside src\ (eKlas zip) or in this folder (GitHub).
cd /d "%~dp0"
if not exist out mkdir out
if exist src\VehicleRentalApp.java (
    javac -d out src\*.java
) else (
    javac -d out *.java
)
if %errorlevel%==0 echo Compiled successfully.
