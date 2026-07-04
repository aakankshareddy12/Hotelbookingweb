package HotelBookingSystem;

import java.time.LocalDate;
import java.util.*;
import HotelBookingSystem.ExceptionHandler.*;

public class Hotel {
    private final Map<String, RoomCategory> categories = new LinkedHashMap<>();
    private final Map<String, Room> rooms = new LinkedHashMap<>();
    private final List<Booking> bookings = new ArrayList<>();
    private int bookingIdCounter = 1001;

    public Hotel() {
        populateMockData();
    }

    private void populateMockData() {
        // Categories
        RoomCategory std = new RoomCategory("CAT-001", "Standard", 1500.0, 2);
        RoomCategory dlx = new RoomCategory("CAT-002", "Deluxe", 3000.0, 3);
        RoomCategory ste = new RoomCategory("CAT-003", "Suite", 6000.0, 5);

        categories.put(std.getCategoryId(), std);
        categories.put(dlx.getCategoryId(), dlx);
        categories.put(ste.getCategoryId(), ste);

        // Rooms
        rooms.put("101", new Room("RM-101", "101", std));
        rooms.put("102", new Room("RM-102", "102", std));
        rooms.put("201", new Room("RM-201", "201", dlx));
        rooms.put("202", new Room("RM-202", "202", dlx));
        rooms.put("301", new Room("RM-301", "301", ste));

        // Create some initial active bookings
        LocalDate today = LocalDate.now();
        
        // Booking 1
        TariffCalculator.TariffBreakdown bd1 = TariffCalculator.calculate(rooms.get("101"), today, today.plusDays(3), 2);
        Booking b1 = new Booking("BKG-1001", "Alice Smith", rooms.get("101"), today, today.plusDays(3), 2, bd1.getTotalTariff());
        bookings.add(b1);
        bookingIdCounter++;

        // Booking 2
        TariffCalculator.TariffBreakdown bd2 = TariffCalculator.calculate(rooms.get("201"), today.plusDays(1), today.plusDays(5), 3);
        Booking b2 = new Booking("BKG-1002", "Bob Jones", rooms.get("201"), today.plusDays(1), today.plusDays(5), 3, bd2.getTotalTariff());
        bookings.add(b2);
        bookingIdCounter++;
    }

    // --- Category Management ---

    public void addCategory(RoomCategory category) throws InvalidCategoryException {
        if (categories.containsKey(category.getCategoryId())) {
            throw new InvalidCategoryException("Category ID '" + category.getCategoryId() + "' already exists.");
        }
        categories.put(category.getCategoryId(), category);
    }

    public RoomCategory getCategory(String categoryId) throws InvalidCategoryException {
        RoomCategory category = categories.get(categoryId);
        if (category == null) {
            throw new InvalidCategoryException("Category ID '" + categoryId + "' not found.");
        }
        return category;
    }

    public List<RoomCategory> getAllCategories() {
        return new ArrayList<>(categories.values());
    }

    public void updateCategory(String categoryId, String newName, double newTariff, int newMaxOccupancy) throws InvalidCategoryException {
        RoomCategory cat = getCategory(categoryId);
        cat.setCategoryName(newName);
        cat.setBaseTariff(newTariff);
        cat.setMaxOccupancy(newMaxOccupancy);
        
        // Update all rooms belonging to this category that have default price
        for (Room r : rooms.values()) {
            if (r.getCategory().getCategoryId().equals(categoryId)) {
                r.setBasePrice(newTariff);
            }
        }
    }

    public void deleteCategory(String categoryId) throws InvalidCategoryException {
        if (!categories.containsKey(categoryId)) {
            throw new InvalidCategoryException("Category ID '" + categoryId + "' not found.");
        }
        // Check if rooms depend on this category
        boolean hasRooms = rooms.values().stream().anyMatch(r -> r.getCategory().getCategoryId().equals(categoryId));
        if (hasRooms) {
            throw new InvalidCategoryException("Cannot delete Category '" + categoryId + "' as rooms are currently associated with it.");
        }
        categories.remove(categoryId);
    }

    // --- Room Management ---

