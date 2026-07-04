package HotelBookingSystem;

import java.time.LocalDate;

public class Booking {
    private String bookingId;
    private String guestName;
    private Room room;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private int numberOfGuests;
    private double totalTariff;
    private String bookingStatus; // "ACTIVE" or "CANCELLED"

    public Booking(String bookingId, String guestName, Room room, LocalDate checkInDate, LocalDate checkOutDate, int numberOfGuests, double totalTariff) {
        this.bookingId = bookingId;
        this.guestName = guestName;
        this.room = room;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        this.numberOfGuests = numberOfGuests;
        this.totalTariff = totalTariff;
        this.bookingStatus = "ACTIVE";
    }

    public String getBookingId() {
        return bookingId;
    }

    public void setBookingId(String bookingId) {
        this.bookingId = bookingId;
    }

    public String getGuestName() {
        return guestName;
    }

    public void setGuestName(String guestName) {
        this.guestName = guestName;
    }

    public Room getRoom() {
        return room;
    }

    public void setRoom(Room room) {
        this.room = room;
    }

    public LocalDate getCheckInDate() {
        return checkInDate;
    }

    public void setCheckInDate(LocalDate checkInDate) {
        this.checkInDate = checkInDate;
    }

    public LocalDate getCheckOutDate() {
        return checkOutDate;
    }

    public void setCheckOutDate(LocalDate checkOutDate) {
        this.checkOutDate = checkOutDate;
    }

    public int getNumberOfGuests() {
        return numberOfGuests;
    }

    public void setNumberOfGuests(int numberOfGuests) {
        this.numberOfGuests = numberOfGuests;
    }

    public double getTotalTariff() {
        return totalTariff;
    }

    public void setTotalTariff(double totalTariff) {
        this.totalTariff = totalTariff;
    }

    public String getBookingStatus() {
        return bookingStatus;
    }

    public void setBookingStatus(String bookingStatus) {
        this.bookingStatus = bookingStatus;
    }

    @Override
    public String toString() {
        return String.format("Booking ID: %s | Guest: %s | Room: %s | Dates: %s to %s | Guests: %d | Total: ₹%.2f | Status: %s",
                bookingId, guestName, room.getRoomNumber(), checkInDate, checkOutDate, numberOfGuests, totalTariff, bookingStatus);
    }
}
