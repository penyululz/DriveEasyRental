import java.util.Scanner;

/**
 * VehicleRentalApp - the MAIN CLASS of the DriveEasy Vehicle Rental System.
 *
 * <p>What it does:</p>
 * <ol>
 *   <li>Creates the agency and fills it with objects of the base class and the
 *       derived classes (Car, Motorcycle, Van) and the additional classes
 *       (Customer, RentalTransaction, RentalAgency).</li>
 *   <li>Runs a short guided demonstration of encapsulation (getters, setters,
 *       validation) and polymorphism (a Rentable[] array).</li>
 *   <li>Opens an interactive menu so the user can rent and return vehicles,
 *       compare prices and print a report.</li>
 * </ol>
 *
 * <p>Control structures used here: a do-while loop keeps the menu running,
 * a switch statement dispatches each menu choice, while loops re-ask for
 * input until it is valid, for loops walk through arrays, and try/catch
 * handles rejected values from the setters.</p>
 */
public class VehicleRentalApp {

    /** One Scanner shared by the whole program (reading System.in). */
    private static final Scanner input = new Scanner(System.in);
    /**
     * When the program is started with "--echo" (used by run_demo.bat, which
     * feeds the menu from a text file) every value read is printed back so the
     * saved transcript is readable. On a keyboard this stays false.
     */
    private static boolean echoInput = false;

    /**
     * Program entry point.
     * @param args optional "--echo" flag (see echoInput)
     */
    public static void main(String[] args) {
        // for loop + if: scan the command-line arguments for the optional flag
        for (String arg : args) {
            if (arg.equals("--echo")) {
                echoInput = true;
            }
        }
        System.out.println("==============================================");
        System.out.println("   DRIVEEASY VEHICLE RENTAL MANAGEMENT SYSTEM  ");
        System.out.println("==============================================");

        RentalAgency agency = new RentalAgency("DriveEasy Shah Alam");
        loadSampleData(agency);

        demonstrateEncapsulation();
        demonstratePolymorphism();

        runMenu(agency);
        System.out.println("Thank you for using DriveEasy. Goodbye!");
    }

    /**
     * Instantiates the derived classes and the Customer class and stores them
     * in the agency. A for loop is used to register several customers from
     * parallel arrays.
     */
    private static void loadSampleData(RentalAgency agency) {
        agency.addVehicle(new Car("C001", "Perodua", "Myvi", 2023, 120.0, 5, "Petrol"));
        agency.addVehicle(new Car("C002", "Toyota", "Innova", 2022, 220.0, 8, "Diesel"));
        agency.addVehicle(new Car("C003", "BYD", "Atto 3", 2025, 250.0, 5, "Electric"));
        agency.addVehicle(new Motorcycle("M001", "Honda", "RS150R", 2024, 45.0, 150, true));
        agency.addVehicle(new Motorcycle("M002", "Kawasaki", "Ninja 650", 2023, 180.0, 649, false));
        agency.addVehicle(new Van("V001", "Toyota", "Hiace", 2021, 300.0, 1200, true));
        agency.addVehicle(new Van("V002", "Nissan", "NV200", 2020, 200.0, 700, false));

        String[] ids      = {"CU01", "CU02", "CU03"};
        String[] names    = {"Aisyah Rahman", "Daniel Lim", "Kumar Selvam"};
        String[] ics      = {"010203-10-1234", "990512-14-5678", "020811-08-4321"};
        String[] phones   = {"012-3456789", "017-2223344", "019-8765432"};
        String[] licences = {"D", "D,B2", "B2"};
        for (int i = 0; i < ids.length; i++) {
            agency.registerCustomer(new Customer(ids[i], names[i], ics[i], phones[i], licences[i]));
        }
        System.out.println("Loaded " + agency.getFleet().size() + " vehicles and "
                + agency.getCustomers().size() + " customers.\n");
    }

    /**
     * PART A - instantiates the BASE class directly and shows the constructor,
     * getters, setters and the validation that protects the private data.
     */
    private static void demonstrateEncapsulation() {
        System.out.println("--- PART A: Base class, getters, setters & encapsulation ---");
        Vehicle generic = new Vehicle("G001", "Proton", "Saga", 2019, 100.0);
        System.out.println("Created with constructor : " + generic);
        System.out.println("getBrand() / getYear()   : " + generic.getBrand() + " / " + generic.getYear()
                + "  (age " + generic.getAge() + " years)");

        generic.setDailyRate(110.0);   // valid change through a setter
        generic.setModel("Saga MC2");
        System.out.printf("After setDailyRate(110) and setModel(\"Saga MC2\"): %s @ RM %.2f/day%n",
                generic.getModel(), generic.getDailyRate());

        // The setters refuse invalid data. Each bad value is tried in a loop and caught.
        double[] badRates = {-50.0, 0.0};
        for (double rate : badRates) {
            try {
                generic.setDailyRate(rate);
            } catch (IllegalArgumentException e) {
                System.out.println("setDailyRate(" + rate + ") rejected -> " + e.getMessage());
            }
        }
        try {
            generic.setYear(2035);
        } catch (IllegalArgumentException e) {
            System.out.println("setYear(2035) rejected      -> " + e.getMessage());
        }
        System.out.printf("Rate is still RM %.2f - the object was never put in an invalid state.%n%n",
                generic.getDailyRate());
    }

