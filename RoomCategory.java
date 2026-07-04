package HotelBookingSystem;

public class RoomCategory {
    private String categoryId;
    private String categoryName;
    private double baseTariff;
    private int maxOccupancy;

    public RoomCategory(String categoryId, String categoryName, double baseTariff, int maxOccupancy) {
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.baseTariff = baseTariff;
        this.maxOccupancy = maxOccupancy;
    }

    public String getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(String categoryId) {
        this.categoryId = categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public double getBaseTariff() {
        return baseTariff;
    }

    public void setBaseTariff(double baseTariff) {
        this.baseTariff = baseTariff;
    }

    public int getMaxOccupancy() {
        return maxOccupancy;
    }

    public void setMaxOccupancy(int maxOccupancy) {
        this.maxOccupancy = maxOccupancy;
    }

    @Override
    public String toString() {
        return String.format("%s (%s) - Base: ₹%.2f, Max Occupants: %d", 
                categoryName, categoryId, baseTariff, maxOccupancy);
    }
}
