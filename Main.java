package HotelBookingSystem;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;
import HotelBookingSystem.ExceptionHandler.*;

public class Main {

    private static final String RESET = "\u001B[0m";
    private static final String BOLD = "\u001B[1m";
    private static final String RED = "\u001B[31m";
    private static final String GREEN = "\u001B[32m";
    private static final String YELLOW = "\u001B[33m";
    private static final String CYAN = "\u001B[36m";
    private static final String PURPLE = "\u001B[35m";

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public static void main(String[] args) {
        Hotel hotel = new Hotel();
        Scanner scanner = new Scanner(System.in);

        printWelcomeBanner();

        boolean running = true;
        while (running) {
            System.out.println("\n" + CYAN + BOLD + "================== MAIN MENU ==================" + RESET);
            System.out.println("1. " + BOLD + "Admin Access" + RESET);
            System.out.println("2. " + BOLD + "Customer Portal" + RESET);
            System.out.println("3. " + RED + "Exit Application" + RESET);
            System.out.println(CYAN + "===============================================" + RESET);
            System.out.print("Select User Persona (1-3): ");

            int choice = readInt(scanner);
            switch (choice) {
                case 1:
                    handleAdminLogin(scanner, hotel);
                    break;
                case 2:
                    handleCustomerPortal(scanner, hotel);
                    break;
                case 3:
                    System.out.println("\n" + GREEN + BOLD + "Thank you for using the Hotel Room Booking System! Goodbye." + RESET);
                    running = false;
                    break;
                default:
                    System.out.println(RED + "Invalid choice. Please enter a number between 1 and 3." + RESET);
            }
        }
        scanner.close();
    }

    private static void printWelcomeBanner() {
        System.out.println(CYAN + BOLD + "********************************************************************************" + RESET);
        System.out.println(CYAN + BOLD + "*                                                                              *" + RESET);
        System.out.println(CYAN + BOLD + "*                  " + GREEN + "WELCOME TO THE HOTEL ROOM BOOKING SYSTEM" + CYAN + "                    *" + RESET);
        System.out.println(CYAN + BOLD + "*                                                                              *" + RESET);
        System.out.println(CYAN + BOLD + "********************************************************************************" + RESET);
    }

    // --- Admin Module ---

    private static void handleAdminLogin(Scanner scanner, Hotel hotel) {
        System.out.println("\n" + PURPLE + BOLD + "--- Admin Authorization ---" + RESET);
        System.out.print("Enter Admin Username (default: admin): ");
        String username = scanner.nextLine().trim();
        System.out.print("Enter Admin Password (default: admin): ");
        String password = scanner.nextLine().trim();

        if (username.equalsIgnoreCase("admin") && password.equals("admin")) {
            System.out.println(GREEN + BOLD + "Authentication Successful! Access Granted." + RESET);
            runAdminMenu(scanner, hotel);
        } else {
            System.out.println(RED + "Invalid username or password. Access Denied." + RESET);
        }
    }

    private static void runAdminMenu(Scanner scanner, Hotel hotel) {
        boolean back = false;
        while (!back) {
            System.out.println("\n" + PURPLE + BOLD + "================== ADMIN PANEL ==================" + RESET);
            System.out.println("1. Room Category Management");
            System.out.println("2. Room Management");
            System.out.println("3. Reports & Analytics");
            System.out.println("4. Logout");
            System.out.println(PURPLE + "================================================" + RESET);
            System.out.print("Select Menu Option (1-4): ");

            int choice = readInt(scanner);
            switch (choice) {
                case 1:
                    runCategoryMenu(scanner, hotel);
                    break;
                case 2:
                    runRoomMenu(scanner, hotel);
                    break;
                case 3:
                    runReportsMenu(scanner, hotel);
                    break;
                case 4:
                    System.out.println(YELLOW + "Logging out from Admin Panel..." + RESET);
                    back = true;
                    break;
                default:
                    System.out.println(RED + "Invalid option. Please enter 1-4." + RESET);
            }
        }
    }

