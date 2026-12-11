@echo off
REM Compiles, then starts the interactive menu-driven application.
cd /d "%~dp0"
call "%~dp0compile.bat"
java -cp out VehicleRentalApp
pause
