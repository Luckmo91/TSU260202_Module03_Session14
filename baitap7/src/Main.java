import java.sql.Date;
import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        HotelManager manager = new HotelManager();
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println("\n===== HỆ THỐNG QUẢN LÝ ĐẶT PHÒNG =====");
            System.out.println("1. Xem danh sách phòng còn trống");
            System.out.println("2. Đặt phòng");
            System.out.println("3. Hủy đặt phòng");
            System.out.println("4. Thoát");
            System.out.print("Chọn chức năng (1-4): ");

            int choice = scanner.nextInt();
            scanner.nextLine(); // Đọc bỏ dòng trống thừa

            switch (choice) {
                case 1:
                    System.out.println("\n--- DANH SÁCH PHÒNG TRỐNG ---");
                    List<Room> availableRooms = manager.listAvailableRooms();
                    if (availableRooms.isEmpty()) {
                        System.out.println("Hiện tại không còn phòng nào trống.");
                    } else {
                        for (Room r : availableRooms) {
                            System.out.printf("ID: %d | Số Phòng: %s | Loại: %s | Giá: %,.0f VNĐ\n",
                                    r.getId(), r.getRoomNumber(), r.getType(), r.getPrice());
                        }
                    }
                    break;

                case 2:
                    System.out.println("\n--- ĐẶT PHÒNG KHÁCH SẠN ---");
                    System.out.print("Nhập ID phòng muốn đặt: ");
                    int roomId = scanner.nextInt();
                    scanner.nextLine();
                    System.out.print("Nhập tên khách hàng: ");
                    String name = scanner.nextLine();
                    System.out.print("Nhập ngày bắt đầu (YYYY-MM-DD): ");
                    String startStr = scanner.nextLine();
                    System.out.print("Nhập ngày kết thúc (YYYY-MM-DD): ");
                    String endStr = scanner.nextLine();

                    try {
                        Date startDate = Date.valueOf(startStr);
                        Date endDate = Date.valueOf(endStr);
                        manager.bookRoom(roomId, name, startDate, endDate);
                    } catch (IllegalArgumentException e) {
                        System.out.println("-> Lỗi định dạng ngày tháng! Vui lòng nhập đúng YYYY-MM-DD.");
                    }
                    break;

                case 3:
                    System.out.println("\n--- HỦY ĐẶT PHÒNG ---");
                    System.out.print("Nhập mã (ID) đơn đặt phòng cần hủy: ");
                    int bookingId = scanner.nextInt();
                    manager.cancelBooking(bookingId);
                    break;

                case 4:
                    System.out.println("Cảm ơn bạn đã sử dụng hệ thống!");
                    scanner.close();
                    System.exit(0);

                default:
                    System.out.println("Lựa chọn không hợp lệ, vui lòng chọn từ 1 đến 4.");
            }
        }
    }
}