    private static void runCategoryMenu(Scanner scanner, Hotel hotel) {
        boolean back = false;
        while (!back) {
            System.out.println("\n" + BOLD + ">>> Category Management Menu:" + RESET);
            System.out.println("1. Add Room Category");
            System.out.println("2. View All Categories");
            System.out.println("3. Update Room Category");
            System.out.println("4. Delete Room Category");
            System.out.println("5. Back to Admin Menu");
            System.out.print("Select option (1-5): ");

            int choice = readInt(scanner);
            switch (choice) {
                case 1:
                    System.out.print("Enter Category ID (e.g. CAT-004): ");
                    String id = scanner.nextLine().trim();
                    System.out.print("Enter Category Name (e.g. Standard, Executive): ");
                    String name = scanner.nextLine().trim();
                    System.out.print("Enter Base Tariff (₹): ");
                    double tariff = readDouble(scanner);
                    System.out.print("Enter Max Occupancy: ");
                    int occupancy = readInt(scanner);
                    try {
                        hotel.addCategory(new RoomCategory(id, name, tariff, occupancy));
                        System.out.println(GREEN + "Category added successfully!" + RESET);
                    } catch (InvalidCategoryException e) {
                        System.out.println(RED + "Error: " + e.getMessage() + RESET);
                    }
                    break;

                case 2:
                    System.out.println("\n" + BOLD + "Room Categories in System:" + RESET);
                    List<RoomCategory> cats = hotel.getAllCategories();
                    System.out.format("+------------+----------------------+------------+---------------+\n");
                    System.out.format("| ID         | Name                 | Tariff     | Max Occupancy |\n");
                    System.out.format("+------------+----------------------+------------+---------------+\n");
                    for (RoomCategory c : cats) {
                        System.out.format("| %-10s | %-20s | ₹%-9.2f | %-13d |\n",
                                c.getCategoryId(), c.getCategoryName(), c.getBaseTariff(), c.getMaxOccupancy());
                    }
                    System.out.format("+------------+----------------------+------------+---------------+\n");
                    break;

                case 3:
                    System.out.print("Enter existing Category ID to update: ");
                    String updateId = scanner.nextLine().trim();
                    try {
                        RoomCategory cat = hotel.getCategory(updateId);
                        System.out.println("Current details: " + cat);
                        System.out.print("Enter New Name (leave blank to keep current): ");
                        String newName = scanner.nextLine().trim();
                        if (newName.isEmpty()) newName = cat.getCategoryName();
                        
                        System.out.print("Enter New Base Tariff (or -1 to keep current): ");
                        double newTariff = readDouble(scanner);
                        if (newTariff < 0) newTariff = cat.getBaseTariff();

                        System.out.print("Enter New Max Occupancy (or -1 to keep current): ");
                        int newOcc = readInt(scanner);
                        if (newOcc < 0) newOcc = cat.getMaxOccupancy();

                        hotel.updateCategory(updateId, newName, newTariff, newOcc);
                        System.out.println(GREEN + "Category updated successfully!" + RESET);
                    } catch (InvalidCategoryException e) {
                        System.out.println(RED + "Error: " + e.getMessage() + RESET);
                    }
                    break;

                case 4:
                    System.out.print("Enter Category ID to delete: ");
                    String delId = scanner.nextLine().trim();
                    try {
                        hotel.deleteCategory(delId);
                        System.out.println(GREEN + "Category deleted successfully!" + RESET);
                    } catch (InvalidCategoryException e) {
                        System.out.println(RED + "Error: " + e.getMessage() + RESET);
                    }
                    break;

                case 5:
                    back = true;
                    break;

                default:
                    System.out.println(RED + "Invalid option." + RESET);
            }
        }
    }

