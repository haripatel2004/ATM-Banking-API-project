import java.sql.*;
import java.util.Scanner;

public class BankDatabase {
    private static final String URL = "jdbc:mysql://127.0.0.1:3306/?user=root";
    private static final String USER = "root";
    private static final String PASS = "password";

    private Scanner scanner;
    private Connection connection;

    public BankDatabase(Scanner scanner) {
        this.scanner = scanner;
        connect();
    }

    private void connect() {
        try {
            connection = DriverManager.getConnection(URL, USER, PASS);
        } catch (SQLException e) {
            System.out.println("Unable to connect to MySQL: " + e.getMessage());
            connection = null;
        }
    }

    private boolean isConnected() {
        try {
            return connection != null && !connection.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }

    public Account authenticateUser(String accNo, int pin) {
        if (!isConnected()) {
            System.out.println("Database not connected.");
            return null;
        }

        String sql = "SELECT account_number, pin, balance FROM accounts WHERE account_number = ? AND pin = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, accNo);
            ps.setInt(2, pin);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Account(
                            rs.getString("account_number"),
                            rs.getInt("pin"),
                            rs.getDouble("balance")
                    );
                }
            }
        } catch (SQLException e) {
            System.out.println("Login query failed: " + e.getMessage());
        }
        return null;
    }

    public Account findAccount(String accNo) {
        if (!isConnected()) {
            System.out.println("Database not connected.");
            return null;
        }

        String sql = "SELECT account_number, pin, balance FROM accounts WHERE account_number = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, accNo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Account(
                            rs.getString("account_number"),
                            rs.getInt("pin"),
                            rs.getDouble("balance")
                    );
                }
            }
        } catch (SQLException e) {
            System.out.println("Account lookup failed: " + e.getMessage());
        }
        return null;
    }

    public boolean updateAccountBalance(Account account) {
        if (!isConnected()) {
            System.out.println("Database not connected.");
            return false;
        }

        String sql = "UPDATE accounts SET balance = ? WHERE account_number = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setDouble(1, account.getBalance());
            ps.setString(2, account.getAccountNumber());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            System.out.println("Balance update failed: " + e.getMessage());
            return false;
        }
    }

    public void transfer(Account sender) {
        System.out.print("Enter receiver account number: ");
        String receiverNo = scanner.next();

        Account receiver = this.findAccount(receiverNo);
        if (receiver == null) {
            System.out.println("Account not found!");
            return;
        }

        System.out.print("Enter amount: ");
        double amount = scanner.nextDouble();

        if (sender.withdraw(amount)) {
            receiver.deposit(amount);
            if (updateAccountBalance(sender) && updateAccountBalance(receiver)) {
                System.out.println("Transfer successful!");
            } else {
                System.out.println("Transfer failed while saving changes.");
            }
        } else {
            System.out.println("Insufficient balance.");
        }
    }
}