    public void addRoom(Room room) throws InvalidRoomNumberException {
        if (rooms.containsKey(room.getRoomNumber())) {
            throw new InvalidRoomNumberException("Room number '" + room.getRoomNumber() + "' already exists.");
        }
        rooms.put(room.getRoomNumber(), room);
    }

    public Room getRoom(String roomNumber) throws InvalidRoomNumberException {
        Room r = rooms.get(roomNumber);
        if (r == null) {
            throw new InvalidRoomNumberException("Room number '" + roomNumber + "' does not exist.");
        }
        return r;
    }

    public List<Room> getAllRooms() {
        return new ArrayList<>(rooms.values());
    }

    public void updateRoom(String roomNumber, RoomCategory newCategory, double newPrice, boolean isAvailable) throws InvalidRoomNumberException {
        Room r = getRoom(roomNumber);
        r.setCategory(newCategory);
        r.setBasePrice(newPrice);
        r.setAvailable(isAvailable);
    }

    public void deleteRoom(String roomNumber) throws InvalidRoomNumberException {
        if (!rooms.containsKey(roomNumber)) {
            throw new InvalidRoomNumberException("Room number '" + roomNumber + "' not found.");
        }
        // Check if there are active bookings for this room
        boolean hasActiveBookings = bookings.stream()
                .anyMatch(b -> b.getRoom().getRoomNumber().equals(roomNumber) && b.getBookingStatus().equals("ACTIVE"));
        if (hasActiveBookings) {
            throw new InvalidRoomNumberException("Cannot delete Room '" + roomNumber + "' because it has active bookings.");
        }
        rooms.remove(roomNumber);
    }

    // --- Booking Management ---

    public boolean isRoomAvailable(Room room, LocalDate start, LocalDate end) {
        return Report.isRoomAvailableForDates(room, bookings, start, end);
    }

    public Booking bookRoom(String guestName, String roomNumber, LocalDate checkIn, LocalDate checkOut, int numberOfGuests)
            throws InvalidRoomNumberException, InvalidDatesException, RoomAlreadyBookedException, InvalidGuestCountException, BookingNotFoundException {
        
        // 1. Validate Guest Name & Dates
        BookingValidator.validateGuestDetails(guestName);
        BookingValidator.validateDates(checkIn, checkOut);

        // 2. Validate Room
        Room room = getRoom(roomNumber);
        if (!room.isAvailable()) {
            throw new RoomAlreadyBookedException("Room " + roomNumber + " is currently out of service (Maintenance).");
        }

        // 3. Validate Occupancy
        BookingValidator.validateGuestCount(numberOfGuests, room.getCategory());

        // 4. Validate Availability (Overlaps)
        if (!isRoomAvailable(room, checkIn, checkOut)) {
            throw new RoomAlreadyBookedException("Room " + roomNumber + " is already booked for the requested dates.");
        }

        // 5. Calculate Tariff
        TariffCalculator.TariffBreakdown breakdown = TariffCalculator.calculate(room, checkIn, checkOut, numberOfGuests);

        // 6. Save Booking
        String bookingId = "BKG-" + bookingIdCounter++;
        Booking newBooking = new Booking(bookingId, guestName, room, checkIn, checkOut, numberOfGuests, breakdown.getTotalTariff());
        bookings.add(newBooking);

        return newBooking;
    }

    public void cancelBooking(String bookingId) throws BookingNotFoundException {
        Booking booking = getBookingById(bookingId);
        if (booking.getBookingStatus().equals("CANCELLED")) {
            throw new BookingNotFoundException("Booking " + bookingId + " is already cancelled.");
        }
        booking.setBookingStatus("CANCELLED");
    }

    public Booking getBookingById(String bookingId) throws BookingNotFoundException {
        for (Booking b : bookings) {
            if (b.getBookingId().equalsIgnoreCase(bookingId)) {
                return b;
            }
        }
        throw new BookingNotFoundException("Booking ID '" + bookingId + "' not found.");
    }

    public List<Booking> searchBookingsByGuest(String queryName) {
        List<Booking> results = new ArrayList<>();
        for (Booking b : bookings) {
            if (b.getGuestName().toLowerCase().contains(queryName.toLowerCase())) {
                results.add(b);
            }
        }
        return results;
    }

    public List<Booking> getAllBookings() {
        return bookings;
    }
}