    private static void runRoomMenu(Scanner scanner, Hotel hotel) {
        boolean back = false;
        while (!back) {
            System.out.println("\n" + BOLD + ">>> Room Management Menu:" + RESET);
            System.out.println("1. Add Room");
            System.out.println("2. View All Rooms");
            System.out.println("3. Update Room");
            System.out.println("4. Delete Room");
            System.out.println("5. Back to Admin Menu");
            System.out.print("Select option (1-5): ");

            int choice = readInt(scanner);
            switch (choice) {
                case 1:
                    System.out.print("Enter Unique Room ID (e.g. RM-103): ");
                    String id = scanner.nextLine().trim();
                    System.out.print("Enter Room Number (e.g. 103): ");
                    String num = scanner.nextLine().trim();
                    
                    System.out.print("Enter Category ID for the room: ");
                    String catId = scanner.nextLine().trim();
                    try {
                        RoomCategory category = hotel.getCategory(catId);
                        System.out.print("Enter Base Price Override (or -1 to use category base rate): ");
                        double price = readDouble(scanner);
                        
                        Room newRoom = (price < 0) 
                                ? new Room(id, num, category)
                                : new Room(id, num, category, price);

                        hotel.addRoom(newRoom);
                        System.out.println(GREEN + "Room " + num + " added successfully!" + RESET);
                    } catch (InvalidCategoryException | InvalidRoomNumberException e) {
                        System.out.println(RED + "Error: " + e.getMessage() + RESET);
                    }
                    break;

                case 2:
                    Report.printAllRooms(hotel.getAllRooms());
                    break;

                case 3:
                    System.out.print("Enter Room Number to update: ");
                    String updateNum = scanner.nextLine().trim();
                    try {
                        Room r = hotel.getRoom(updateNum);
                        System.out.println("Current details: " + r);
                        
                        System.out.print("Enter Category ID (leave blank to keep current): ");
                        String newCatId = scanner.nextLine().trim();
                        RoomCategory newCat = r.getCategory();
                        if (!newCatId.isEmpty()) {
                            newCat = hotel.getCategory(newCatId);
                        }

                        System.out.print("Enter Base Price (or -1 to keep current): ");
                        double newPrice = readDouble(scanner);
                        if (newPrice < 0) newPrice = r.getBasePrice();

                        System.out.print("Is room operational? (true/false, or enter to keep current): ");
                        String opStr = scanner.nextLine().trim();
                        boolean isOp = r.isAvailable();
                        if (!opStr.isEmpty()) {
                            isOp = Boolean.parseBoolean(opStr);
                        }

                        hotel.updateRoom(updateNum, newCat, newPrice, isOp);
                        System.out.println(GREEN + "Room updated successfully!" + RESET);
                    } catch (InvalidRoomNumberException | InvalidCategoryException e) {
                        System.out.println(RED + "Error: " + e.getMessage() + RESET);
                    }
                    break;

                case 4:
                    System.out.print("Enter Room Number to delete: ");
                    String delNum = scanner.nextLine().trim();
                    try {
                        hotel.deleteRoom(delNum);
                        System.out.println(GREEN + "Room deleted successfully!" + RESET);
                    } catch (InvalidRoomNumberException e) {
                        System.out.println(RED + "Error: " + e.getMessage() + RESET);
                    }
                    break;

                case 5:
                    back = true;
                    break;

                default:
                    System.out.println(RED + "Invalid option." + RESET);
            }
        }
    }

    private static void runReportsMenu(Scanner scanner, Hotel hotel) {
        boolean back = false;
        while (!back) {
            System.out.println("\n" + BOLD + ">>> Reports & Analytics Menu:" + RESET);
            System.out.println("1. Room Directory (All Rooms)");
            System.out.println("2. Available Rooms for Date Range");
            System.out.println("3. Currently Occupied Rooms");
            System.out.println("4. Cancelled Bookings History");
            System.out.println("5. Daily Booking Activity Report");
            System.out.println("6. Revenue & Financial Summary");
            System.out.println("7. Back to Admin Menu");
            System.out.print("Select report option (1-7): ");

            int choice = readInt(scanner);
            switch (choice) {
                case 1:
                    Report.printAllRooms(hotel.getAllRooms());
                    break;

                case 2:
                    LocalDate start = readDate(scanner, "Enter Check-in Date (yyyy-MM-dd): ");
                    LocalDate end = readDate(scanner, "Enter Check-out Date (yyyy-MM-dd): ");
                    if (start != null && end != null) {
                        Report.printAvailableRooms(hotel.getAllRooms(), hotel.getAllBookings(), start, end);
                    }
                    break;

                case 3:
                    LocalDate searchDate = readDate(scanner, "Enter Date to check occupancy (yyyy-MM-dd, default today): ");
                    if (searchDate == null) searchDate = LocalDate.now();
                    Report.printBookedRooms(hotel.getAllBookings(), searchDate);
                    break;

                case 4:
                    Report.printCancelledBookings(hotel.getAllBookings());
                    break;

                case 5:
                    LocalDate dailyDate = readDate(scanner, "Enter Date for Activity Report (yyyy-MM-dd, default today): ");
                    if (dailyDate == null) dailyDate = LocalDate.now();
                    Report.printDailyBookingReport(hotel.getAllBookings(), dailyDate);
                    break;

                case 6:
                    Report.printRevenueReport(hotel.getAllBookings());
                    break;

                case 7:
                    back = true;
                    break;

                default:
                    System.out.println(RED + "Invalid option." + RESET);
            }
        }
    }

