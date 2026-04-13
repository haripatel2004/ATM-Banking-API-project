import java.util.*;

public class ATM {
    private Scanner scanner = new Scanner(System.in);
    private BankDatabase bankDB = new BankDatabase(scanner);
    private List<Transaction> history = new ArrayList<>();

    public static void main(String[] args) {
        new ATM().start();
    }

    public void start() {
        System.out.println("Welcome to ATM");

        System.out.print("Enter Account Number: ");
        String accNo = scanner.nextLine();

        System.out.print("Enter PIN: ");
        int pin = scanner.nextInt();

        Account user = bankDB.authenticateUser(accNo, pin);

        if (user == null) {
            System.out.println("Invalid login!");
            return;
        }

        menu(user);
    }

    private void menu(Account user) {
        while (true) {
            System.out.println("\n1. Balance");
            System.out.println("2. Deposit");
            System.out.println("3. Withdraw");
            System.out.println("4. Transactions");
            System.out.println("5. Exit");

            int choice = scanner.nextInt();

            switch (choice) {
                case 1 -> System.out.println("Balance: $" + user.getBalance());
                case 2 -> deposit(user);
                case 3 -> withdraw(user);
                case 4 -> showHistory();
                case 5 -> { return; }
            }
        }
    }

    private void deposit(Account user) {
        System.out.print("Enter amount: ");
        double amount = scanner.nextDouble();
        user.deposit(amount);
        if (bankDB.updateAccountBalance(user)) {
            history.add(new Transaction("Deposit", amount));
            System.out.println("Deposit successful.");
        } else {
            System.out.println("Deposit failed while saving to database.");
        }
    }

    private void withdraw(Account user) {
        System.out.print("Enter amount: ");
        double amount = scanner.nextDouble();
        if (user.withdraw(amount)) {
            if (bankDB.updateAccountBalance(user)) {
                history.add(new Transaction("Withdraw", amount));
                System.out.println("Take your cash.");
            } else {
                System.out.println("Withdrawal failed while saving to database.");
            }
        } else {
            System.out.println("Insufficient funds.");
        }
    }

    private void showHistory() {
        for (Transaction t : history) {
            System.out.println(t);
        }
    }
}
