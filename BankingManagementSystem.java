import java.util.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

class BankAccount {
    private final int accountNumber;
    private final String holderName;
    private BigDecimal balance;
    private final List<String> transactions = new ArrayList<>();

    public BankAccount(int accountNumber, String holderName, BigDecimal balance) {
        this.accountNumber = accountNumber;
        this.holderName = holderName;
        this.balance = balance;
        addTransaction("Account opened with Rs. " + balance);
    }

    public int getAccountNumber() { return accountNumber; }
    public String getHolderName() { return holderName; }
    public BigDecimal getBalance() { return balance; }
    public String getAccountType() { return "Regular"; }

    public void deposit(BigDecimal amount) {
        validateAmount(amount);
        balance = balance.add(amount);
        addTransaction("Deposited Rs. " + amount);
    }

    public void withdraw(BigDecimal amount) {
        validateAmount(amount);
        if (amount.compareTo(balance) > 0)
            throw new IllegalArgumentException("Insufficient balance.");
        balance = balance.subtract(amount);
        addTransaction("Withdrawn Rs. " + amount);
    }

    public void transferTo(BankAccount receiver, BigDecimal amount) {
        if (receiver == this)
            throw new IllegalArgumentException("Cannot transfer to the same account.");
        withdraw(amount);
        receiver.deposit(amount);
        addTransaction("Transfer to account " + receiver.getAccountNumber());
        receiver.addTransaction("Transfer from account " + accountNumber);
    }

    private void validateAmount(BigDecimal amount) {
        if (amount.signum() <= 0)
            throw new IllegalArgumentException("Amount must be positive.");
    }

    protected void addTransaction(String details) {
        String time = LocalDateTime.now().format(
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"));
        transactions.add(time + " | " + details);
    }

    public void showTransactions() {
        transactions.forEach(System.out::println);
    }

    public void displayAccount() {
        System.out.println("\nAccount Number: " + accountNumber);
        System.out.println("Account Holder: " + holderName);
        System.out.println("Account Type: " + getAccountType());
        System.out.println("Balance: Rs. " + balance);
    }

    public void applyInterest() {
        throw new IllegalArgumentException("Interest is available only for savings accounts.");
    }
}

class SavingsAccount extends BankAccount {
    private final BigDecimal interestRate = new BigDecimal("0.04");

    public SavingsAccount(int id, String name, BigDecimal balance) {
        super(id, name, balance);
    }

    @Override
    public String getAccountType() { return "Savings"; }

    @Override
    public void applyInterest() {
        BigDecimal interest = getBalance().multiply(interestRate)
            .setScale(2, RoundingMode.HALF_UP);
        if (interest.signum() > 0) deposit(interest);
        addTransaction("Interest credited: Rs. " + interest);
        System.out.println("Interest credited: Rs. " + interest);
    }
}

class BankingSystem {
    private final Map<Integer, BankAccount> accounts = new HashMap<>();
    private final Scanner scanner = new Scanner(System.in);
    private int nextAccountNumber = 1001;

    private String read(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private int readInt(String prompt) {
        return Integer.parseInt(read(prompt));
    }

    private BigDecimal readAmount(String prompt) {
        BigDecimal amount = new BigDecimal(read(prompt));
        if (amount.signum() < 0 || amount.stripTrailingZeros().scale() > 2)
            throw new IllegalArgumentException("Enter a non-negative amount with at most two decimal places.");
        return amount.setScale(2);
    }

    private BankAccount findAccount(int id) {
        BankAccount account = accounts.get(id);
        if (account == null)
            throw new IllegalArgumentException("Account not found.");
        return account;
    }

    private BankAccount selectAccount() {
        return findAccount(readInt("Enter account number: "));
    }

    private void createAccount() {
        String name = read("Enter account holder name: ");
        if (name.isEmpty())
            throw new IllegalArgumentException("Name cannot be empty.");
        BigDecimal amount = readAmount("Enter initial deposit: ");
        System.out.println("1. Regular Account\n2. Savings Account");
        int type = readInt("Choose account type: ");
        BankAccount account;
        if (type == 1)
            account = new BankAccount(nextAccountNumber, name, amount);
        else if (type == 2)
            account = new SavingsAccount(nextAccountNumber, name, amount);
        else
            throw new IllegalArgumentException("Invalid account type.");
        accounts.put(nextAccountNumber, account);
        System.out.println("Account created successfully! Account Number: " + nextAccountNumber++);
    }

    private void depositMoney() {
        BankAccount account = selectAccount();
        account.deposit(readAmount("Enter deposit amount: "));
        System.out.println("Deposit successful!");
    }

    private void withdrawMoney() {
        BankAccount account = selectAccount();
        account.withdraw(readAmount("Enter withdrawal amount: "));
        System.out.println("Withdrawal successful!");
    }

    private void transferMoney() {
        BankAccount sender = findAccount(readInt("Sender account number: "));
        BankAccount receiver = findAccount(readInt("Receiver account number: "));
        sender.transferTo(receiver, readAmount("Enter transfer amount: "));
        System.out.println("Transfer successful!");
    }

    private void showAllAccounts() {
        if (accounts.isEmpty()) {
            System.out.println("No accounts available.");
            return;
        }
        accounts.values().stream()
            .sorted(Comparator.comparingInt(BankAccount::getAccountNumber))
            .forEach(BankAccount::displayAccount);
    }

    public void start() {
        while (true) {
            System.out.println("\n========== BANKING MANAGEMENT SYSTEM ==========");
            System.out.println("1. Create Account\n2. Deposit Money\n3. Withdraw Money\n4. Transfer Money\n5. Check Account Details\n6. Transaction History\n7. Apply Savings Interest\n8. View All Accounts\n9. Exit");
            try {
                if (!scanner.hasNextLine()) return;
                switch (readInt("Enter your choice: ")) {
                    case 1: createAccount(); break;
                    case 2: depositMoney(); break;
                    case 3: withdrawMoney(); break;
                    case 4: transferMoney(); break;
                    case 5: selectAccount().displayAccount(); break;
                    case 6: selectAccount().showTransactions(); break;
                    case 7: selectAccount().applyInterest(); break;
                    case 8: showAllAccounts(); break;
                    case 9: System.out.println("Thank you!"); return;
                    default: System.out.println("Invalid choice.");
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (NoSuchElementException e) {
                return;
            }
        }
    }
}

public class BankingManagementSystem {
    public static void main(String[] args) {
        new BankingSystem().start();
    }
}
