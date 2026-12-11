import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * RentalAgency - ADDITIONAL CLASS 3: the "manager" class that ties the whole
 * system together.
 *
 * <p>Purpose in the system: it owns the fleet of vehicles, the list of
 * registered customers and the history of rental transactions (aggregation /
 * composition - "has-a" relationships), and offers the business operations
 * the main program calls: add vehicles, register customers, rent, return,
 * compare prices and print a business report.</p>
 *
 * <p>Thought process: by keeping the lists private and only exposing
 * read-only views, no outside code can, for example, delete a vehicle from the
 * fleet or mark a car as available without going through the rules in this
 * class. This keeps the vehicles' availability flags consistent with the
 * rental records.</p>
 */
public class RentalAgency {

    /** Name of the branch, e.g. "DriveEasy Shah Alam". */
    private final String agencyName;
    /** Every vehicle owned by the agency. Declared with the BASE type so it can hold any subclass. */
    private final List<Vehicle> fleet;
    /** Every registered customer. */
    private final List<Customer> customers;
    /** Every rental ever made (active and closed). */
    private final List<RentalTransaction> rentals;
    /** Money collected from closed rentals. */
    private double totalRevenue;

    /** Constructor - creates an empty agency. */
    public RentalAgency(String agencyName) {
        this.agencyName = agencyName;
        this.fleet = new ArrayList<>();
        this.customers = new ArrayList<>();
        this.rentals = new ArrayList<>();
        this.totalRevenue = 0;
    }

    // ----- getters (read-only views protect the internal lists) -----
    /** @return agency name */
    public String getAgencyName() { return agencyName; }

    /** @return revenue from closed rentals */
    public double getTotalRevenue() { return totalRevenue; }

    /** @return an unmodifiable view of the fleet */
    public List<Vehicle> getFleet() { return Collections.unmodifiableList(fleet); }

    /** @return an unmodifiable view of the customers */
    public List<Customer> getCustomers() { return Collections.unmodifiableList(customers); }

    // ----- registration -----
    /**
     * Adds a vehicle unless another vehicle already uses the same ID.
     * @param vehicle any Vehicle subclass (Car, Motorcycle, Van ...)
     * @return true if added
     */
    public boolean addVehicle(Vehicle vehicle) {
        if (findVehicle(vehicle.getVehicleId()) != null) {
            System.out.println("  ! Vehicle ID " + vehicle.getVehicleId() + " already exists.");
            return false;
        }
        fleet.add(vehicle);
        return true;
    }

    /**
     * Registers a customer unless the ID is already taken.
     * @param customer new customer
     * @return true if registered
     */
    public boolean registerCustomer(Customer customer) {
        if (findCustomer(customer.getCustomerId()) != null) {
            System.out.println("  ! Customer ID " + customer.getCustomerId() + " already exists.");
            return false;
        }
        customers.add(customer);
        return true;
    }

    // ----- searching (linear search with loops) -----
    /**
     * @param vehicleId ID to look for (case-insensitive)
     * @return the vehicle, or null if not found
     */
    public Vehicle findVehicle(String vehicleId) {
        for (Vehicle v : fleet) {
            if (v.getVehicleId().equalsIgnoreCase(vehicleId)) {
                return v;
            }
        }
        return null;
    }

    /**
     * @param customerId ID to look for (case-insensitive)
     * @return the customer, or null if not found
     */
    public Customer findCustomer(String customerId) {
        for (Customer c : customers) {
            if (c.getCustomerId().equalsIgnoreCase(customerId)) {
                return c;
            }
        }
        return null;
    }

    /**
     * Uses a classic while loop to find an ACTIVE rental by ID.
     * @param rentalId e.g. "R1001"
     * @return the rental, or null
     */
    private RentalTransaction findActiveRental(String rentalId) {
        int i = 0;
        while (i < rentals.size()) {
            RentalTransaction r = rentals.get(i);
            if (r.getRentalId().equalsIgnoreCase(rentalId) && r.isActive()) {
                return r;
            }
            i++;
        }
        return null;
    }

    // ----- displaying -----
    /**
     * Shows vehicles in the fleet. displayInfo() is polymorphic: each object
     * prints its own subclass-specific details.
     * @param onlyAvailable true to hide vehicles that are currently rented
     */
    public void displayFleet(boolean onlyAvailable) {
        int shown = 0;
        for (Vehicle v : fleet) {
            if (onlyAvailable && !v.isAvailable()) {
                continue;               // skip rented vehicles
            }
            v.displayInfo();            // dynamic binding chooses Car/Motorcycle/Van version
            shown++;
        }
        if (shown == 0) {
            System.out.println("  (no vehicles to show)");
        }
    }

    /** Shows every registered customer. */
    public void displayCustomers() {
        for (Customer c : customers) {
            c.displayInfo();
        }
    }