    // --- Customer Module ---

    private static void handleCustomerPortal(Scanner scanner, Hotel hotel) {
        System.out.println("\n" + GREEN + BOLD + "--- Welcome to the Customer Portal ---" + RESET);
        System.out.print("Enter your Name to continue: ");
        String customerName = scanner.nextLine().trim();
        if (customerName.isEmpty()) {
            customerName = "Valued Guest";
        }

        System.out.println(GREEN + "Welcome, " + BOLD + customerName + RESET + "!");

        boolean back = false;
        while (!back) {
            System.out.println("\n" + GREEN + BOLD + "================ CUSTOMER PORTAL ================" + RESET);
            System.out.println("1. Find Available Rooms (Check Availability)");
            System.out.println("2. Calculate Tariff Quote & Book Room");
            System.out.println("3. Cancel Booking");
            System.out.println("4. Search Booking details");
            System.out.println("5. Return to Main Menu");
            System.out.println(GREEN + "=================================================" + RESET);
            System.out.print("Select Menu Option (1-5): ");

            int choice = readInt(scanner);
            switch (choice) {
                case 1:
                    LocalDate start = readDate(scanner, "Enter Proposed Check-in Date (yyyy-MM-dd): ");
                    LocalDate end = readDate(scanner, "Enter Proposed Check-out Date (yyyy-MM-dd): ");
                    if (start != null && end != null) {
                        try {
                            BookingValidator.validateDates(start, end);
                            Report.printAvailableRooms(hotel.getAllRooms(), hotel.getAllBookings(), start, end);
                        } catch (InvalidDatesException e) {
                            System.out.println(RED + "Validation Error: " + e.getMessage() + RESET);
                        }
                    }
                    break;

                case 2:
                    System.out.print("Enter Room Number you wish to book: ");
                    String roomNum = scanner.nextLine().trim();
                    LocalDate bStart = readDate(scanner, "Enter Check-in Date (yyyy-MM-dd): ");
                    LocalDate bEnd = readDate(scanner, "Enter Check-out Date (yyyy-MM-dd): ");
                    System.out.print("Enter Number of Guests: ");
                    int guests = readInt(scanner);

                    try {
                        // Validate inputs first
                        BookingValidator.validateDates(bStart, bEnd);
                        Room targetRoom = hotel.getRoom(roomNum);
                        BookingValidator.validateGuestCount(guests, targetRoom.getCategory());

                        if (!hotel.isRoomAvailable(targetRoom, bStart, bEnd)) {
                            throw new RoomAlreadyBookedException("Room is already occupied/booked during these dates.");
                        }

                        // Generate Price Quote
                        TariffCalculator.TariffBreakdown bd = TariffCalculator.calculate(targetRoom, bStart, bEnd, guests);
                        System.out.println("\n" + CYAN + BOLD + "--------------- TARIFF QUOTE ---------------" + RESET);
                        System.out.format("Room Number      : %s (%s Category)\n", targetRoom.getRoomNumber(), targetRoom.getCategory().getCategoryName());
                        System.out.format("Stay Nights      : %d night(s) (₹%.2f per night)\n", bd.getNights(), bd.getBasePrice());
                        System.out.format("Base Tariff      : ₹%.2f\n", bd.getBaseTotal());
                        System.out.format("Seasonal Surchg. : ₹%.2f\n", bd.getSeasonalCharge());
                        System.out.format("Extra Guest Chg. : ₹%.2f\n", bd.getExtraGuestCharge());
                        System.out.format("Total Tariff     : " + GREEN + BOLD + "₹%.2f\n" + RESET, bd.getTotalTariff());
                        System.out.println(CYAN + "--------------------------------------------" + RESET);
                        
                        System.out.print("Do you confirm this booking? (yes/no): ");
                        String confirm = scanner.nextLine().trim();
                        if (confirm.equalsIgnoreCase("yes") || confirm.equalsIgnoreCase("y")) {
                            Booking confirmed = hotel.bookRoom(customerName, roomNum, bStart, bEnd, guests);
                            System.out.println("\n" + GREEN + BOLD + "Booking Confirmed Successfully!" + RESET);
                            System.out.println(confirmed);
                        } else {
                            System.out.println(YELLOW + "Booking process cancelled by user." + RESET);
                        }
                    } catch (Exception e) {
                        System.out.println(RED + "Booking Failed: " + e.getMessage() + RESET);
                    }
                    break;

                case 3:
                    System.out.print("Enter Booking ID to cancel (e.g. BKG-1001): ");
                    String bkId = scanner.nextLine().trim();
                    try {
                        Booking b = hotel.getBookingById(bkId);
                        System.out.println("Booking Found: " + b);
                        System.out.print("Are you sure you want to cancel? (yes/no): ");
                        String confirm = scanner.nextLine().trim();
                        if (confirm.equalsIgnoreCase("yes") || confirm.equalsIgnoreCase("y")) {
                            hotel.cancelBooking(bkId);
                            System.out.println(GREEN + "Booking cancelled successfully. Room is now freed." + RESET);
                        } else {
                            System.out.println(YELLOW + "Cancellation aborted." + RESET);
                        }
                    } catch (BookingNotFoundException e) {
                        System.out.println(RED + "Error: " + e.getMessage() + RESET);
                    }
                    break;

                case 4:
                    System.out.println("Search booking by:\n1. Booking ID\n2. Guest Name");
                    System.out.print("Select search mode (1-2): ");
                    int searchMode = readInt(scanner);
                    if (searchMode == 1) {
                        System.out.print("Enter Booking ID (e.g., BKG-1001): ");
                        String bId = scanner.nextLine().trim();
                        try {
                            Booking b = hotel.getBookingById(bId);
                            System.out.println("\n" + GREEN + BOLD + "Booking Details:" + RESET);
                            System.out.println(b);
                        } catch (BookingNotFoundException e) {
                            System.out.println(RED + "Error: " + e.getMessage() + RESET);
                        }
                    } else if (searchMode == 2) {
                        System.out.print("Enter Guest Name query: ");
                        String qName = scanner.nextLine().trim();
                        List<Booking> results = hotel.searchBookingsByGuest(qName);
                        if (results.isEmpty()) {
                            System.out.println(YELLOW + "No bookings found matching: '" + qName + "'" + RESET);
                        } else {
                            System.out.println("\n" + GREEN + BOLD + "Search Results:" + RESET);
                            for (Booking b : results) {
                                System.out.println("  " + b);
                            }
                        }
                    } else {
                        System.out.println(RED + "Invalid search mode." + RESET);
                    }
                    break;

                case 5:
                    back = true;
                    break;

                default:
                    System.out.println(RED + "Invalid option." + RESET);
            }
        }
    }

    // --- Input Sanitizers ---

    private static int readInt(Scanner scanner) {
        while (true) {
            String line = scanner.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.print(RED + "Invalid input. Please enter a valid integer: " + RESET);
            }
        }
    }

    private static double readDouble(Scanner scanner) {
        while (true) {
            String line = scanner.nextLine().trim();
            try {
                return Double.parseDouble(line);
            } catch (NumberFormatException e) {
                System.out.print(RED + "Invalid input. Please enter a valid decimal number: " + RESET);
            }
        }
    }

    private static LocalDate readDate(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) {
                return null;
            }
            try {
                return LocalDate.parse(line, DATE_FORMATTER);
            } catch (DateTimeParseException e) {
                System.out.println(RED + "Invalid format! Please use yyyy-MM-dd." + RESET);
            }
        }
    }
}
