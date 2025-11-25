public class SavingsAccount extends Account {
    private double interestRate;
    private double minimumBalance;

    public SavingsAccount(Customer customer, double initialBalance) {
        super(customer, initialBalance);
        this.interestRate = 3.5; // 3.5% annually
        this.minimumBalance = 500.0; // $500 minimum balance
    }

    @Override
    public void displayAccountDetails() {
        System.out.printf("%-15s %-15s %-9s $%-10.2f %-8s%n", 
            getAccountNumber(), 
            getCustomer().getName(), 
            getAccountType(), 
            getBalance(), 
            getStatus());
        System.out.printf("%-15s Interest Rate: %.1f%% Min Balance: $%.2f%n", 
            "", 
            interestRate, 
            minimumBalance);
    }

    @Override
    public String getAccountType() {
        return "Savings";
    }

    @Override
    public boolean withdraw(double amount) {
        if (amount <= 0) {
            return false;
        }
        
        // Check if withdrawal would bring balance below minimum
        if (getBalance() - amount < minimumBalance) {
            return false;
        }
        
        setBalance(getBalance() - amount);
        return true;
    }

    // Method to calculate interest
    public double calculateInterest() {
        return getBalance() * (interestRate / 100);
    }

    // Getters
    public double getInterestRate() {
        return interestRate;
    }

    public double getMinimumBalance() {
        return minimumBalance;
    }
}