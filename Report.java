package HotelBookingSystem;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class Report {

    private static final String BORDER_LINE = "+----------------------+----------------------+----------------------+----------------------+----------------------+";
    private static final String RESET = "\u001B[0m";
    private static final String BOLD = "\u001B[1m";
    private static final String GREEN = "\u001B[32m";
    private static final String CYAN = "\u001B[36m";
    private static final String YELLOW = "\u001B[33m";
    private static final String PURPLE = "\u001B[35m";

    public static void printHeader(String title) {
        System.out.println("\n" + CYAN + BOLD + "==========================================================================================" + RESET);
        int padding = (90 - title.length()) / 2;
        System.out.println(" ".repeat(padding) + BOLD + title.toUpperCase() + RESET);
        System.out.println(CYAN + BOLD + "==========================================================================================" + RESET);
    }

    public static void printAllRooms(List<Room> rooms) {
        printHeader("All Rooms in System");
        System.out.format("+------------+-------------+----------------------+------------+---------------------+\n");
        System.out.format("| Room ID    | Room Number | Category             | Base Price | Status              |\n");
        System.out.format("+------------+-------------+----------------------+------------+---------------------+\n");
        for (Room r : rooms) {
            String status = r.isAvailable() ? GREEN + "Operational" + RESET : YELLOW + "Maintenance" + RESET;
            System.out.format("| %-10s | %-11s | %-20s | ₹%-9.2f | %-28s |\n",
                    r.getRoomId(), r.getRoomNumber(), r.getCategory().getCategoryName(), r.getBasePrice(), status);
        }
        System.out.format("+------------+-------------+----------------------+------------+---------------------+\n");
    }

    public static void printAvailableRooms(List<Room> rooms, List<Booking> bookings, LocalDate start, LocalDate end) {
        printHeader("Available Rooms from " + start + " to " + end);
        
        List<Room> available = rooms.stream()
                .filter(Room::isAvailable)
                .filter(room -> isRoomAvailableForDates(room, bookings, start, end))
                .collect(Collectors.toList());

        if (available.isEmpty()) {
            System.out.println(YELLOW + "No rooms available for the selected dates." + RESET);
            return;
        }

        System.out.format("+------------+-------------+----------------------+------------+-----------------+\n");
        System.out.format("| Room ID    | Room Number | Category             | Base Price | Max Occupancy   |\n");
        System.out.format("+------------+-------------+----------------------+------------+-----------------+\n");
        for (Room r : available) {
            System.out.format("| %-10s | %-11s | %-20s | ₹%-9.2f | %-15d |\n",
                    r.getRoomId(), r.getRoomNumber(), r.getCategory().getCategoryName(), r.getBasePrice(), r.getCategory().getMaxOccupancy());
        }
        System.out.format("+------------+-------------+----------------------+------------+-----------------+\n");
    }

    public static void printBookedRooms(List<Booking> bookings, LocalDate date) {
        printHeader("Booked Rooms on " + date);
        List<Booking> activeOnDate = bookings.stream()
                .filter(b -> b.getBookingStatus().equals("ACTIVE"))
                .filter(b -> !date.isBefore(b.getCheckInDate()) && date.isBefore(b.getCheckOutDate()))
                .collect(Collectors.toList());

        if (activeOnDate.isEmpty()) {
            System.out.println(YELLOW + "No rooms booked on this date." + RESET);
            return;
        }

        System.out.format("+------------+-------------+----------------------+----------------------+----------------------+\n");
        System.out.format("| Booking ID | Room Number | Guest Name           | Check-in             | Check-out            |\n");
        System.out.format("+------------+-------------+----------------------+----------------------+----------------------+\n");
        for (Booking b : activeOnDate) {
            System.out.format("| %-10s | %-11s | %-20s | %-20s | %-20s |\n",
                    b.getBookingId(), b.getRoom().getRoomNumber(), b.getGuestName(), b.getCheckInDate(), b.getCheckOutDate());
        }
        System.out.format("+------------+-------------+----------------------+----------------------+----------------------+\n");
    }

    public static void printCancelledBookings(List<Booking> bookings) {
        printHeader("Cancelled Bookings History");
        List<Booking> cancelled = bookings.stream()
                .filter(b -> b.getBookingStatus().equals("CANCELLED"))
                .collect(Collectors.toList());

        if (cancelled.isEmpty()) {
            System.out.println(YELLOW + "No cancelled bookings found." + RESET);
            return;
        }

        System.out.format("+------------+----------------------+-------------+----------------------+----------------------+\n");
        System.out.format("| Booking ID | Guest Name           | Room Number | Check-in             | Check-out            |\n");
        System.out.format("+------------+----------------------+-------------+----------------------+----------------------+\n");
        for (Booking b : cancelled) {
            System.out.format("| %-10s | %-20s | %-11s | %-20s | %-20s |\n",
                    b.getBookingId(), b.getGuestName(), b.getRoom().getRoomNumber(), b.getCheckInDate(), b.getCheckOutDate());
        }
        System.out.format("+------------+----------------------+-------------+----------------------+----------------------+\n");
    }

    public static void printBookingHistory(List<Booking> bookings) {
        printHeader("Full Booking History");
        if (bookings.isEmpty()) {
            System.out.println(YELLOW + "No bookings recorded in the system yet." + RESET);
            return;
        }

        System.out.format("+------------+----------------------+-------------+------------+------------+------------+-----------+\n");
        System.out.format("| Booking ID | Guest Name           | Room Number | Check-in   | Check-out  | Tariff     | Status    |\n");
        System.out.format("+------------+----------------------+-------------+------------+------------+------------+-----------+\n");
        for (Booking b : bookings) {
            String status = b.getBookingStatus().equals("ACTIVE") ? GREEN + "ACTIVE" + RESET : YELLOW + "CANCELLED" + RESET;
            System.out.format("| %-10s | %-20s | %-11s | %-10s | %-10s | ₹%-9.2f | %-18s |\n",
                    b.getBookingId(), b.getGuestName(), b.getRoom().getRoomNumber(), b.getCheckInDate(), b.getCheckOutDate(), b.getTotalTariff(), status);
        }
        System.out.format("+------------+----------------------+-------------+------------+------------+------------+-----------+\n");
    }

    public static void printDailyBookingReport(List<Booking> bookings, LocalDate date) {
        printHeader("Daily Booking Activity Report: " + date);
        
        List<Booking> checkIns = bookings.stream()
                .filter(b -> b.getCheckInDate().equals(date))
                .collect(Collectors.toList());

        List<Booking> checkOuts = bookings.stream()
                .filter(b -> b.getCheckOutDate().equals(date))
                .collect(Collectors.toList());

        System.out.println(BOLD + "\n>>> Check-ins Scheduled for Today (" + checkIns.size() + "):" + RESET);
        if (checkIns.isEmpty()) {
            System.out.println("  None");
        } else {
            for (Booking b : checkIns) {
                System.out.format("  - ID: %s | Guest: %s | Room: %s | Tariff: ₹%.2f (%s)\n",
                        b.getBookingId(), b.getGuestName(), b.getRoom().getRoomNumber(), b.getTotalTariff(), b.getBookingStatus());
            }
        }

        System.out.println(BOLD + "\n>>> Check-outs Scheduled for Today (" + checkOuts.size() + "):" + RESET);
        if (checkOuts.isEmpty()) {
            System.out.println("  None");
        } else {
            for (Booking b : checkOuts) {
                System.out.format("  - ID: %s | Guest: %s | Room: %s | Tariff: ₹%.2f (%s)\n",
                        b.getBookingId(), b.getGuestName(), b.getRoom().getRoomNumber(), b.getTotalTariff(), b.getBookingStatus());
            }
        }
    }

    public static void printRevenueReport(List<Booking> bookings) {
        printHeader("Revenue & Analytics Report");

        long activeBookings = bookings.stream().filter(b -> b.getBookingStatus().equals("ACTIVE")).count();
        long cancelledBookings = bookings.stream().filter(b -> b.getBookingStatus().equals("CANCELLED")).count();
        
        double totalRevenue = bookings.stream()
                .filter(b -> b.getBookingStatus().equals("ACTIVE"))
                .mapToDouble(Booking::getTotalTariff)
                .sum();

        double lostRevenue = bookings.stream()
                .filter(b -> b.getBookingStatus().equals("CANCELLED"))
                .mapToDouble(Booking::getTotalTariff)
                .sum();

        System.out.println(BOLD + "Summary Statistics:" + RESET);
        System.out.println("-------------------");
        System.out.format("  Active Bookings     : %d\n", activeBookings);
        System.out.format("  Cancelled Bookings  : %d\n", cancelledBookings);
        System.out.format("  Total Realized Rev  : " + GREEN + BOLD + "₹%.2f\n" + RESET, totalRevenue);
        System.out.format("  Lost Revenue (Canc) : " + YELLOW + "₹%.2f\n" + RESET, lostRevenue);
        System.out.println("-------------------");
    }

    public static boolean isRoomAvailableForDates(Room room, List<Booking> bookings, LocalDate start, LocalDate end) {
        for (Booking b : bookings) {
            if (b.getRoom().getRoomNumber().equals(room.getRoomNumber()) && b.getBookingStatus().equals("ACTIVE")) {
                // If dates overlap
                if (b.getCheckInDate().isBefore(end) && b.getCheckOutDate().isAfter(start)) {
                    return false;
                }
            }
        }
        return true;
    }
}
