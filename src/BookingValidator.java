import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Centralized input validation and factory helpers for meeting room bookings.
 */
public final class BookingValidator {

    private BookingValidator() {
    }

    public static MeetingRoom createRoom(String roomId, String roomType) {
        if (roomType == null || roomType.trim().isEmpty()) {
            throw new IllegalArgumentException("Please select a meeting room capacity (Small, Medium, or Large).");
        }
        String normalized = roomType.trim().toLowerCase();
        switch (normalized) {
            case "small":
                return new SmallRoom(roomId);
            case "medium":
                return new MediumRoom(roomId);
            case "large":
                return new LargeRoom(roomId);
            default:
                throw new IllegalArgumentException("Unsupported room type: " + roomType);
        }
    }

    public static int parseDuration(String hoursText) {
        if (hoursText == null || hoursText.trim().isEmpty()) {
            throw new IllegalArgumentException("Duration (hours) is required.");
        }
        String trimmed = hoursText.trim();
        int duration;
        try {
            duration = Integer.parseInt(trimmed);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Duration must be a whole number between 1 and 24 hours.");
        }
        if (duration < 1 || duration > 24) {
            throw new IllegalArgumentException("Duration must be between 1 and 24 hours.");
        }
        return duration;
    }

    public static void validateNotInPast(LocalDate date, LocalTime startTime) {
        LocalDateTime requested = LocalDateTime.of(date, startTime);
        LocalDateTime now = LocalDateTime.now().withSecond(0).withNano(0);
        if (requested.isBefore(now)) {
            throw new IllegalArgumentException(
                    "Selected date and start time (" + date.format(Booking.CANONICAL_DATE_FORMAT)
                    + " " + startTime + ") cannot be in the past."
            );
        }
    }

    public static Booking buildAndValidate(
            String guestName,
            String phone,
            String roomId,
            String roomType,
            String day,
            String month,
            String year,
            String hour,
            String minute,
            String durationText,
            boolean enforceFutureDateTime
    ) {
        User user = new User(guestName, phone);
        MeetingRoom room = createRoom(roomId, roomType);

        String dateStr = (day == null ? "" : day.trim()) + " "
                + (month == null ? "" : month.trim()) + " "
                + (year == null ? "" : year.trim());
        String timeStr = (hour == null ? "" : hour.trim()) + ":"
                + (minute == null ? "" : minute.trim());

        int duration = parseDuration(durationText);
        Booking booking = new Booking(user, room, dateStr, timeStr, duration);

        if (enforceFutureDateTime) {
            validateNotInPast(booking.getLocalDate(), booking.getStartTime());
        }
        return booking;
    }
}
