import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        BankManager manager = new BankManager();
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println("\n===== NGÂN HÀNG TRỰC TUYẾN =====");
            System.out.println("1. Chuyển tiền");
            System.out.println("2. Xem thông tin tài khoản");
            System.out.println("3. Xem lịch sử giao dịch");
            System.out.println("4. Thoát");
            System.out.print("Chọn chức năng (1-4): ");

            int choice = scanner.nextInt();

            switch (choice) {
                case 1:
                    System.out.print("Nhập ID tài khoản gửi: ");
                    int fromId = scanner.nextInt();
                    System.out.print("Nhập ID tài khoản nhận: ");
                    int toId = scanner.nextInt();
                    System.out.print("Nhập số tiền chuyển: ");
                    double amount = scanner.nextDouble();

                    manager.transferMoney(fromId, toId, amount);
                    break;

                case 2:
                    System.out.print("Nhập ID tài khoản cần xem: ");
                    int accId = scanner.nextInt();
                    Account acc = manager.getAccountInfo(accId);
                    if (acc != null) {
                        System.out.printf("-> Số TK: %s | Số dư hiện tại: %,.2f VNĐ\n", acc.getAccountNumber(), acc.getBalance());
                    } else {
                        System.out.println("-> Không tìm thấy tài khoản.");
                    }
                    break;

                case 3:
                    System.out.print("Nhập ID tài khoản muốn xem lịch sử: ");
                    int searchId = scanner.nextInt();
                    List<Transaction> history = manager.listTransactions(searchId);
                    System.out.println("--- LỊCH SỬ GIAO DỊCH ---");
                    if (history.isEmpty()) {
                        System.out.println("Tài khoản chưa thực hiện giao dịch nào.");
                    } else {
                        for (Transaction t : history) {
                            String type = (t.getFromAccountId() == searchId) ? "GỬI ĐI [-]" : "NHẬN VỀ [+]";
                            System.out.printf("Mã GD: %d | Loại: %s | Đối tác (ID): %d | Số tiền: %,.2f VNĐ | Ngày: %s\n",
                                    t.getId(), type, (t.getFromAccountId() == searchId ? t.getToAccountId() : t.getFromAccountId()), t.getAmount(), t.getTransactionDate());
                        }
                    }
                    break;

                case 4:
                    System.out.println("Hệ thống đóng. Tạm biệt!");
                    scanner.close();
                    System.exit(0);

                default:
                    System.out.println("Lựa chọn sai, vui lòng nhập lại.");
            }
        }
    }
}
