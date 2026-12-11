/**
 * Rentable - the COMMON INTERFACE of the DriveEasy Vehicle Rental System.
 *
 * <p>Thought process: every vehicle in the fleet can be rented, but each kind
 * of vehicle prices a rental differently (a van may include a driver, a
 * motorcycle may include a helmet, a large car pays a surcharge). An interface
 * lets us fix ONE method signature that every class must honour, while each
 * class is free to supply its own body. This is the basis of polymorphism in
 * the application: the rest of the system only talks to "a Rentable" and never
 * needs to know which concrete class it is holding.</p>
 */
public interface Rentable {

    /** Flat service tax (6%) applied to every rental. A constant shared by all implementers. */
    double SERVICE_TAX_RATE = 0.06;

    /**
     * Calculates the rental cost (before tax and before customer discounts).
     * Every class implements this with the SAME signature but DIFFERENT logic.
     *
     * @param days number of rental days (must be 1 or more)
     * @return the rental cost in RM
     */
    double calculateRentalCost(int days);

    /**
     * @return a short human-readable label for the vehicle category, e.g. "Car"
     */
    String getVehicleType();

    /**
     * Prints all details of the vehicle to the console.
     * Each subclass overrides this to add its own extra details.
     */
    void displayInfo();
}
