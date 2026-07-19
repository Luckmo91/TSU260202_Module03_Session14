import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ProjectManager {

    // Thông tin kết nối Database (Thay đổi cho phù hợp với cấu hình của bạn)
    private static final String URL = "jdbc:mysql://localhost:3306/test6";
    private static final String USER = "root";
    private static final String PASSWORD = "0991";

    public static void assignEmployeeToProject(int employeeId, int projectId) {
        String sql = "{call assign_employee_to_project(?, ?)}";
        Connection conn = null;
        CallableStatement cstmt = null;

        try {
            // 1. Kết nối cơ sở dữ liệu
            conn = DriverManager.getConnection(URL, USER, PASSWORD);

            // 2. Bật Transaction (Tắt chế độ tự động commit)
            conn.setAutoCommit(false);

            // 3. Sử dụng CallableStatement để gọi Stored Procedure
            cstmt = conn.prepareCall(sql);
            cstmt.setInt(1, employeeId);
            cstmt.setInt(2, projectId);

            // Thực thi procedure
            cstmt.executeUpdate();

            // 4. Commit transaction nếu mọi thứ thành công
            conn.commit();
            System.out.println("Thành công: Đã gán nhân viên (ID: " + employeeId + ") vào dự án (ID: " + projectId + ")!");

        } catch (SQLException e) {
            // 5. Thao tác thất bại -> Rollback transaction để đảm bảo toàn vẹn dữ liệu
            System.err.println("Thất bại: Có lỗi xảy ra trong quá trình gán nhân viên vào dự án.");
            e.printStackTrace();

            if (conn != null) {
                try {
                    conn.rollback();
                    System.out.println("Hệ thống đã thực hiện Rollback dữ liệu.");
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
        } finally {
            // 6. Đóng tài nguyên kết nối
            try {
                if (cstmt != null) cstmt.close();
                if (conn != null) conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    public static void main(String[] args) {
        // Chạy thử nghiệm phương thức với dữ liệu ví dụ (Ví dụ: Nhân viên ID = 1, Dự án ID = 5)
        assignEmployeeToProject(1, 5);
    }
}
