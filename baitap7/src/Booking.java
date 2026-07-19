import java.sql.Date;

public class Booking {
    private int id;
    private int roomId;
    private String customerName;
    private Date startDate;
    private Date endDate;

    public Booking(int id, int roomId, String customerName, Date startDate, Date endDate) {
        this.id = id;
        this.roomId = roomId;
        this.customerName = customerName;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    // Getters / Setters
    public int getId() { return id; }
    public int getRoomId() { return roomId; }
    public String getCustomerName() { return customerName; }
    public Date getStartDate() { return startDate; }
    public Date getEndDate() { return endDate; }
}