    /**
     * PART B - polymorphism with an array of the INTERFACE type. The same
     * method call produces a different result for each object.
     */
    private static void demonstratePolymorphism() {
        System.out.println("--- PART B: Polymorphism through the Rentable interface (7 days) ---");
        Rentable[] items = {
            new Vehicle("G002", "Proton", "Persona", 2020, 100.0),
            new Car("X001", "Honda", "BR-V", 2024, 100.0, 7, "Petrol"),
            new Motorcycle("X002", "Yamaha", "Y16ZR", 2024, 100.0, 155, true),
            new Van("X003", "Toyota", "Hiace", 2022, 100.0, 1000, true)
        };
        // Same daily rate (RM100) and same call - but four different answers.
        for (Rentable item : items) {
            System.out.printf("  %-11s calculateRentalCost(7) = RM %7.2f%n",
                    item.getVehicleType(), item.calculateRentalCost(7));
        }
        System.out.println();
    }

    /** Interactive menu: a do-while loop that repeats until the user picks 0. */
    private static void runMenu(RentalAgency agency) {
        int choice;
        do {
            System.out.println("\n----------------- MAIN MENU -----------------");
            System.out.println(" 1. View all vehicles        2. View available vehicles");
            System.out.println(" 3. View customers           4. Rent a vehicle");
            System.out.println(" 5. Return a vehicle         6. Compare rental prices");
            System.out.println(" 7. Business report          8. Check van cargo fit");
            System.out.println(" 0. Exit");
            choice = readInt("Choose an option: ", 0, 8);

            switch (choice) {
                case 1:
                    agency.displayFleet(false);
                    break;
                case 2:
                    agency.displayFleet(true);
                    break;
                case 3:
                    agency.displayCustomers();
                    break;
                case 4: {
                    String cid = readText("Customer ID: ");
                    String vid = readText("Vehicle ID : ");
                    int days = readInt("Days (1-30): ", 1, 30);
                    RentalTransaction rental = agency.rentVehicle(cid, vid, days);
                    if (rental != null) {
                        rental.printReceipt();
                    }
                    break;
                }
                case 5: {
                    String rid = readText("Rental ID  : ");
                    int actual = readInt("Actual days kept: ", 1, 60);
                    RentalTransaction closed = agency.returnVehicle(rid, actual);
                    if (closed != null) {
                        closed.printReceipt();
                        System.out.println("  " + closed.getCustomer().getName() + " now has "
                                + closed.getCustomer().getLoyaltyPoints() + " loyalty points.");
                    }
                    break;
                }
                case 6:
                    agency.compareRentalCosts(readInt("Quote for how many days? ", 1, 30));
                    break;
                case 7:
                    agency.generateReport();
                    break;
                case 8:
                    checkCargo(agency);
                    break;
                case 0:
                    break;
                default:
                    System.out.println("Invalid option."); // unreachable because readInt validates
            }
        } while (choice != 0);
    }

    /**
     * Uses a Van-only method. The fleet is a list of Vehicle, so we must check
     * the runtime type with instanceof and downcast before calling canCarry().
     */
    private static void checkCargo(RentalAgency agency) {
        double load = readInt("Load weight in kg: ", 1, 5000);
        boolean found = false;
        for (Vehicle v : agency.getFleet()) {
            if (v instanceof Van) {
                Van van = (Van) v;
                String verdict = van.canCarry(load) ? "OK" : "too heavy";
                System.out.printf("  %-18s capacity %5.0f kg -> %s%n", van.toString(),
                        van.getCargoCapacityKg(), verdict);
                found = true;
            }
        }
        if (!found) {
            System.out.println("  No vans in the fleet.");
        }
    }

    /**
     * Reads a whole number in [min, max]. A while loop keeps asking until the
     * input is valid, so a typing mistake never crashes the program.
     */
    private static int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            if (!input.hasNextLine()) {          // end of input (e.g. piped file finished)
                return 0;
            }
            String line = input.nextLine().trim();
            if (echoInput) {
                System.out.println(line);
            }
            try {
                int value = Integer.parseInt(line);
                if (value >= min && value <= max) {
                    return value;
                }
                System.out.println("  Please enter a number from " + min + " to " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("  '" + line + "' is not a number. Try again.");
            }
        }
    }

    /** Reads a non-empty line of text, re-asking while it is blank. */
    private static String readText(String prompt) {
        String line = "";
        while (line.isEmpty()) {
            System.out.print(prompt);
            if (!input.hasNextLine()) {
                return "";
            }
            line = input.nextLine().trim();
            if (echoInput) {
                System.out.println(line);
            }
        }
        return line;
    }
}
