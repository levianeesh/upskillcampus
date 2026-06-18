import java.text.SimpleDateFormat;
import java.util.*;

// --- Custom Exception for Error Handling ---
class InsufficientFundsException extends Exception {
    public InsufficientFundsException(String message) {
        super(message);
    }
}

// --- Transaction Model ---
class Transaction {
    private String type;
    private double amount;
    private double resultingBalance;
    private Date date;

    public Transaction(String type, double amount, double resultingBalance) {
        this.type = type;
        this.amount = amount;
        this.resultingBalance = resultingBalance;
        this.date = new Date();
    }

    @Override
    public String toString() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        return String.format("[%s] %-12s | Amount: $%.2f | Balance: $%.2f", 
                sdf.format(date), type, amount, resultingBalance);
    }
}

// --- User Account Model ---
class Account {
    private static long accountCounter = 10000; // Starting account number
    
    private long accountNumber;
    private String name;
    private String address;
    private String contact;
    private String password;
    private double balance;
    private List<Transaction> transactionHistory;

    public Account(String name, String address, String contact, String password, double initialDeposit) {
        this.accountNumber = ++accountCounter;
        this.name = name;
        this.address = address;
        this.contact = contact;
        this.password = password;
        this.balance = initialDeposit;
        this.transactionHistory = new ArrayList<>();
        
        if (initialDeposit > 0) {
            transactionHistory.add(new Transaction("Initial Deposit", initialDeposit, balance));
        }
    }

    // Getters and Setters
    public long getAccountNumber() { return accountNumber; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }
    public double getBalance() { return balance; }
    
    public boolean verifyPassword(String inputPassword) {
        return this.password.equals(inputPassword);
    }

    // Core Banking Operations
    public void deposit(double amount) {
        if (amount > 0) {
            this.balance += amount;
            transactionHistory.add(new Transaction("Deposit", amount, this.balance));
        } else {
            throw new IllegalArgumentException("Deposit amount must be greater than zero.");
        }
    }

    public void withdraw(double amount) throws InsufficientFundsException {
        if (amount <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be greater than zero.");
        }
        if (amount > this.balance) {
            throw new InsufficientFundsException("Insufficient funds. Current balance: $" + this.balance);
        }
        this.balance -= amount;
        transactionHistory.add(new Transaction("Withdrawal", amount, this.balance));
    }

    public void printStatement() {
        System.out.println("\n--- Account Statement for " + accountNumber + " ---");
        if (transactionHistory.isEmpty()) {
            System.out.println("No transactions found.");
        } else {
            for (Transaction t : transactionHistory) {
                System.out.println(t);
            }
        }
        System.out.println("----------------------------------------");
    }
}

// --- Main Application System ---
public class BankingInformationSystem {
    // Persistence: Temporary memory storage using HashMap
    private static Map<Long, Account> accountsDatabase = new HashMap<>();
    private static Scanner scanner = new Scanner(System.in);
    private static Account loggedInUser = null;

    public static void main(String[] args) {
        System.out.println("=========================================");
        System.out.println("  Welcome to the Banking Info System     ");
        System.out.println("=========================================");

        while (true) {
            if (loggedInUser == null) {
                showMainMenu();
            } else {
                showUserMenu();
            }
        }
    }

    // --- 1. User Interface: Main Menu ---
    private static void showMainMenu() {
        System.out.println("\n1. Register New Account");
        System.out.println("2. Login to Account");
        System.out.println("3. Exit System");
        System.out.print("Select an option: ");
        
        String choice = scanner.nextLine();
        switch (choice) {
            case "1": registerUser(); break;
            case "2": loginUser(); break;
            case "3": 
                System.out.println("Thank you for using our Banking System. Goodbye!");
                System.exit(0);
            default: System.out.println("Invalid option. Please try again.");
        }
    }

    // --- 8. User Interface: User Dashboard ---
    private static void showUserMenu() {
        System.out.println("\n--- User Dashboard: " + loggedInUser.getName() + " ---");
        System.out.println("1. Account Management (Update Info)");
        System.out.println("2. Deposit Funds");
        System.out.println("3. Withdraw Funds");
        System.out.println("4. Fund Transfer");
        System.out.println("5. View Account Statement");
        System.out.println("6. Logout");
        System.out.print("Select an option: ");

        String choice = scanner.nextLine();
        try {
            switch (choice) {
                case "1": manageAccount(); break;
                case "2": processDeposit(); break;
                case "3": processWithdrawal(); break;
                case "4": processTransfer(); break;
                case "5": loggedInUser.printStatement(); break;
                case "6": 
                    loggedInUser = null; 
                    System.out.println("Logged out successfully.");
                    break;
                default: System.out.println("Invalid option. Please try again.");
            }
        } catch (Exception e) {
            // 7. Error Handling: Catch-all for unexpected dashboard errors
            System.out.println("Error: " + e.getMessage());
        }
    }

