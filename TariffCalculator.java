package HotelBookingSystem;

import java.time.LocalDate;
import java.time.DayOfWeek;
import java.time.temporal.ChronoUnit;

public class TariffCalculator {

    public static class TariffBreakdown {
        private final int nights;
        private final double basePrice;
        private final double baseTotal;
        private final double seasonalCharge;
        private final double extraGuestCharge;
        private final finalTotal totalTariff;

        public TariffBreakdown(int nights, double basePrice, double seasonalCharge, double extraGuestCharge) {
            this.nights = nights;
            this.basePrice = basePrice;
            this.baseTotal = basePrice * nights;
            this.seasonalCharge = seasonalCharge;
            this.extraGuestCharge = extraGuestCharge;
            this.totalTariff = new finalTotal(this.baseTotal + seasonalCharge + extraGuestCharge);
        }

        public int getNights() { return nights; }
        public double getBasePrice() { return basePrice; }
        public double getBaseTotal() { return baseTotal; }
        public double getSeasonalCharge() { return seasonalCharge; }
        public double getExtraGuestCharge() { return extraGuestCharge; }
        public double getTotalTariff() { return totalTariff.getValue(); }
    }

    // A tiny wrapper class to avoid any complex naming issues or to hold double value
    private static class finalTotal {
        private final double value;
        public finalTotal(double value) {
            this.value = value;
        }
        public double getValue() {
            return value;
        }
    }

    /**
     * Calculates the breakdown of hotel room tariff based on:
     * Total Tariff = (Base Price * Stay Nights) + Seasonal Charges + Occupancy Charges
     */
    public static TariffBreakdown calculate(Room room, LocalDate checkIn, LocalDate checkOut, int numberOfGuests) {
        // Calculate nights
        long daysBetween = ChronoUnit.DAYS.between(checkIn, checkOut);
        int nights = (daysBetween <= 0) ? 1 : (int) daysBetween;

        // Base price per night
        double basePrice = room.getBasePrice();

        // Seasonal Charge Calculation
        // Flat ₹500 seasonal charge if dates overlap peak months (June, July, December) 
        // or contain a weekend night (Friday/Saturday)
        double seasonalCharge = 0.0;
        if (isPeakSeason(checkIn, checkOut) || containsWeekend(checkIn, checkOut)) {
            seasonalCharge = 500.0;
        }

        // Extra Guest Surcharge
        // Standard capacity is 2 guests. Extra guests are charged ₹1000 per extra guest (per stay).
        double extraGuestCharge = 0.0;
        if (numberOfGuests > 2) {
            extraGuestCharge = (numberOfGuests - 2) * 1000.0;
        }

        return new TariffBreakdown(nights, basePrice, seasonalCharge, extraGuestCharge);
    }

    private static boolean isPeakSeason(LocalDate start, LocalDate end) {
        LocalDate current = start;
        while (!current.isAfter(end)) {
            int month = current.getMonthValue();
            // December (12), June (6), July (7) are peak holiday periods
            if (month == 12 || month == 6 || month == 7) {
                return true;
            }
            current = current.plusDays(1);
        }
        return false;
    }

    private static boolean containsWeekend(LocalDate start, LocalDate end) {
        LocalDate current = start;
        while (current.isBefore(end)) { // check night-by-night
            DayOfWeek day = current.getDayOfWeek();
            if (day == DayOfWeek.FRIDAY || day == DayOfWeek.SATURDAY) {
                return true;
            }
            current = current.plusDays(1);
        }
        return false;
    }
}
