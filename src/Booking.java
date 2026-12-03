import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Represents a validated meeting room reservation.
 */
public class Booking {

    private static final AtomicInteger ID_SEQUENCE = new AtomicInteger(1);

    public static final DateTimeFormatter CANONICAL_DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd MMM uuuu", Locale.ENGLISH).withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter FLEX_DATE_FORMAT =
            DateTimeFormatter.ofPattern("d MMM uuuu", Locale.ENGLISH).withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter ISO_DATE_FORMAT =
            DateTimeFormatter.ofPattern("uuuu-MM-dd", Locale.ENGLISH).withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("H:mm", Locale.ENGLISH).withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter CANONICAL_TIME_FORMAT =
            DateTimeFormatter.ofPattern("HH:mm", Locale.ENGLISH);

    private final String bookingId;
    private final User user;
    private final MeetingRoom room;
    private final LocalDate parsedDate;
    private final LocalTime parsedStartTime;
    private final String date;
    private final String time;
    private final int duration;

    public Booking(User user, MeetingRoom room, String date, String time, int duration) {
        this(generateNextId(), user, room, date, time, duration);
    }

    private Booking(String bookingId, User user, MeetingRoom room, String date, String time, int duration) {
        if (user == null) {
            throw new IllegalArgumentException("Guest details are required.");
        }
        if (room == null) {
            throw new IllegalArgumentException("Please select a meeting room capacity.");
        }
        this.parsedDate = parseDate(date);
        this.parsedStartTime = parseTime(time);
        validateDuration(this.parsedStartTime, duration);

        this.bookingId = bookingId;
        this.user = user;
        this.room = room;
        this.date = this.parsedDate.format(CANONICAL_DATE_FORMAT);
        this.time = this.parsedStartTime.format(CANONICAL_TIME_FORMAT);
        this.duration = duration;
    }

    private static String generateNextId() {
        return String.format("BK-%03d", ID_SEQUENCE.getAndIncrement());
    }

    /**
     * Creates a copy of this booking preserving an existing booking ID (used during updates).
     */
    public Booking withBookingId(String existingId) {
        if (existingId == null || existingId.trim().isEmpty()) {
            return this;
        }
        return new Booking(existingId.trim(), this.user, this.room, this.date, this.time, this.duration);
    }

    public static LocalDate parseDate(String dateText) {
        if (dateText == null || dateText.trim().isEmpty()) {
            throw new IllegalArgumentException("Booking date is required.");
        }
        String trimmed = dateText.trim().replaceAll("\\s+", " ");
        try {
            if (trimmed.matches("^\\d{4}-\\d{2}-\\d{2}$")) {
                return LocalDate.parse(trimmed, ISO_DATE_FORMAT);
            }
            if (trimmed.matches("^\\d{1,2} [A-Za-z]{3} \\d{4}$")) {
                return LocalDate.parse(trimmed, FLEX_DATE_FORMAT);
            }
            if (trimmed.matches("^\\d{1,2} [A-Za-z]{3}$")) {
                String withYear = trimmed + " " + LocalDate.now().getYear();
                return LocalDate.parse(withYear, FLEX_DATE_FORMAT);
            }
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Invalid calendar date: \"" + trimmed + "\". Please choose a valid day for the selected month and year.");
        }
        throw new IllegalArgumentException("Invalid date format: \"" + trimmed + "\". Expected e.g. 15 May 2026.");
    }

    public static LocalTime parseTime(String timeText) {
        if (timeText == null || timeText.trim().isEmpty()) {
            throw new IllegalArgumentException("Start time is required.");
        }
        String trimmed = timeText.trim();
        try {
            return LocalTime.parse(trimmed, TIME_FORMAT);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Invalid start time: \"" + trimmed + "\". Valid times are 00:00 to 23:59.");
        }
    }

    public static void validateDuration(LocalTime startTime, int duration) {
        if (duration < 1 || duration > 24) {
            throw new IllegalArgumentException("Duration must be between 1 and 24 hours.");
        }
        int startMinutes = startTime.getHour() * 60 + startTime.getMinute();
        int endMinutes = startMinutes + duration * 60;
        if (endMinutes > 24 * 60) {
            throw new IllegalArgumentException(
                    "Booking ends past midnight (" + formatMinutes(endMinutes) + "). Please choose an earlier start time or fewer hours."
            );
        }
    }

    private static String formatMinutes(int totalMinutes) {
        int h = totalMinutes / 60;
        int m = totalMinutes % 60;
        return String.format("%02d:%02d", h, m);
    }

    public String getBookingId() {
        return bookingId;
    }

    public User getUser() {
        return user;
    }

    public String getUserName() {
        return user.getName();
    }

    public String getUserPhone() {
        return user.getPhone();
    }

    public MeetingRoom getRoom() {
        return room;
    }

    public String getRoomId() {
        return room.getRoomID();
    }

    public String getRoomType() {
        return room.getRoomType();
    }

    public int getRoomCapacity() {
        return room.getCapacity();
    }

    public String getDate() {
        return date;
    }

    public LocalDate getLocalDate() {
        return parsedDate;
    }

    public String getTime() {
        return time;
    }

    public LocalTime getStartTime() {
        return parsedStartTime;
    }

    public int getStartMinutes() {
        return parsedStartTime.getHour() * 60 + parsedStartTime.getMinute();
    }

    public int getEndMinutes() {
        return getStartMinutes() + duration * 60;
    }

    public String getEndTime() {
        return formatMinutes(getEndMinutes());
    }

    public int getDuration() {
        return duration;
    }

    public double getTotalCost() {
        return room.calculateCost(duration);
    }

    /**
     * Checks whether this booking overlaps with another booking for the same room on the same date.
     */
    public boolean conflictsWith(Booking other) {
        if (other == null) {
            return false;
        }
        if (!this.room.getRoomID().equalsIgnoreCase(other.room.getRoomID())) {
            return false;
        }
        if (!this.parsedDate.equals(other.parsedDate)) {
            return false;
        }
        return this.getStartMinutes() < other.getEndMinutes()
                && other.getStartMinutes() < this.getEndMinutes();
    }

    @Override
    public String toString() {
        return "Booking ID: " + bookingId
                + "\n==============================\n"
                + user.toString()
                + "\n------------------------------"
                + room.toString()
                + "\n------------------------------"
                + "\nDate: " + date
                + "\nTime Slot: " + time + " - " + getEndTime()
                + "\nDuration: " + duration + (duration == 1 ? " hour" : " hours")
                + "\nTotal Cost: RM " + String.format("%.2f", getTotalCost())
                + "\n==============================";
    }
}
