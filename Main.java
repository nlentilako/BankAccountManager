import java.util.Scanner;

public class Main {
    private static AccountManager accountManager = new AccountManager();
    private static TransactionManager transactionManager = new TransactionManager();
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        // Pre-populate with sample accounts for demonstration
        initializeSampleData();
        
        boolean running = true;
        while (running) {
            displayMainMenu();
            int choice = getValidIntInput();
            
            switch (choice) {
                case 1:
                    createAccount();
                    break;
                case 2:
                    viewAccounts();
                    break;
                case 3:
                    processTransaction();
                    break;
                case 4:
                    viewTransactionHistory();
                    break;
                case 5:
                    System.out.println("Thank you for using Bank Account Management System!");
                    running = false;
                    break;
                default:
                    System.out.println("Invalid choice. Please enter a number between 1-5.");
                    break;
            }
        }
        scanner.close();
    }

    private static void displayMainMenu() {
        System.out.println();
        System.out.println("BANK ACCOUNT MANAGEMENT - MAIN MENU");
        System.out.println();
        System.out.println("1. Create Account");
        System.out.println("2. View Accounts");
        System.out.println("3. Process Transaction");
        System.out.println("4. View Transaction History");
        System.out.println("5. Exit");
        System.out.println();
        System.out.print("Enter choice: ");
    }

    private static void createAccount() {
        System.out.println();
        System.out.println("ACCOUNT CREATION");
        System.out.println();
        
        System.out.print("Enter customer name: ");
        String name = scanner.nextLine();
        
        System.out.print("Enter customer age: ");
        int age = getValidIntInput();
        
        System.out.print("Enter customer contact: ");
        String contact = scanner.nextLine();
        
        System.out.print("Enter customer address: ");
        String address = scanner.nextLine();
        
        System.out.println();
        System.out.println("Customer type:");
        System.out.println("1. Regular Customer (Standard banking services)");
        System.out.println("2. Premium Customer (Enhanced benefits, min balance $10,000)");
        System.out.print("Select type (1-2): ");
        int customerType = getValidIntInput();
        
        Customer customer;
        if (customerType == 2) {
            customer = new PremiumCustomer(name, age, contact, address);
        } else {
            customer = new RegularCustomer(name, age, contact, address);
        }
        
        System.out.println();
        System.out.println("Account type:");
        System.out.println("1. Savings Account (Interest: 3.5% Min Balance: $500)");
        System.out.println("2. Checking Account (Overdraft: $1,000, Monthly Fee: $10)");
        System.out.print("Select type (1-2): ");
        int accountType = getValidIntInput();
        
        System.out.print("Enter initial deposit amount: $");
        double initialDeposit = getValidDoubleInput();
        
        Account account;
        if (accountType == 2) {
            account = new CheckingAccount(customer, initialDeposit);
        } else {
            account = new SavingsAccount(customer, initialDeposit);
        }
        
        if (accountManager.addAccount(account)) {
            System.out.println();
            System.out.println("✓ Account created successfully!");
            System.out.println("Account Number: " + account.getAccountNumber());
            System.out.println("Customer: " + customer.getName() + " (" + customer.getCustomerType() + ")");
            System.out.println("Account Type: " + account.getAccountType());
            System.out.printf("Initial Balance: $%.2f%n", account.getBalance());
            
            if (account instanceof SavingsAccount) {
                SavingsAccount savings = (SavingsAccount) account;
                System.out.printf("Interest Rate: %.1f%%%n", savings.getInterestRate());
                System.out.printf("Minimum Balance: $%.2f%n", savings.getMinimumBalance());
            } else if (account instanceof CheckingAccount) {
                CheckingAccount checking = (CheckingAccount) account;
                System.out.printf("Overdraft Limit: $%.2f%n", checking.getOverdraftLimit());
                if (customer instanceof PremiumCustomer) {
                    System.out.println("Monthly Fee: Waived (Premium Customer)");
                } else {
                    System.out.printf("Monthly Fee: $%.2f%n", checking.getMonthlyFee());
                }
            }
            System.out.println("Status: " + account.getStatus());
        } else {
            System.out.println("Failed to create account. Maximum account limit reached.");
        }
        
        System.out.println();
        System.out.print("Press Enter to continue...");
        scanner.nextLine();
    }

    private static void viewAccounts() {
        accountManager.viewAllAccounts();
    }

    private static void processTransaction() {
        System.out.println();
        System.out.println("PROCESS TRANSACTION");
        System.out.println();
        
        System.out.print("Enter Account Number: ");
        String accountNumber = scanner.nextLine();
        
        Account account = accountManager.findAccount(accountNumber);
        if (account == null) {
            System.out.println("Account not found!");
            System.out.print("Press Enter to continue...");
            scanner.nextLine();
            return;
        }
        
        System.out.println();
        System.out.println("Account Details:");
        System.out.println("Customer: " + account.getCustomer().getName());
        System.out.println("Account Type: " + account.getAccountType());
        System.out.printf("Current Balance: $%.2f%n", account.getBalance());
        
        System.out.println();
        System.out.println("Transaction type:");
        System.out.println("1. Deposit");
        System.out.println("2. Withdrawal");
        System.out.print("Select type (1-2): ");
        int transactionType = getValidIntInput();
        
        String typeStr = (transactionType == 1) ? "DEPOSIT" : "WITHDRAWAL";
        System.out.print("Enter amount: $");
        double amount = getValidDoubleInput();
        
        boolean success = false;
        double previousBalance = account.getBalance();
        
        if (transactionType == 1) { // Deposit
            success = account.deposit(amount);
        } else { // Withdrawal
            success = account.withdraw(amount);
        }
        
        if (!success) {
            if (transactionType == 1) {
                System.out.println("Deposit failed. Invalid amount.");
            } else {
                if (account instanceof SavingsAccount) {
                    System.out.println("Withdrawal failed. Insufficient funds or would go below minimum balance.");
                } else {
                    System.out.println("Withdrawal failed. Insufficient funds or exceeds overdraft limit.");
                }
            }
            System.out.print("Press Enter to continue...");
            scanner.nextLine();
            return;
        }
        
        // Create transaction record
        Transaction transaction = new Transaction(
            accountNumber, 
            typeStr, 
            amount, 
            account.getBalance()
        );
        
        transactionManager.addTransaction(transaction);
        
        // Display transaction confirmation
        transaction.displayTransactionDetails();
        System.out.printf("Previous Balance: $%.2f%n", previousBalance);
        
        System.out.println();
        System.out.print("Confirm transaction? (Y/N): ");
        String confirmation = scanner.nextLine().trim().toUpperCase();
        
        if (confirmation.equals("Y") || confirmation.equals("YES")) {
            System.out.println();
            System.out.println("✓ Transaction completed successfully!");
        } else {
            // Rollback transaction
            if (transactionType == 1) { // If it was a deposit, remove it
                account.setBalance(previousBalance);
            } else { // If it was a withdrawal, add it back
                account.setBalance(previousBalance);
            }
            System.out.println();
            System.out.println("Transaction cancelled.");
        }
        
        System.out.println();
        System.out.print("Press Enter to continue...");
        scanner.nextLine();
    }

    private static void viewTransactionHistory() {
        System.out.println();
        System.out.println("VIEW TRANSACTION HISTORY");
        System.out.println();
        
        System.out.print("Enter Account Number: ");
        String accountNumber = scanner.nextLine();
        
        transactionManager.viewTransactionsByAccount(accountNumber);
    }

    private static int getValidIntInput() {
        while (true) {
            try {
                String input = scanner.nextLine().trim();
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.print("Invalid input. Please enter a valid number: ");
            }
        }
    }

    private static double getValidDoubleInput() {
        while (true) {
            try {
                String input = scanner.nextLine().trim();
                double value = Double.parseDouble(input);
                if (value < 0) {
                    System.out.print("Please enter a positive value: $");
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.print("Invalid input. Please enter a valid number: $");
            }
        }
    }

    private static void initializeSampleData() {
        // Create sample customers
        Customer customer1 = new RegularCustomer("John Smith", 35, "+1-555-0101", "456 Elm Street, Metropolis");
        Customer customer2 = new RegularCustomer("Sarah Johnson", 28, "+1-555-0102", "789 Oak Avenue, Metropolis");
        Customer customer3 = new PremiumCustomer("Michael Chen", 42, "+1-555-0103", "321 Pine Road, Metropolis");
        Customer customer4 = new RegularCustomer("Emily Brown", 31, "+1-555-0104", "654 Maple Drive, Metropolis");
        Customer customer5 = new PremiumCustomer("David Wilson", 48, "+1-555-0105", "987 Cedar Lane, Metropolis");

        // Create sample accounts
        Account account1 = new SavingsAccount(customer1, 5250.00);
        Account account2 = new CheckingAccount(customer2, 3450.00);
        Account account3 = new SavingsAccount(customer3, 15750.00);
        Account account4 = new CheckingAccount(customer4, 890.00);
        Account account5 = new SavingsAccount(customer5, 25300.00);

        // Add accounts to the manager
        accountManager.addAccount(account1);
        accountManager.addAccount(account2);
        accountManager.addAccount(account3);
        accountManager.addAccount(account4);
        accountManager.addAccount(account5);
    }
}