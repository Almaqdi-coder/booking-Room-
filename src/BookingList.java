import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Manages the collection of meeting room bookings with conflict and consistency validation.
 */
public class BookingList {

    private final Booking[] bookings;
    private int count;

    public BookingList(int size) {
        if (size <= 0) {
            throw new IllegalArgumentException("Booking list capacity must be positive.");
        }
        bookings = new Booking[size];
        count = 0;
    }

    /**
     * Finds a conflicting booking for the same room, date, and overlapping time slot.
     * Optionally excludes a booking ID (used when updating an existing booking).
     */
    public Booking findConflict(Booking candidate, String excludeBookingId) {
        if (candidate == null) {
            return null;
        }
        for (int i = 0; i < count; i++) {
            Booking existing = bookings[i];
            if (excludeBookingId != null && existing.getBookingId().equalsIgnoreCase(excludeBookingId)) {
                continue;
            }
            if (candidate.conflictsWith(existing)) {
                return existing;
            }
        }
        return null;
    }

    /**
     * Checks if the same room ID is already booked under a different room size/type.
     */
    public String findRoomTypeMismatch(Booking candidate, String excludeBookingId) {
        if (candidate == null) {
            return null;
        }
        for (int i = 0; i < count; i++) {
            Booking existing = bookings[i];
            if (excludeBookingId != null && existing.getBookingId().equalsIgnoreCase(excludeBookingId)) {
                continue;
            }
            if (existing.getRoomId().equalsIgnoreCase(candidate.getRoomId())
                    && !existing.getRoomType().equalsIgnoreCase(candidate.getRoomType())) {
                return existing.getRoomType();
            }
        }
        return null;
    }

    private void validateBeforeSave(Booking candidate, String excludeBookingId) {
        if (candidate == null) {
            throw new IllegalArgumentException("Booking cannot be null.");
        }
        String registeredType = findRoomTypeMismatch(candidate, excludeBookingId);
        if (registeredType != null) {
            throw new IllegalArgumentException(
                    "Room " + candidate.getRoomId() + " is already registered as a " + registeredType
                    + " room. Please select " + registeredType + " or use a different Room ID."
            );
        }
        Booking conflict = findConflict(candidate, excludeBookingId);
        if (conflict != null) {
            throw new IllegalArgumentException(
                    "Schedule conflict: Room " + conflict.getRoomId() + " is already booked on "
                    + conflict.getDate() + " from " + conflict.getTime() + " to " + conflict.getEndTime()
                    + " by " + conflict.getUserName() + " (" + conflict.getBookingId() + ")."
            );
        }
    }

    public boolean addBooking(Booking booking) {
        validateBeforeSave(booking, null);
        if (count >= bookings.length) {
            return false;
        }
        bookings[count++] = booking;
        return true;
    }

    public String getFormattedBookings() {
        if (count == 0) {
            return "No bookings found.";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) {
            sb.append(bookings[i].toString()).append("\n\n");
        }
        return sb.toString().trim();
    }

    public Booking searchBooking(String name) {
        if (name == null || name.trim().isEmpty()) {
            return null;
        }
        String target = name.trim();
        for (int i = 0; i < count; i++) {
            if (bookings[i].getUserName().equalsIgnoreCase(target)) {
                return bookings[i];
            }
        }
        return null;
    }

    public Booking searchBookingById(String bookingId) {
        if (bookingId == null || bookingId.trim().isEmpty()) {
            return null;
        }
        String target = bookingId.trim();
        for (int i = 0; i < count; i++) {
            if (bookings[i].getBookingId().equalsIgnoreCase(target)) {
                return bookings[i];
            }
        }
        return null;
    }

    public List<Booking> searchBookings(String query) {
        List<Booking> result = new ArrayList<>();
        String q = query == null ? "" : query.trim().toLowerCase(Locale.ENGLISH);
        for (int i = 0; i < count; i++) {
            Booking b = bookings[i];
            if (q.isEmpty()
                    || b.getBookingId().toLowerCase(Locale.ENGLISH).contains(q)
                    || b.getUserName().toLowerCase(Locale.ENGLISH).contains(q)
                    || b.getUserPhone().toLowerCase(Locale.ENGLISH).contains(q)
                    || b.getRoomId().toLowerCase(Locale.ENGLISH).contains(q)
                    || b.getRoomType().toLowerCase(Locale.ENGLISH).contains(q)
                    || b.getDate().toLowerCase(Locale.ENGLISH).contains(q)) {
                result.add(b);
            }
        }
        return result;
    }

    public boolean deleteBooking(String name) {
        if (name == null || name.trim().isEmpty()) {
            return false;
        }
        String target = name.trim();
        for (int i = 0; i < count; i++) {
            if (bookings[i].getUserName().equalsIgnoreCase(target)) {
                removeAt(i);
                return true;
            }
        }
        return false;
    }

    public boolean deleteBookingById(String bookingId) {
        if (bookingId == null || bookingId.trim().isEmpty()) {
            return false;
        }
        String target = bookingId.trim();
        for (int i = 0; i < count; i++) {
            if (bookings[i].getBookingId().equalsIgnoreCase(target)) {
                removeAt(i);
                return true;
            }
        }
        return false;
    }

    private void removeAt(int index) {
        for (int j = index; j < count - 1; j++) {
            bookings[j] = bookings[j + 1];
        }
        bookings[--count] = null;
    }

    public boolean updateBooking(String name, Booking newBooking) {
        if (name == null || name.trim().isEmpty() || newBooking == null) {
            return false;
        }
        String target = name.trim();
        for (int i = 0; i < count; i++) {
            if (bookings[i].getUserName().equalsIgnoreCase(target)) {
                String existingId = bookings[i].getBookingId();
                Booking updated = newBooking.withBookingId(existingId);
                validateBeforeSave(updated, existingId);
                bookings[i] = updated;
                return true;
            }
        }
        return false;
    }

    public boolean updateBookingById(String bookingId, Booking newBooking) {
        if (bookingId == null || bookingId.trim().isEmpty() || newBooking == null) {
            return false;
        }
        String target = bookingId.trim();
        for (int i = 0; i < count; i++) {
            if (bookings[i].getBookingId().equalsIgnoreCase(target)) {
                String existingId = bookings[i].getBookingId();
                Booking updated = newBooking.withBookingId(existingId);
                validateBeforeSave(updated, existingId);
                bookings[i] = updated;
                return true;
            }
        }
        return false;
    }

    public List<Booking> getAllBookings() {
        List<Booking> list = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            list.add(bookings[i]);
        }
        return list;
    }

    public int getCount() {
        return count;
    }

    public int getCapacity() {
        return bookings.length;
    }

    public int getDistinctRoomCount() {
        List<String> rooms = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            String rid = bookings[i].getRoomId().toUpperCase(Locale.ENGLISH);
            if (!rooms.contains(rid)) {
                rooms.add(rid);
            }
        }
        return rooms.size();
    }

    public double getTotalRevenue() {
        double total = 0;
        for (int i = 0; i < count; i++) {
            total += bookings[i].getTotalCost();
        }
        return total;
    }
}
