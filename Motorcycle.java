/**
 * Motorcycle - DERIVED CLASS (subclass) of {@link Vehicle}. A Motorcycle "is-a" Vehicle.
 *
 * <p>What it adds to the base class:</p>
 * <ul>
 *   <li>Unique attributes: {@code engineCC} and {@code helmetIncluded}.</li>
 *   <li>Unique method: {@link #getRequiredLicense()} - in Malaysia a rider
 *       needs a B2 licence up to 250cc and a full B licence above 500cc.</li>
 *   <li>Overridden methods: {@link #calculateRentalCost(int)},
 *       {@link #getVehicleType()} and {@link #displayInfo()}.</li>
 * </ul>
 *
 * <p>Pricing rule (polymorphism): motorcycles do NOT get the base-class 7-day
 * discount; instead every 5th day is free, and a helmet costs RM 5 per day.</p>
 */
public class Motorcycle extends Vehicle {

    /** Engine capacity in cc (50 to 2000). */
    private int engineCC;
    /** true if the customer rents a helmet together with the bike. */
    private boolean helmetIncluded;

    /** Constructor - base data goes to super(...), then the Motorcycle-only data. */
    public Motorcycle(String vehicleId, String brand, String model, int year, double dailyRate,
                      int engineCC, boolean helmetIncluded) {
        super(vehicleId, brand, model, year, dailyRate);
        setEngineCC(engineCC);
        this.helmetIncluded = helmetIncluded;
    }

    // ----- getters and setters for the Motorcycle-only attributes -----
    /** @return engine capacity in cc */
    public int getEngineCC() { return engineCC; }

    /** @return true if a helmet is included */
    public boolean isHelmetIncluded() { return helmetIncluded; }

    /** @param engineCC engine capacity between 50 and 2000 cc */
    public final void setEngineCC(int engineCC) {
        if (engineCC < 50 || engineCC > 2000) {
            throw new IllegalArgumentException("Engine capacity must be 50-2000 cc.");
        }
        this.engineCC = engineCC;
    }

    /** @param helmetIncluded whether to add a helmet */
    public final void setHelmetIncluded(boolean helmetIncluded) {
        this.helmetIncluded = helmetIncluded;
    }

    /**
     * Unique Motorcycle behaviour: which licence class the rider must hold.
     * Uses an if / else-if / else chain.
     * @return "B2", "B1" or "B"
     */
    public String getRequiredLicense() {
        if (engineCC <= 250) {
            return "B2";
        } else if (engineCC <= 500) {
            return "B1";
        } else {
            return "B";
        }
    }

    /**
     * OVERRIDDEN with completely different logic from the base class:
     * a for loop walks through every day; every 5th day is free.
     */
    @Override
    public double calculateRentalCost(int days) {
        validateDays(days);              // inherited protected helper
        double cost = 0;
        for (int day = 1; day <= days; day++) {
            if (day % 5 != 0) {          // day 5, 10, 15 ... cost nothing
                cost += getDailyRate();  // private field read through the getter
            }
            if (helmetIncluded) {
                cost += 5.0;             // helmet charged every day
            }
        }
        return cost;
    }

    /** OVERRIDDEN: returns the Motorcycle label. */
    @Override
    public String getVehicleType() {
        return "Motorcycle";
    }

    /** OVERRIDDEN: shared details plus the Motorcycle-only details. */
    @Override
    public void displayInfo() {
        super.displayInfo();
        System.out.println("     Engine     : " + engineCC + "cc   Licence: " + getRequiredLicense()
                + "   Helmet: " + (helmetIncluded ? "Yes" : "No"));
    }
}