    // --- 1. User Registration Form ---
    private static void registerUser() {
        System.out.println("\n--- Registration Form ---");
        System.out.print("Enter Full Name: ");
        String name = scanner.nextLine();
        System.out.print("Enter Address: ");
        String address = scanner.nextLine();
        System.out.print("Enter Contact Information: ");
        String contact = scanner.nextLine();
        System.out.print("Create a Password: ");
        String password = scanner.nextLine();
        System.out.print("Enter Initial Deposit Amount ($): ");
        
        try {
            double initialDeposit = Double.parseDouble(scanner.nextLine());
            if (initialDeposit < 0) throw new NumberFormatException();
            
            Account newAccount = new Account(name, address, contact, password, initialDeposit);
            accountsDatabase.put(newAccount.getAccountNumber(), newAccount);
            
            System.out.println("\n✅ Registration Successful!");
            System.out.println("Your Unique Account Number is: " + newAccount.getAccountNumber());
        } catch (NumberFormatException e) {
            System.out.println("❌ Invalid amount entered. Registration failed.");
        }
    }

    // --- 6. Password Protection / Login Form ---
    private static void loginUser() {
        System.out.println("\n--- Login Form ---");
        System.out.print("Enter Account Number: ");
        try {
            long accNo = Long.parseLong(scanner.nextLine());
            System.out.print("Enter Password: ");
            String password = scanner.nextLine();

            Account account = accountsDatabase.get(accNo);
            if (account != null && account.verifyPassword(password)) {
                loggedInUser = account;
                System.out.println("✅ Login Successful! Welcome back, " + account.getName());
            } else {
                System.out.println("❌ Invalid Account Number or Password.");
            }
        } catch (NumberFormatException e) {
            System.out.println("❌ Invalid Account Number format.");
        }
    }

    // --- 2. Account Management Form ---
    private static void manageAccount() {
        System.out.println("\n--- Account Management ---");
        System.out.println("Current Name: " + loggedInUser.getName());
        System.out.print("Enter New Name (Press Enter to keep current): ");
        String name = scanner.nextLine();
        if (!name.isEmpty()) loggedInUser.setName(name);

        System.out.println("Current Address: " + loggedInUser.getAddress());
        System.out.print("Enter New Address (Press Enter to keep current): ");
        String address = scanner.nextLine();
        if (!address.isEmpty()) loggedInUser.setAddress(address);

        System.out.println("Current Contact: " + loggedInUser.getContact());
        System.out.print("Enter New Contact (Press Enter to keep current): ");
        String contact = scanner.nextLine();
        if (!contact.isEmpty()) loggedInUser.setContact(contact);

        System.out.println("✅ Account information successfully updated!");
    }

    // --- 3. Deposit Form ---
    private static void processDeposit() {
        System.out.println("\n--- Deposit Form ---");
        System.out.print("Enter amount to deposit: $");
        try {
            double amount = Double.parseDouble(scanner.nextLine());
            loggedInUser.deposit(amount);
            System.out.println("✅ Deposit successful! New Balance: $" + loggedInUser.getBalance());
        } catch (NumberFormatException e) {
            System.out.println("❌ Invalid input. Please enter a valid number.");
        } catch (IllegalArgumentException e) {
            System.out.println("❌ " + e.getMessage());
        }
    }

    // --- 3. Withdrawal Form ---
    private static void processWithdrawal() {
        System.out.println("\n--- Withdrawal Form ---");
        System.out.print("Enter amount to withdraw: $");
        try {
            double amount = Double.parseDouble(scanner.nextLine());
            loggedInUser.withdraw(amount); // 7. Error Handling implemented here
            System.out.println("✅ Withdrawal successful! New Balance: $" + loggedInUser.getBalance());
        } catch (NumberFormatException e) {
            System.out.println("❌ Invalid input. Please enter a valid number.");
        } catch (InsufficientFundsException | IllegalArgumentException e) {
            System.out.println("❌ Transaction Failed: " + e.getMessage());
        }
    }

    // --- 4. Fund Transfer Form ---
    private static void processTransfer() {
        System.out.println("\n--- Fund Transfer Form ---");
        System.out.print("Enter Recipient's Account Number: ");
        try {
            long recipientAccNo = Long.parseLong(scanner.nextLine());
            
            if (recipientAccNo == loggedInUser.getAccountNumber()) {
                System.out.println("❌ You cannot transfer funds to yourself.");
                return;
            }

            Account recipient = accountsDatabase.get(recipientAccNo);
            if (recipient == null) {
                System.out.println("❌ Recipient account not found.");
                return;
            }

            System.out.print("Enter amount to transfer: $");
            double amount = Double.parseDouble(scanner.nextLine());

            // Deduct from sender
            loggedInUser.withdraw(amount);
            // Add to recipient
            recipient.deposit(amount);

            System.out.println("✅ Transfer Successful!");
            System.out.println("Transferred Amount: $" + amount);
            System.out.println("Your New Balance: $" + loggedInUser.getBalance());
            // In a real system, you might not show the recipient's balance to the sender,
            // but fulfilling the prompt's explicit requirement here:
            System.out.println("Recipient's New Balance: $" + recipient.getBalance());

        } catch (NumberFormatException e) {
            System.out.println("❌ Invalid input format.");
        } catch (InsufficientFundsException | IllegalArgumentException e) {
            System.out.println("❌ Transfer Failed: " + e.getMessage());
        }
    }
}