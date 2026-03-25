import java.sql.*;

public class KiemTra {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/banking";
        String user = "root";
        String password = "tung100705";

        String senderId = "ACC01";
        String receiverId = "ACC02";
        double amount = 1000;

        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            conn.setAutoCommit(false);

            // 1. Kiểm tra số dư tài khoản gửi
            PreparedStatement checkStmt = conn.prepareStatement(
                    "SELECT Balance FROM Accounts WHERE AccountId = ?");
            checkStmt.setString(1, senderId);
            ResultSet rs = checkStmt.executeQuery();

            if (rs.next()) {
                double balance = rs.getDouble("Balance");

                if (balance >= amount) {
                    // 2. Gọi Stored Procedure trừ tiền
                    CallableStatement cs1 = conn.prepareCall("{call sp_UpdateBalance(?,?)}");
                    cs1.setString(1, senderId);
                    cs1.setDouble(2, -amount);
                    cs1.execute();

                    // 3. Gọi Stored Procedure cộng tiền
                    CallableStatement cs2 = conn.prepareCall("{call sp_UpdateBalance(?,?)}");
                    cs2.setString(1, receiverId);
                    cs2.setDouble(2, amount);
                    cs2.execute();

                    // 4. Commit giao dịch
                    conn.commit();
                    System.out.println("Chuyển khoản thành công!");
                } else {
                    System.out.println("Số dư không đủ!");
                    conn.rollback();
                }
            }

            PreparedStatement ps = conn.prepareStatement(
                    "SELECT AccountId, FullName, Balance FROM Accounts WHERE AccountId IN (?, ?)");
            ps.setString(1, senderId);
            ps.setString(2, receiverId);
            ResultSet result = ps.executeQuery();

            System.out.println("Kết quả sau giao dịch:");
            while (result.next()) {
                System.out.printf("%s | %s | %.2f%n",
                        result.getString("AccountId"),
                        result.getString("FullName"),
                        result.getDouble("Balance"));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
