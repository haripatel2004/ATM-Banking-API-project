public class Account {
    private String accountNumber;
    private int pin;
    private double balance;
    private double dailyWithdrawn = 0;
    private final double DAILY_LIMIT = 500;

    public Account(String accountNumber, int pin, double balance) {
        this.accountNumber = accountNumber;
        this.pin = pin;
        this.balance = balance;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public int getPin() {
        return pin;
    }

    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    public void deposit(double amount) {
        balance += amount;
    }

    public boolean withdraw(double amount) {
        if (amount > balance) {
            return false;
        }
        if (dailyWithdrawn + amount >= DAILY_LIMIT) {
            System.out.println("Daily limit exceeded!");
            return false;
        }
        balance -= amount;
        dailyWithdrawn += amount;
        return true;
    }
}