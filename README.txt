DriveEasy Vehicle Rental Management System
OOP Assignment 2 (CCS20704 / DCS20504 / CCS23803)
==================================================

GitHub: https://github.com/penyululz/DriveEasyRental

Requirements: Java JDK 11 or newer (javac and java on PATH).

FILES  (in the eKlas zip the .java files are in src/; on GitHub they are in the top folder)
  src/Rentable.java           interface - common method signatures (polymorphism)
  src/Vehicle.java            base class - constructor, private attributes, getters/setters
  src/Car.java                derived class 1
  src/Motorcycle.java         derived class 2
  src/Van.java                derived class 3
  src/Customer.java           additional class 1
  src/RentalTransaction.java  additional class 2
  src/RentalAgency.java       additional class 3
  src/VehicleRentalApp.java   main class (contains main)
  demo_input.txt              scripted menu choices used for the report's sample output
  sample_output.txt           console output produced by run_demo.bat

HOW TO RUN (Windows)
  Double-click run.bat         -> compiles, then starts the interactive menu
  Double-click run_demo.bat    -> compiles, runs the scripted demo, saves sample_output.txt

HOW TO RUN (any OS, from this folder)
  javac -d out src/*.java        (zip layout)
  javac -d out *.java            (GitHub layout)
  java -cp out VehicleRentalApp
  java -cp out VehicleRentalApp --echo < demo_input.txt

IN AN IDE (NetBeans / IntelliJ / Eclipse / VS Code)
  Create a Java project, copy the nine files from src/ into the default package,
  and run VehicleRentalApp.

SAMPLE DATA
  Customers: CU01 Aisyah (licence D), CU02 Daniel (D, B2), CU03 Kumar (B2)
  Vehicles : C001-C003 cars, M001-M002 motorcycles, V001-V002 vans
  Rental IDs are created as R1001, R1002, ...
