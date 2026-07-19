import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BankManager {
    private static final String URL = "jdbc:mysql://localhost:3306/ten_csdl_cua_ban";
    private static final String USER = "root";
    private static final String PASSWORD = "password_cua_ban";

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    // 1. Chức năng Chuyển tiền (Sử dụng Transaction)
    public void transferMoney(int fromAccountId, int toAccountId, double amount) {
        Connection conn = null;
        PreparedStatement checkBalanceStmt = null;
        PreparedStatement updateFromStmt = null;
        PreparedStatement updateToStmt = null;
        PreparedStatement insertHistoryStmt = null;
        ResultSet rs = null;

        try {
            conn = getConnection();
            conn.setAutoCommit(false); // Bắt đầu Transaction

            // Bước A: Kiểm tra số dư tài khoản gửi (Sử dụng FOR UPDATE để khóa dòng tránh tranh chấp)
            String checkSql = "SELECT balance FROM Account WHERE id = ? FOR UPDATE";
            checkBalanceStmt = conn.prepareStatement(checkSql);
            checkBalanceStmt.setInt(1, fromAccountId);
            rs = checkBalanceStmt.executeQuery();

            if (rs.next()) {
                double balance = rs.getDouble("balance");
                if (balance < amount) {
                    System.out.println("-> Thất bại: Tài khoản nguồn không đủ số dư để thực hiện.");
                    conn.rollback();
                    return;
                }
            } else {
                System.out.println("-> Thất bại: Không tìm thấy tài khoản gửi.");
                conn.rollback();
                return;
            }

            // Bước B: Trừ tiền từ tài khoản gửi
            String updateFromSql = "UPDATE Account SET balance = balance - ? WHERE id = ?";
            updateFromStmt = conn.prepareStatement(updateFromSql);
            updateFromStmt.setDouble(1, amount);
            updateFromStmt.setInt(2, fromAccountId);
            int rowsFrom = updateFromStmt.executeUpdate();

            // Bước C: Cộng tiền vào tài khoản nhận
            String updateToSql = "UPDATE Account SET balance = balance + ? WHERE id = ?";
            updateToStmt = conn.prepareStatement(updateToSql);
            updateToStmt.setDouble(1, amount);
            updateToStmt.setInt(2, toAccountId);
            int rowsTo = updateToStmt.executeUpdate();

            if (rowsFrom == 0 || rowsTo == 0) {
                System.out.println("-> Thất bại: Một trong hai tài khoản không hợp lệ.");
                conn.rollback();
                return;
            }

            // Bước D: Ghi nhận lịch sử vào bảng Transaction
            String insertHistorySql = "INSERT INTO Transaction (from_account_id, to_account_id, amount, transaction_date) VALUES (?, ?, ?, ?)";
            insertHistoryStmt = conn.prepareStatement(insertHistorySql);
            insertHistoryStmt.setInt(1, fromAccountId);
            insertHistoryStmt.setInt(2, toAccountId);
            insertHistoryStmt.setDouble(3, amount);
            insertHistoryStmt.setTimestamp(4, new Timestamp(System.currentTimeMillis()));
            insertHistoryStmt.executeUpdate();

            // Xác nhận giao dịch thành công hoàn toàn
            conn.commit();
            System.out.println("-> Thành công: Đã chuyển khoản xong số tiền " + amount);

        } catch (SQLException e) {
            System.err.println("-> Thất bại: Hệ thống lỗi, đang hủy các bước cập nhật.");
            e.printStackTrace();
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            }
        } finally {
            closeResources(rs, checkBalanceStmt, updateFromStmt, updateToStmt, insertHistoryStmt, conn);
        }
    }

    // 2. Lấy thông tin tài khoản
    public Account getAccountInfo(int accountId) {
        String sql = "SELECT * FROM Account WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, accountId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Account(rs.getInt("id"), rs.getString("account_number"), rs.getDouble("balance"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // 3. Hiển thị lịch sử giao dịch của một tài khoản (Lấy cả giao dịch gửi đi và nhận về)
    public List<Transaction> listTransactions(int accountId) {
        List<Transaction> list = new ArrayList<>();
        String sql = "SELECT * FROM Transaction WHERE from_account_id = ? OR to_account_id = ? ORDER BY transaction_date DESC";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, accountId);
            stmt.setInt(2, accountId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(new Transaction(
                            rs.getInt("id"),
                            rs.getInt("from_account_id"),
                            rs.getInt("to_account_id"),
                            rs.getDouble("amount"),
                            rs.getTimestamp("transaction_date")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    private void closeResources(AutoCloseable... resources) {
        for (AutoCloseable res : resources) {
            if (res != null) {
                try { res.close(); } catch (Exception e) { /* Chặn exception log */ }
            }
        }
    }
}
