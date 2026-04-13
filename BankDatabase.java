import java.sql.*;

public class BankDatabase {

    private static final String URL = System.getenv().getOrDefault(
            "DB_URL",
            "jdbc:postgresql://127.0.0.1:5432/atm_db?sslmode=disable"
    );

    private static final String USER = System.getenv().getOrDefault("DB_USER", "postgres");
    private static final String PASS = System.getenv().getOrDefault("DB_PASS", "password");

    private Connection connection;

    public BankDatabase() {
        connect();
    }

    // ---------- CONNECT TO DB ----------
    private void connect() {
        try {
            Class.forName("org.postgresql.Driver");
            connection = DriverManager.getConnection(URL, USER, PASS);
            System.out.println("✅ Connected to PostgreSQL");
        } catch (Exception e) {
            System.out.println("❌ Database connection failed: " + e.getMessage());
        }
    }

    private boolean isConnected() {
        try {
            return connection != null && !connection.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }

    // ---------- LOGIN ----------
    public Account authenticateUser(String accNo, int pin) {
        if (!isConnected()) return null;

        String sql = "SELECT * FROM accounts WHERE account_number=? AND pin=?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, accNo);
            ps.setInt(2, pin);

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new Account(
                        rs.getString("account_number"),
                        rs.getInt("pin"),
                        rs.getDouble("balance")
                );
            }
        } catch (SQLException e) {
            System.out.println("Login failed: " + e.getMessage());
        }
        return null;
    }

    // ---------- FIND ACCOUNT ----------
    public Account findAccount(String accNo) {
        if (!isConnected()) return null;

        String sql = "SELECT * FROM accounts WHERE account_number=?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, accNo);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                return new Account(
                        rs.getString("account_number"),
                        rs.getInt("pin"),
                        rs.getDouble("balance")
                );
            }
        } catch (SQLException e) {
            System.out.println("Find account failed: " + e.getMessage());
        }
        return null;
    }

    // ---------- UPDATE BALANCE ----------
    public boolean updateAccountBalance(Account acc) {
        if (!isConnected()) return false;

        String sql = "UPDATE accounts SET balance=? WHERE account_number=?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setDouble(1, acc.getBalance());
            ps.setString(2, acc.getAccountNumber());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            System.out.println("Balance update failed: " + e.getMessage());
            return false;
        }
    }

    // ---------- TRANSFER MONEY (TRANSACTION SAFE) ----------
    public boolean transferMoney(String senderNo, String receiverNo, double amount) {

        try {
            connection.setAutoCommit(false); // start transaction

            Account sender = findAccount(senderNo);
            Account receiver = findAccount(receiverNo);

            if (sender == null || receiver == null) {
                System.out.println("Account not found!");
                return false;
            }

            if (!sender.withdraw(amount)) {
                System.out.println("Insufficient balance!");
                return false;
            }

            receiver.deposit(amount);

            updateAccountBalance(sender);
            updateAccountBalance(receiver);

            connection.commit(); // success 🎉
            System.out.println("✅ Transfer successful");
            return true;

        } catch (Exception e) {
            try { connection.rollback(); } catch (Exception ignored) {}
            System.out.println("❌ Transfer failed: " + e.getMessage());
            return false;
        }
    }
}