    // ----- core business operations -----
    /**
     * Rents a vehicle after checking every business rule in order.
     *
     * @param customerId who wants to rent
     * @param vehicleId  which vehicle
     * @param days       number of days
     * @return the new transaction, or null if any rule failed
     */
    public RentalTransaction rentVehicle(String customerId, String vehicleId, int days) {
        Customer customer = findCustomer(customerId);
        Vehicle vehicle = findVehicle(vehicleId);

        // Nested if / else-if chain: each rule must pass before the next is checked
        if (customer == null) {
            System.out.println("  ! Customer " + customerId + " not found.");
        } else if (vehicle == null) {
            System.out.println("  ! Vehicle " + vehicleId + " not found.");
        } else if (!vehicle.isAvailable()) {
            System.out.println("  ! " + vehicle + " is already rented.");
        } else if (!customer.canDrive(vehicle)) {
            System.out.println("  ! " + customer.getName() + " does not hold the right licence for "
                    + vehicle.getVehicleType() + ".");
        } else if (days < 1 || days > 30) {
            System.out.println("  ! Rental period must be between 1 and 30 days.");
        } else {
            RentalTransaction rental = new RentalTransaction(customer, vehicle, days);
            vehicle.setAvailable(false);
            rentals.add(rental);
            System.out.println("  Rental " + rental.getRentalId() + " created.");
            return rental;
        }
        return null;
    }

    /**
     * Returns a vehicle: closes the rental, frees the vehicle, takes payment
     * and rewards loyalty points.
     *
     * @param rentalId   ID of the active rental
     * @param actualDays days the vehicle was actually kept
     * @return the closed transaction, or null if not found
     */
    public RentalTransaction returnVehicle(String rentalId, int actualDays) {
        RentalTransaction rental = findActiveRental(rentalId);
        if (rental == null) {
            System.out.println("  ! No active rental with ID " + rentalId + ".");
            return null;
        }
        if (actualDays < 1) {
            System.out.println("  ! Actual days must be at least 1.");
            return null;
        }
        rental.completeRental(actualDays);
        rental.getVehicle().setAvailable(true);
        totalRevenue += rental.getTotalCost();
        rental.getCustomer().addLoyaltyPoints(rental.getTotalCost());
        return rental;
    }

    /**
     * POLYMORPHISM SHOWCASE: the same call, calculateRentalCost(days), is sent
     * to every object through a reference of the INTERFACE type Rentable, and
     * each object answers with its own pricing rule.
     *
     * @param days number of days to quote
     */
    public void compareRentalCosts(int days) {
        System.out.printf("  %-24s %-11s %12s%n", "Vehicle", "Type", "Cost (RM)");
        Rentable cheapest = null;
        double cheapestCost = Double.MAX_VALUE;
        for (Vehicle v : fleet) {
            Rentable item = v;                            // upcast to the interface type
            double cost = item.calculateRentalCost(days); // same signature, different behaviour
            System.out.printf("  %-24s %-11s %12.2f%n",
                    v.getBrand() + " " + v.getModel(), item.getVehicleType(), cost);
            if (cost < cheapestCost) {
                cheapestCost = cost;
                cheapest = item;
            }
        }
        if (cheapest != null) {
            System.out.printf("  => Cheapest for %d day(s): %s at RM %.2f%n", days, cheapest, cheapestCost);
        }
    }

    /**
     * Prints a management report. Uses instanceof inside a loop to count each
     * subclass, and an array of counters with a for loop to print them.
     */
    public void generateReport() {
        int[] counts = new int[3];      // index 0 = Car, 1 = Motorcycle, 2 = Van
        int rented = 0;
        for (Vehicle v : fleet) {
            if (v instanceof Car) {
                counts[0]++;
            } else if (v instanceof Motorcycle) {
                counts[1]++;
            } else if (v instanceof Van) {
                counts[2]++;
            }
            if (!v.isAvailable()) {
                rented++;
            }
        }
        String[] labels = {"Cars", "Motorcycles", "Vans"};
        System.out.println("  ===== " + agencyName + " - Business Report =====");
        for (int i = 0; i < labels.length; i++) {
            System.out.printf("  %-12s: %d%n", labels[i], counts[i]);
        }
        double utilisation = fleet.isEmpty() ? 0 : (rented * 100.0 / fleet.size());
        System.out.printf("  Fleet size  : %d   Currently rented: %d (%.0f%% utilisation)%n",
                fleet.size(), rented, utilisation);

        int active = 0;
        for (RentalTransaction r : rentals) {
            if (r.isActive()) {
                active++;
            }
        }
        System.out.println("  Rentals     : " + rentals.size() + " total, " + active + " active");
        System.out.printf("  Revenue     : RM %.2f%n", totalRevenue);
    }
}
