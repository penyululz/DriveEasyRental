@echo off
REM Runs the application with the scripted menu choices in demo_input.txt
REM and saves the console transcript to sample_output.txt.
cd /d "%~dp0"
call "%~dp0compile.bat"
java -cp out VehicleRentalApp --echo < demo_input.txt > sample_output.txt
type sample_output.txt
