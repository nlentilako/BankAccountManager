public class PremiumCustomer extends Customer {
    private double minimumBalance;

    public PremiumCustomer(String name, int age, String contact, String address) {
        super(name, age, contact, address);
        this.minimumBalance = 10000.0; // $10,000 minimum balance for premium status
    }

    @Override
    public void displayCustomerDetails() {
        System.out.println("Customer: " + getName() + " (Premium)");
        System.out.println("Age: " + getAge());
        System.out.println("Contact: " + getContact());
        System.out.println("Address: " + getAddress());
        System.out.println("Benefits: No monthly fees, Priority service");
    }

    @Override
    public String getCustomerType() {
        return "Premium";
    }

    // Method to check if fees are waived
    public boolean hasWaivedFees() {
        return true;
    }

    // Getters and setters
    public double getMinimumBalance() {
        return minimumBalance;
    }

    public void setMinimumBalance(double minimumBalance) {
        this.minimumBalance = minimumBalance;
    }
}