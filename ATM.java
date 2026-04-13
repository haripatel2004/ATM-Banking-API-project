import java.util.*;

public class ATM {

    private Scanner scanner = new Scanner(System.in);
    private BankDatabase bankDB = new BankDatabase();
    private List<Transaction> history = new ArrayList<>();

    public static void main(String[] args) {
        new ATM().start();
    }

    // ---------- LOGIN ----------
    public void start() {
        System.out.println("🏧 Welcome to ATM");

        System.out.print("Enter Account Number: ");
        String accNo = scanner.nextLine();

        System.out.print("Enter PIN: ");
        int pin = scanner.nextInt();

        Account user = bankDB.authenticateUser(accNo, pin);

        if (user == null) {
            System.out.println("❌ Invalid login!");
            return;
        }

        System.out.println("✅ Login successful!");
        menu(user);
    }

    // ---------- MENU ----------
    private void menu(Account user) {
        while (true) {
            System.out.println("\n===== MENU =====");
            System.out.println("1. Check Balance");
            System.out.println("2. Deposit");
            System.out.println("3. Withdraw");
            System.out.println("4. Transfer");
            System.out.println("5. Transactions");
            System.out.println("6. Exit");

            int choice = scanner.nextInt();

            switch (choice) {
                case 1 -> System.out.println("💰 Balance: $" + user.getBalance());
                case 2 -> deposit(user);
                case 3 -> withdraw(user);
                case 4 -> transfer(user);
                case 5 -> showHistory();
                case 6 -> { System.out.println("Goodbye 👋"); return; }
                default -> System.out.println("Invalid option");
            }
        }
    }

    // ---------- DEPOSIT ----------
    private void deposit(Account user) {
        System.out.print("Enter amount: ");
        double amount = scanner.nextDouble();

        user.deposit(amount);
        if (bankDB.updateAccountBalance(user)) {
            history.add(new Transaction("Deposit", amount));
            System.out.println("✅ Deposit successful.");
        } else {
            System.out.println("❌ Deposit failed.");
        }
    }

    // ---------- WITHDRAW ----------
    private void withdraw(Account user) {
        System.out.print("Enter amount: ");
        double amount = scanner.nextDouble();

        if (user.withdraw(amount)) {
            if (bankDB.updateAccountBalance(user)) {
                history.add(new Transaction("Withdraw", amount));
                System.out.println("💵 Take your cash.");
            } else {
                System.out.println("❌ Withdrawal DB error.");
            }
        } else {
            System.out.println("❌ Insufficient funds.");
        }
    }

    // ---------- TRANSFER ----------
    private void transfer(Account user) {
        System.out.print("Enter receiver account number: ");
        String receiver = scanner.next();

        System.out.print("Enter amount: ");
        double amount = scanner.nextDouble();

        boolean success = bankDB.transferMoney(
                user.getAccountNumber(),
                receiver,
                amount
        );

        if (success) {
            history.add(new Transaction("Transfer", amount));
        }
    }

    // ---------- HISTORY ----------
    private void showHistory() {
        System.out.println("\nTransaction History:");
        for (Transaction t : history) {
            System.out.println(t);
        }
    }
}
