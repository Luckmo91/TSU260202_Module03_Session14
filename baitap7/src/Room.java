public class Room {
    private int id;
    private String roomNumber;
    private String type;
    private double price;
    private boolean isBooked;

    public Room(int id, String roomNumber, String type, double price, boolean isBooked) {
        this.id = id;
        this.roomNumber = roomNumber;
        this.type = type;
        this.price = price;
        this.isBooked = isBooked;
    }

    // Getters / Setters
    public int getId() { return id; }
    public String getRoomNumber() { return roomNumber; }
    public String getType() { return type; }
    public double getPrice() { return price; }
    public boolean isBooked() { return isBooked; }
}
