/**
 * Customer - ADDITIONAL CLASS 1: represents a person who rents vehicles.
 *
 * <p>Purpose in the system: holds the renter's identity, driving licences and
 * loyalty points, and decides whether the customer is legally allowed to drive
 * a given vehicle.</p>
 *
 * <p>Data privacy and security (encapsulation): the IC (identity card) number
 * is sensitive personal data. It is stored in a private field and there is
 * deliberately NO getter that returns it in full - other classes can only see
 * a masked version (e.g. "******-**-5678") or ask {@link #verifyIc(String)}
 * whether a typed IC matches. Loyalty points cannot be set directly either;
 * they only grow through {@link #addLoyaltyPoints(double)} after a payment.</p>
 */
public class Customer {

    /** Unique customer ID, e.g. "CU01". Never changes. */
    private final String customerId;
    /** Full name of the customer. */
    private String name;
    /** Malaysian IC number (sensitive - never exposed in full). */
    private final String icNumber;
    /** Contact phone number. */
    private String phone;
    /** Licence classes held, e.g. {"D", "B2"}. D = car/van, B2/B1/B = motorcycles. */
    private String[] licenceClasses;
    /** Loyalty points earned: 1 point for every RM 10 spent. */
    private int loyaltyPoints;

    /**
     * Constructor - initialises the customer. Licence classes are passed as a
     * comma-separated string such as "D,B2" and split into an array.
     */
    public Customer(String customerId, String name, String icNumber, String phone, String licences) {
        if (customerId == null || customerId.isBlank()) {
            throw new IllegalArgumentException("Customer ID cannot be empty.");
        }
        if (icNumber == null || !icNumber.matches("\\d{6}-\\d{2}-\\d{4}")) {
            throw new IllegalArgumentException("IC must follow the format 000000-00-0000.");
        }
        this.customerId = customerId.trim().toUpperCase();
        this.icNumber = icNumber;
        setName(name);
        setPhone(phone);
        setLicenceClasses(licences);
        this.loyaltyPoints = 0;
    }

    // ----- getters -----
    /** @return customer ID */
    public String getCustomerId() { return customerId; }

    /** @return customer name */
    public String getName() { return name; }

    /** @return phone number */
    public String getPhone() { return phone; }

    /** @return current loyalty points */
    public int getLoyaltyPoints() { return loyaltyPoints; }

    /** @return a COPY of the licence array, so callers cannot modify the original */
    public String[] getLicenceClasses() { return licenceClasses.clone(); }

    /** @return the IC with all but the last 4 digits hidden, e.g. "******-**-5678" */
    public String getMaskedIc() {
        return "******-**-" + icNumber.substring(icNumber.length() - 4);
    }

    // ----- setters (with validation) -----
    /** @param name non-empty name */
    public final void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be empty.");
        }
        this.name = name.trim();
    }

    /** @param phone Malaysian mobile number such as 012-3456789 */
    public final void setPhone(String phone) {
        if (phone == null || !phone.matches("01\\d-\\d{7,8}")) {
            throw new IllegalArgumentException("Phone must look like 012-3456789.");
        }
        this.phone = phone;
    }

    /** @param licences comma-separated licence classes, e.g. "D,B2" */
    public final void setLicenceClasses(String licences) {
        if (licences == null || licences.isBlank()) {
            this.licenceClasses = new String[0];   // a customer may hold no licence yet
            return;
        }
        String[] parts = licences.split(",");
        for (int i = 0; i < parts.length; i++) {   // normalise every entry
            parts[i] = parts[i].trim().toUpperCase();
        }
        this.licenceClasses = parts;
    }

    // ----- behaviour -----
    /**
     * Checks a typed IC against the stored one without ever revealing it.
     * @param typedIc IC typed at the counter
     * @return true if it matches
     */
    public boolean verifyIc(String typedIc) {
        return icNumber.equals(typedIc);
    }

    /**
     * @param licenceClass e.g. "D"
     * @return true if the customer holds that licence class
     */
    public boolean hasLicence(String licenceClass) {
        for (String held : licenceClasses) {
            if (held.equals(licenceClass)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Decides whether this customer may legally drive the vehicle.
     * Uses {@code instanceof} to look at the real (runtime) type of the vehicle:
     * cars and vans need a D licence; a motorcycle needs the licence returned by
     * its own getRequiredLicense(), where a higher class also covers lower ones
     * (B covers B1 and B2, B1 covers B2).
     *
     * @param vehicle the vehicle the customer wants
     * @return true if the customer is licensed for it
     */
    public boolean canDrive(Vehicle vehicle) {
        if (vehicle instanceof Motorcycle) {
            Motorcycle bike = (Motorcycle) vehicle;          // downcast to reach the subclass method
            String needed = bike.getRequiredLicense();
            switch (needed) {
                case "B2":
                    return hasLicence("B2") || hasLicence("B1") || hasLicence("B");
                case "B1":
                    return hasLicence("B1") || hasLicence("B");
                default:
                    return hasLicence("B");
            }
        }
        return hasLicence("D");                              // Car, Van or generic Vehicle
    }

    /**
     * Adds loyalty points after a payment: 1 point per full RM 10 spent.
     * @param amountSpent amount paid in RM
     */
    public void addLoyaltyPoints(double amountSpent) {
        if (amountSpent > 0) {
            loyaltyPoints += (int) (amountSpent / 10);
        }
    }

    /**
     * Membership tier, derived from points (not stored, so it can never be out of date).
     * @return "Gold", "Silver" or "Standard"
     */
    public String getMembershipTier() {
        if (loyaltyPoints >= 100) {
            return "Gold";
        } else if (loyaltyPoints >= 50) {
            return "Silver";
        }
        return "Standard";
    }

    /** @return discount rate for this tier: Gold 10%, Silver 5%, Standard 0% */
    public double getDiscountRate() {
        switch (getMembershipTier()) {
            case "Gold":   return 0.10;
            case "Silver": return 0.05;
            default:       return 0.0;
        }
    }

    /** Prints the customer's public profile (note: IC is masked). */
    public void displayInfo() {
        System.out.println("  " + customerId + " - " + name + "  IC: " + getMaskedIc()
                + "  Tel: " + phone);
        System.out.println("     Licences: " + String.join(", ", licenceClasses)
                + "   Points: " + loyaltyPoints + " (" + getMembershipTier() + ")");
    }
}
