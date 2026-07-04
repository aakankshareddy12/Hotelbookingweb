package HotelBookingSystem;

public class Room {
    private String roomId;
    private String roomNumber;
    private RoomCategory category;
    private double basePrice;
    private boolean isAvailable;

    public Room(String roomId, String roomNumber, RoomCategory category) {
        this.roomId = roomId;
        this.roomNumber = roomNumber;
        this.category = category;
        this.basePrice = category.getBaseTariff();
        this.isAvailable = true; // active by default
    }

    public Room(String roomId, String roomNumber, RoomCategory category, double basePrice) {
        this.roomId = roomId;
        this.roomNumber = roomNumber;
        this.category = category;
        this.basePrice = basePrice;
        this.isAvailable = true;
    }

    public String getRoomId() {
        return roomId;
    }

    public void setRoomId(String roomId) {
        this.roomId = roomId;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }

    public RoomCategory getCategory() {
        return category;
    }

    public void setCategory(RoomCategory category) {
        this.category = category;
        // Optionally update basePrice if needed, or leave it distinct
    }

    public double getBasePrice() {
        return basePrice;
    }

    public void setBasePrice(double basePrice) {
        this.basePrice = basePrice;
    }

    public boolean isAvailable() {
        return isAvailable;
    }

    public void setAvailable(boolean available) {
        isAvailable = available;
    }

    @Override
    public String toString() {
        return String.format("Room %s [%s] - Category: %s, Price: ₹%.2f/night, Status: %s", 
                roomNumber, roomId, category.getCategoryName(), basePrice, 
                (isAvailable ? "Operational" : "Under Maintenance"));
    }
}
