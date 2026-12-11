/**
 * RentalTransaction - ADDITIONAL CLASS 2: one rental contract between a
 * customer and a vehicle.
 *
 * <p>Purpose in the system: it links a {@link Customer} to a {@link Vehicle}
 * (association / "has-a"), works out the bill and records whether the vehicle
 * has been returned.</p>
 *
 * <p>Polymorphism in action: the constructor calls
 * {@code vehicle.calculateRentalCost(days)} on a reference of type Vehicle.
 * Java decides AT RUN TIME which version to run - Car's, Motorcycle's or
 * Van's - so this class never needs an if/else on the vehicle type.</p>
 *
 * <p>Encapsulation: the money fields have getters but NO setters, so a bill
 * cannot be altered after it is created. The only way to change state is
 * {@link #completeRental(int)}, which enforces the business rules.</p>
 */
public class RentalTransaction {

    /** Late-return penalty: 150% of the daily rate for each extra day. */
    private static final double LATE_PENALTY_MULTIPLIER = 1.5;
    /** Shared counter used to generate unique rental IDs (R1001, R1002, ...). */
    private static int nextNumber = 1001;

    /** Unique rental ID. */
    private final String rentalId;
    /** Who is renting (association). */
    private final Customer customer;
    /** What is being rented (association). */
    private final Vehicle vehicle;
    /** Number of days booked. */
    private final int daysBooked;
    /** Price from the vehicle's own pricing rule (polymorphic call). */
    private final double baseCost;
    /** Customer's membership tier when the booking was made (the tier may change later). */
    private final String tierAtBooking;
    /** Membership discount in RM. */
    private final double discount;
    /** Service tax in RM. */
    private final double tax;
    /** Late penalty in RM (0 until the vehicle is returned late). */
    private double lateFee;
    /** true while the vehicle is still out with the customer. */
    private boolean active;

    /**
     * Constructor - creates the contract and calculates the bill.
     * @param customer   the renter
     * @param vehicle    the vehicle (any subclass of Vehicle)
     * @param daysBooked number of days, at least 1
     */
    public RentalTransaction(Customer customer, Vehicle vehicle, int daysBooked) {
        this.rentalId = "R" + nextNumber++;
        this.customer = customer;
        this.vehicle = vehicle;
        this.daysBooked = daysBooked;
        this.baseCost = vehicle.calculateRentalCost(daysBooked); // <-- dynamic binding
        this.tierAtBooking = customer.getMembershipTier();
        this.discount = baseCost * customer.getDiscountRate();
        this.tax = (baseCost - discount) * Rentable.SERVICE_TAX_RATE;
        this.lateFee = 0;
        this.active = true;
    }

    // ----- getters (read-only: there are intentionally no setters) -----
    /** @return rental ID */
    public String getRentalId() { return rentalId; }

    /** @return the customer of this rental */
    public Customer getCustomer() { return customer; }

    /** @return the rented vehicle */
    public Vehicle getVehicle() { return vehicle; }

    /** @return days booked */
    public int getDaysBooked() { return daysBooked; }

    /** @return true if the vehicle has not been returned yet */
    public boolean isActive() { return active; }

    /** @return the final amount payable in RM */
    public double getTotalCost() {
        return baseCost - discount + tax + lateFee;
    }

    /**
     * Closes the rental when the vehicle comes back.
     * If it is returned late, a penalty is added for every extra day.
     *
     * @param actualDays how many days the customer really kept the vehicle
     * @return true if closed successfully, false if it was already closed
     */
    public boolean completeRental(int actualDays) {
        if (!active) {
            return false;                       // guard: cannot return twice
        }
        if (actualDays > daysBooked) {
            int extraDays = actualDays - daysBooked;
            lateFee = extraDays * vehicle.getDailyRate() * LATE_PENALTY_MULTIPLIER;
        }
        active = false;
        return true;
    }

    /** Prints a formatted receipt for this rental. */
    public void printReceipt() {
        System.out.println("  ---------------- RECEIPT " + rentalId + " ----------------");
        System.out.println("  Customer : " + customer.getName() + " (" + tierAtBooking + " member)");
        System.out.println("  Vehicle  : " + vehicle);
        System.out.println("  Days     : " + daysBooked);
        System.out.printf("  Base cost: RM %8.2f%n", baseCost);
        if (discount > 0) {
            System.out.printf("  Discount : RM %8.2f-%n", discount);
        }
        System.out.printf("  Tax (6%%) : RM %8.2f%n", tax);
        if (lateFee > 0) {
            System.out.printf("  Late fee : RM %8.2f%n", lateFee);
        }
        System.out.printf("  TOTAL    : RM %8.2f   [%s]%n", getTotalCost(), active ? "ACTIVE" : "CLOSED");
        System.out.println("  ---------------------------------------------");
    }
}
