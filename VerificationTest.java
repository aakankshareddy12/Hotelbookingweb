package HotelBookingSystem;

import java.time.LocalDate;
import HotelBookingSystem.ExceptionHandler.*;

public class VerificationTest {
    public static void main(String[] args) {
        System.out.println("==================================================");
        System.out.println("  RUNNING AUTOMATED BUSINESS LOGIC VERIFICATION  ");
        System.out.println("==================================================");

        int passed = 0;
        int failed = 0;

        // Test 1: Category Setup
        try {
            Hotel hotel = new Hotel();
            RoomCategory cat = hotel.getCategory("CAT-001");
            assertEquals("Standard", cat.getCategoryName());
            assertEquals(1500.0, cat.getBaseTariff());
            assertEquals(2, cat.getMaxOccupancy());
            System.out.println("[PASS] Test 1: Room category retrieval and default fields.");
            passed++;
        } catch (Exception e) {
            System.out.println("[FAIL] Test 1: " + e.getMessage());
            failed++;
        }

        // Test 2: Double Booking Prevention
        try {
            Hotel hotel = new Hotel();
            LocalDate today = LocalDate.now();
            
            // Room 101 is already booked from today to today + 3.
            // Try booking overlapping: today + 1 to today + 2
            try {
                hotel.bookRoom("Tester One", "101", today.plusDays(1), today.plusDays(2), 2);
                System.out.println("[FAIL] Test 2: Double booking overlapping did not fail.");
                failed++;
            } catch (RoomAlreadyBookedException e) {
                System.out.println("[PASS] Test 2: Overlapping double-booking was blocked: " + e.getMessage());
                passed++;
            }
        } catch (Exception e) {
            System.out.println("[FAIL] Test 2: Unexpected error: " + e.getMessage());
            failed++;
        }

        // Test 3: Tariff Calculation
        try {
            Hotel hotel = new Hotel();
            Room room = hotel.getRoom("201"); // Deluxe: Base 3000, Max occupancy 3.
            LocalDate checkIn = LocalDate.now().plusDays(10);
            
            // Ensure no peak season or weekend for standard tariff calculation (or check calculator directly)
            // Let's force a Wednesday stay (e.g. Wednesday to Thursday is 1 day, weekday, no peak month)
            LocalDate wednesday = LocalDate.of(2026, 10, 14); // October 14, 2026 is Wednesday
            LocalDate Thursday = LocalDate.of(2026, 10, 15);  // October 15, 2026 is Thursday
            
            // Guest count = 3 (Deluxe standard is 2, so this is 1 extra guest -> ₹1000 surcharge)
            TariffCalculator.TariffBreakdown bd = TariffCalculator.calculate(room, wednesday, Thursday, 3);
            
            // Expected Base = 3000 * 1 = 3000
            // Extra Guest = 1000
            // Seasonal = 0
            // Total = 4000
            assertEquals(3000.0, bd.getBaseTotal());
            assertEquals(1000.0, bd.getExtraGuestCharge());
            assertEquals(0.0, bd.getSeasonalCharge());
            assertEquals(4000.0, bd.getTotalTariff());
            System.out.println("[PASS] Test 3: Tariff calculator formula base & occupancy surcharge.");
            passed++;
        } catch (Exception e) {
            System.out.println("[FAIL] Test 3: " + e.getMessage());
            failed++;
        }

        // Test 4: Occupancy Constraints
        try {
            Hotel hotel = new Hotel();
            LocalDate today = LocalDate.now();
            
            // Standard Room (101) max occupancy is 2. Let's try to book with 3 guests.
            try {
                hotel.bookRoom("Group Tester", "101", today.plusDays(10), today.plusDays(12), 3);
                System.out.println("[FAIL] Test 4: Maximum occupancy check did not fail.");
                failed++;
            } catch (InvalidGuestCountException e) {
                System.out.println("[PASS] Test 4: Maximum occupancy constraint caught: " + e.getMessage());
                passed++;
            }
        } catch (Exception e) {
            System.out.println("[FAIL] Test 4: Unexpected error: " + e.getMessage());
            failed++;
        }

        // Test 5: Cancellation Logic
        try {
            Hotel hotel = new Hotel();
            String bookingId = "BKG-1001";
            
            // Cancel booking BKG-1001
            hotel.cancelBooking(bookingId);
            Booking booking = hotel.getBookingById(bookingId);
            assertEquals("CANCELLED", booking.getBookingStatus());
            
            // Check that room 101 is now available for booking
            LocalDate today = LocalDate.now();
            boolean isAvail = hotel.isRoomAvailable(hotel.getRoom("101"), today, today.plusDays(3));
            assertEquals(true, isAvail);
            System.out.println("[PASS] Test 5: Cancel Booking frees room availability.");
            passed++;
        } catch (Exception e) {
            System.out.println("[FAIL] Test 5: " + e.getMessage());
            failed++;
        }

        System.out.println("==================================================");
        System.out.format("  VERIFICATION COMPLETED: %d PASSED, %d FAILED  \n", passed, failed);
        System.out.println("==================================================");
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void assertEquals(Object expected, Object actual) {
        if (!expected.equals(actual)) {
            throw new AssertionError(String.format("Assertion Failed! Expected [%s] but got [%s]", expected, actual));
        }
    }

    private static void assertEquals(double expected, double actual) {
        if (Math.abs(expected - actual) > 0.001) {
            throw new AssertionError(String.format("Assertion Failed! Expected [%f] but got [%f]", expected, actual));
        }
    }
}
