/**
 * Vehicle - the BASE CLASS (superclass) of the DriveEasy Vehicle Rental System.
 *
 * <p>Thought process: Car, Motorcycle and Van all share the same core data
 * (an ID, a brand, a model, a year, a daily rate and an availability flag) and
 * the same core behaviour (rent, return, show details, price a rental). Putting
 * this shared part in one base class avoids repeating code in every subclass;
 * each subclass then only adds what makes it different (inheritance, "is-a").</p>
 *
 * <p>Encapsulation: every attribute is {@code private}. Other classes can only
 * read data through getters and change data through setters, and every setter
 * VALIDATES its input, so a Vehicle can never hold an invalid state such as a
 * negative price or a year in the future.</p>
 *
 * <p>The class implements the {@link Rentable} interface and gives a default
 * implementation of its methods. Subclasses OVERRIDE these methods to change
 * the behaviour (polymorphism).</p>
 */
public class Vehicle implements Rentable {

    // ------------------------------------------------------------------
    // Constants (shared validation limits, cannot be changed at run time)
    // ------------------------------------------------------------------
    /** Oldest manufacturing year the agency accepts into its fleet. */
    private static final int MIN_YEAR = 2000;
    /** Newest manufacturing year accepted (current model year). */
    private static final int MAX_YEAR = 2026;

    // ------------------------------------------------------------------
    // Attributes - all private (encapsulation / data hiding)
    // ------------------------------------------------------------------
    /** Unique fleet ID, e.g. "C001". Never changes after creation, so it has no setter. */
    private final String vehicleId;
    /** Manufacturer, e.g. "Perodua". */
    private String brand;
    /** Model name, e.g. "Myvi". */
    private String model;
    /** Year of manufacture, kept between MIN_YEAR and MAX_YEAR. */
    private int year;
    /** Basic rental price per day in RM; must be greater than zero. */
    private double dailyRate;
    /** true when the vehicle is in the yard and can be rented. */
    private boolean available;

    /**
     * Constructor - initialises every attribute of the base class.
     * It deliberately calls the setters, so the same validation rules apply
     * whether data is set at creation time or changed later.
     *
     * @param vehicleId unique fleet ID
     * @param brand     manufacturer name
     * @param model     model name
     * @param year      year of manufacture
     * @param dailyRate price per day in RM
     */
    public Vehicle(String vehicleId, String brand, String model, int year, double dailyRate) {
        // if-statement: the ID is final, so it is validated here instead of in a setter
        if (vehicleId == null || vehicleId.trim().isEmpty()) {
            throw new IllegalArgumentException("Vehicle ID cannot be empty.");
        }
        this.vehicleId = vehicleId.trim().toUpperCase();
        setBrand(brand);
        setModel(model);
        setYear(year);
        setDailyRate(dailyRate);
        this.available = true; // every new vehicle starts as available
    }

    // ------------------------------------------------------------------
    // Getters - read-only access to the private attributes
    // ------------------------------------------------------------------
    /** @return the unique fleet ID */
    public String getVehicleId() { return vehicleId; }

    /** @return the manufacturer name */
    public String getBrand() { return brand; }

    /** @return the model name */
    public String getModel() { return model; }

    /** @return the year of manufacture */
    public int getYear() { return year; }

    /** @return the basic price per day in RM */
    public double getDailyRate() { return dailyRate; }

    /** @return true if the vehicle can currently be rented */
    public boolean isAvailable() { return available; }

    // ------------------------------------------------------------------
    // Setters - controlled modification with validation.
    // They are declared final: subclasses inherit them but cannot override
    // them, so the validation rules can never be bypassed, and it is safe for
    // the constructor to call them.
    // ------------------------------------------------------------------
    /**
     * Changes the brand. Blank values are rejected.
     * @param brand new manufacturer name
     */
    public final void setBrand(String brand) {
        if (brand == null || brand.trim().isEmpty()) {
            throw new IllegalArgumentException("Brand cannot be empty.");
        }
        this.brand = brand.trim();
    }

    /**
     * Changes the model. Blank values are rejected.
     * @param model new model name
     */
    public final void setModel(String model) {
        if (model == null || model.trim().isEmpty()) {
            throw new IllegalArgumentException("Model cannot be empty.");
        }
        this.model = model.trim();
    }

    /**
     * Changes the year of manufacture. Must be within MIN_YEAR..MAX_YEAR.
     * @param year new year
     */
    public final void setYear(int year) {
        if (year < MIN_YEAR || year > MAX_YEAR) {
            throw new IllegalArgumentException(
                    "Year must be between " + MIN_YEAR + " and " + MAX_YEAR + ".");
        }
        this.year = year;
    }

    /**
     * Changes the daily rate. Zero or negative prices are rejected.
     * @param dailyRate new price per day in RM
     */
    public final void setDailyRate(double dailyRate) {
        if (dailyRate <= 0) {
            throw new IllegalArgumentException("Daily rate must be greater than zero.");
        }
        this.dailyRate = dailyRate;
    }

    /**
     * Changes availability. Only used by RentalAgency when a vehicle is rented
     * or returned, so the flag always matches the real rental records.
     * @param available new availability state
     */
    public final void setAvailable(boolean available) {
        this.available = available;
    }

    // ------------------------------------------------------------------
    // Behaviour
    // ------------------------------------------------------------------
    /**
     * Default pricing for a generic vehicle: dailyRate x days, with a 10%
     * long-term discount for rentals of 7 days or more.
     * Subclasses override this method (polymorphism).
     */
    @Override
    public double calculateRentalCost(int days) {
        validateDays(days);
        double cost = dailyRate * days;
        if (days >= 7) {        // control structure: long-rental discount rule
            cost = cost * 0.90;
        }
        return cost;
    }

    /** @return "Vehicle" for the generic base class; subclasses return their own label. */
    @Override
    public String getVehicleType() {
        return "Vehicle";
    }

    /** Prints the details shared by ALL vehicles. Subclasses call super.displayInfo() and then add their own lines. */
    @Override
    public void displayInfo() {
        System.out.println("  [" + getVehicleType() + "] " + vehicleId + " - " + brand + " " + model
                + " (" + year + ")");
        System.out.printf("     Daily rate : RM %.2f   Status: %s%n",
                dailyRate, available ? "Available" : "Rented");
    }

    /**
     * Calculates how old the vehicle is in years.
     * @return age in years based on the current model year
     */
    public int getAge() {
        return MAX_YEAR - year;
    }

    /**
     * Shared helper used by this class and all subclasses (protected = visible
     * to subclasses only) to reject an invalid number of days.
     * @param days number of rental days
     */
    protected void validateDays(int days) {
        if (days < 1) {
            throw new IllegalArgumentException("Rental days must be at least 1.");
        }
    }

    /** @return a one-line summary, used in menus and receipts */
    @Override
    public String toString() {
        return vehicleId + " " + brand + " " + model + " (" + getVehicleType() + ")";
    }
}
