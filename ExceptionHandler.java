package HotelBookingSystem;

public class ExceptionHandler {
    
    public static class InvalidRoomNumberException extends Exception {
        public InvalidRoomNumberException(String message) {
            super(message);
        }
    }

    public static class InvalidDatesException extends Exception {
        public InvalidDatesException(String message) {
            super(message);
        }
    }

    public static class RoomAlreadyBookedException extends Exception {
        public RoomAlreadyBookedException(String message) {
            super(message);
        }
    }

    public static class BookingNotFoundException extends Exception {
        public BookingNotFoundException(String message) {
            super(message);
        }
    }

    public static class InvalidGuestCountException extends Exception {
        public InvalidGuestCountException(String message) {
            super(message);
        }
    }

    public static class InvalidCategoryException extends Exception {
        public InvalidCategoryException(String message) {
            super(message);
        }
    }
}
