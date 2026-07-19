import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class HotelManager {
    private static final String URL = "jdbc:mysql://localhost:3306/ten_csdl_cua_ban";
    private static final String USER = "root";
    private static final String PASSWORD = "password_cua_ban";

    // Hàm tiện ích lấy kết nối
    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    // 1. Chức năng Đặt phòng (Sử dụng Transaction)
    public void bookRoom(int roomId, String customerName, Date startDate, Date endDate) {
        Connection conn = null;
        PreparedStatement checkStmt = null;
        PreparedStatement updateRoomStmt = null;
        PreparedStatement insertBookingStmt = null;
        ResultSet rs = null;

        try {
            conn = getConnection();
            conn.setAutoCommit(false); // Bắt đầu Transaction

            // Bước A: Kiểm tra xem phòng đã được đặt chưa (Sử dụng FOR UPDATE để khóa dòng tránh tranh chấp)
            String checkSql = "SELECT is_booked FROM Room WHERE id = ? FOR UPDATE";
            checkStmt = conn.prepareStatement(checkSql);
            checkStmt.setInt(1, roomId);
            rs = checkStmt.executeQuery();

            if (rs.next()) {
                boolean isBooked = rs.getBoolean("is_booked");
                if (isBooked) {
                    System.out.println("-> Thất bại: Phòng này đã có người đặt trước đó rồi!");
                    conn.rollback();
                    return;
                }
            } else {
                System.out.println("-> Thất bại: Không tìm thấy ID phòng này.");
                conn.rollback();
                return;
            }

            // Bước B: Cập nhật trạng thái phòng thành TRUE (đã đặt)
            String updateRoomSql = "UPDATE Room SET is_booked = TRUE WHERE id = ?";
            updateRoomStmt = conn.prepareStatement(updateRoomSql);
            updateRoomStmt.setInt(1, roomId);
            updateRoomStmt.executeUpdate();

            // Bước C: Ghi nhận thông tin hóa đơn đặt phòng vào bảng Booking
            String insertBookingSql = "INSERT INTO Booking (room_id, customer_name, start_date, end_date) VALUES (?, ?, ?, ?)";
            insertBookingStmt = conn.prepareStatement(insertBookingSql);
            insertBookingStmt.setInt(1, roomId);
            insertBookingStmt.setString(2, customerName);
            insertBookingStmt.setDate(3, startDate);
            insertBookingStmt.setDate(4, endDate);
            insertBookingStmt.executeUpdate();

            // Commit toàn bộ thao tác thành công
            conn.commit();
            System.out.println("-> Thành công: Đặt phòng hoàn tất cho khách hàng " + customerName + "!");

        } catch (SQLException e) {
            System.err.println("-> Thất bại: Lỗi hệ thống trong quá trình đặt phòng.");
            e.printStackTrace();
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            }
        } finally {
            closeResources(rs, checkStmt, updateRoomStmt, insertBookingStmt, conn);
        }
    }

    // 2. Chức năng Hủy đặt phòng (Sử dụng Transaction)
    public void cancelBooking(int bookingId) {
        Connection conn = null;
        PreparedStatement findBookingStmt = null;
        PreparedStatement updateRoomStmt = null;
        PreparedStatement deleteBookingStmt = null;
        ResultSet rs = null;

        try {
            conn = getConnection();
            conn.setAutoCommit(false); // Bắt đầu Transaction

            // Bước A: Tìm thông tin phòng từ mã đặt phòng
            String findBookingSql = "SELECT room_id FROM Booking WHERE id = ?";
            findBookingStmt = conn.prepareStatement(findBookingSql);
            findBookingStmt.setInt(1, bookingId);
            rs = findBookingStmt.executeQuery();

            if (rs.next()) {
                int roomId = rs.getInt("room_id");

                // Bước B: Cập nhật lại phòng thành trống (FALSE)
                String updateRoomSql = "UPDATE Room SET is_booked = FALSE WHERE id = ?";
                updateRoomStmt = conn.prepareStatement(updateRoomSql);
                updateRoomStmt.setInt(1, roomId);
                updateRoomStmt.executeUpdate();

                // Bước C: Xóa bản ghi trong bảng Booking
                String deleteBookingSql = "DELETE FROM Booking WHERE id = ?";
                deleteBookingStmt = conn.prepareStatement(deleteBookingSql);
                deleteBookingStmt.setInt(1, bookingId);
                deleteBookingStmt.executeUpdate();

                conn.commit();
                System.out.println("-> Thành công: Đã hủy mã đặt phòng " + bookingId + " và giải phóng phòng!");
            } else {
                System.out.println("-> Thất bại: Không tìm thấy mã đặt phòng này.");
                conn.rollback();
            }

        } catch (SQLException e) {
            System.err.println("-> Thất bại: Lỗi hệ thống trong quá trình hủy đặt phòng.");
            e.printStackTrace();
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            }
        } finally {
            closeResources(rs, findBookingStmt, updateRoomStmt, deleteBookingStmt, conn);
        }
    }

    // 3. Hiển thị danh sách phòng trống
    public List<Room> listAvailableRooms() {
        List<Room> list = new ArrayList<>();
        String sql = "SELECT * FROM Room WHERE is_booked = FALSE";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Room room = new Room(
                        rs.getInt("id"),
                        rs.getString("room_number"),
                        rs.getString("type"),
                        rs.getDouble("price"),
                        rs.getBoolean("is_booked")
                );
                list.add(room);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // Hàm phụ đóng nhanh tài nguyên tránh rò rỉ bộ nhớ
    private void closeResources(AutoCloseable... resources) {
        for (AutoCloseable res : resources) {
            if (res != null) {
                try { res.close(); } catch (Exception e) { /* Chặn exception log */ }
            }
        }
    }
}
