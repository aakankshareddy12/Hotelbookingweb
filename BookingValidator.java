package HotelBookingSystem;

import java.time.LocalDate;
import HotelBookingSystem.ExceptionHandler.*;

public class BookingValidator {

    /**
     * Validates guest count against category limits.
     */
    public static void validateGuestCount(int guestCount, RoomCategory category) throws InvalidGuestCountException {
        if (guestCount <= 0) {
            throw new InvalidGuestCountException("Number of guests must be at least 1.");
        }
        if (guestCount > category.getMaxOccupancy()) {
            throw new InvalidGuestCountException(String.format(
                "Guest count (%d) exceeds the maximum occupancy (%d) for the %s category.",
                guestCount, category.getMaxOccupancy(), category.getCategoryName()
            ));
        }
    }

    /**
     * Validates that dates are logical and not in the past.
     */
    public static void validateDates(LocalDate checkIn, LocalDate checkOut) throws InvalidDatesException {
        LocalDate today = LocalDate.now();
        if (checkIn.isBefore(today)) {
            throw new InvalidDatesException("Check-in date cannot be in the past (before " + today + ").");
        }
        if (checkOut.isBefore(checkIn) || checkOut.equals(checkIn)) {
            throw new InvalidDatesException("Check-out date must be at least one day after the check-in date.");
        }
    }

    /**
     * Validates customer details.
     */
    public static void validateGuestDetails(String guestName) throws ExceptionHandler.BookingNotFoundException, ExceptionHandler.InvalidDatesException {
        if (guestName == null || guestName.trim().isEmpty()) {
            throw new ExceptionHandler.InvalidDatesException("Guest name cannot be empty.");
        }
    }
}
