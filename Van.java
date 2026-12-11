/**
 * Van - DERIVED CLASS (subclass) of {@link Vehicle}. A Van "is-a" Vehicle.
 *
 * <p>What it adds to the base class:</p>
 * <ul>
 *   <li>Unique attributes: {@code cargoCapacityKg} and {@code driverIncluded}.</li>
 *   <li>Unique method: {@link #canCarry(double)} - checks a load against the
 *       van's capacity before the customer books it.</li>
 *   <li>Overridden methods: {@link #calculateRentalCost(int)},
 *       {@link #getVehicleType()} and {@link #displayInfo()}.</li>
 * </ul>
 *
 * <p>Pricing rule (polymorphism): base price plus RM 80 per day for a driver
 * (if requested) plus a fixed RM 50 cleaning fee per rental.</p>
 */
public class Van extends Vehicle {

    /** Driver fee per day in RM. */
    private static final double DRIVER_FEE_PER_DAY = 80.0;
    /** One-off cleaning fee charged for every van rental. */
    private static final double CLEANING_FEE = 50.0;

    /** Maximum load in kilograms (must be positive). */
    private double cargoCapacityKg;
    /** true if a company driver comes with the van. */
    private boolean driverIncluded;

    /** Constructor - base data goes to super(...), then the Van-only data. */
    public Van(String vehicleId, String brand, String model, int year, double dailyRate,
               double cargoCapacityKg, boolean driverIncluded) {
        super(vehicleId, brand, model, year, dailyRate);
        setCargoCapacityKg(cargoCapacityKg);
        this.driverIncluded = driverIncluded;
    }

    // ----- getters and setters for the Van-only attributes -----
    /** @return capacity in kg */
    public double getCargoCapacityKg() { return cargoCapacityKg; }

    /** @return true if a driver is included */
    public boolean isDriverIncluded() { return driverIncluded; }

    /** @param cargoCapacityKg positive capacity in kg */
    public final void setCargoCapacityKg(double cargoCapacityKg) {
        if (cargoCapacityKg <= 0) {
            throw new IllegalArgumentException("Cargo capacity must be positive.");
        }
        this.cargoCapacityKg = cargoCapacityKg;
    }

    /** @param driverIncluded whether a driver is included */
    public final void setDriverIncluded(boolean driverIncluded) {
        this.driverIncluded = driverIncluded;
    }

    /**
     * Unique Van behaviour: can this van carry the given load?
     * @param loadKg weight of the customer's goods
     * @return true if the load fits within capacity
     */
    public boolean canCarry(double loadKg) {
        return loadKg > 0 && loadKg <= cargoCapacityKg;
    }

    /**
     * OVERRIDDEN: reuses the parent price, then adds the driver fee and the
     * cleaning fee.
     */
    @Override
    public double calculateRentalCost(int days) {
        double cost = super.calculateRentalCost(days);
        if (driverIncluded) {
            cost += DRIVER_FEE_PER_DAY * days;
        }
        return cost + CLEANING_FEE;
    }

    /** OVERRIDDEN: returns the Van label. */
    @Override
    public String getVehicleType() {
        return "Van";
    }

    /** OVERRIDDEN: shared details plus the Van-only details. */
    @Override
    public void displayInfo() {
        super.displayInfo();
        System.out.printf("     Cargo      : %.0f kg   Driver: %s%n",
                cargoCapacityKg, driverIncluded ? "Included" : "Self-drive");
    }
}
