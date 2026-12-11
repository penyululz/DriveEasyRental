/**
 * Car - DERIVED CLASS (subclass) of {@link Vehicle}. A Car "is-a" Vehicle.
 *
 * <p>What it adds to the base class:</p>
 * <ul>
 *   <li>Unique attributes: {@code numberOfSeats} and {@code fuelType}.</li>
 *   <li>Unique method: {@link #isFamilyFriendly()}.</li>
 *   <li>Overridden methods: {@link #calculateRentalCost(int)},
 *       {@link #getVehicleType()} and {@link #displayInfo()}.</li>
 * </ul>
 *
 * <p>Pricing rule (polymorphism): cars with more than 5 seats (MPVs) pay a 15%
 * surcharge, and electric cars get RM 10 per day off because the agency wants
 * to promote green vehicles.</p>
 */
public class Car extends Vehicle {

    /** Allowed fuel types. Kept private so the list cannot be changed from outside. */
    private static final String[] FUEL_TYPES = {"Petrol", "Diesel", "Hybrid", "Electric"};

    /** Number of passenger seats (2 to 9). */
    private int numberOfSeats;
    /** One of FUEL_TYPES. */
    private String fuelType;

    /**
     * Constructor - passes the shared data to the base-class constructor with
     * {@code super(...)}, then initialises the Car-only attributes.
     */
    public Car(String vehicleId, String brand, String model, int year, double dailyRate,
               int numberOfSeats, String fuelType) {
        super(vehicleId, brand, model, year, dailyRate); // must be the first statement
        setNumberOfSeats(numberOfSeats);
        setFuelType(fuelType);
    }

    // ----- getters and setters for the Car-only attributes -----
    /** @return number of seats */
    public int getNumberOfSeats() { return numberOfSeats; }

    /** @return fuel type */
    public String getFuelType() { return fuelType; }

    /** @param numberOfSeats seats between 2 and 9 */
    public final void setNumberOfSeats(int numberOfSeats) {
        if (numberOfSeats < 2 || numberOfSeats > 9) {
            throw new IllegalArgumentException("A car must have 2 to 9 seats.");
        }
        this.numberOfSeats = numberOfSeats;
    }

    /**
     * Accepts the fuel type only if it is in the allowed list.
     * Uses an enhanced for loop to search the list (case-insensitive).
     * @param fuelType e.g. "Petrol"
     */
    public final void setFuelType(String fuelType) {
        for (String allowed : FUEL_TYPES) {
            if (allowed.equalsIgnoreCase(fuelType)) {
                this.fuelType = allowed; // store with consistent capitalisation
                return;
            }
        }
        throw new IllegalArgumentException("Unknown fuel type: " + fuelType);
    }

    /**
     * Unique Car behaviour: a car is family friendly if it seats at least 7.
     * @return true for 7-seaters and above
     */
    public boolean isFamilyFriendly() {
        return numberOfSeats >= 7;
    }

    /**
     * OVERRIDDEN: starts from the base-class price (which already includes the
     * long-rental discount) and then applies the Car-specific rules.
     */
    @Override
    public double calculateRentalCost(int days) {
        double cost = super.calculateRentalCost(days); // reuse parent logic
        if (numberOfSeats > 5) {
            cost += cost * 0.15;                       // MPV surcharge
        }
        if (fuelType.equals("Electric")) {
            cost -= 10.0 * days;                       // green-vehicle rebate
        }
        return Math.max(cost, 0);
    }

    /** OVERRIDDEN: returns the Car label. */
    @Override
    public String getVehicleType() {
        return "Car";
    }

    /** OVERRIDDEN: prints the shared details, then the Car-only details. */
    @Override
    public void displayInfo() {
        super.displayInfo();
        System.out.println("     Seats      : " + numberOfSeats + "   Fuel: " + fuelType
                + (isFamilyFriendly() ? "   (Family friendly)" : ""));
    }
}
