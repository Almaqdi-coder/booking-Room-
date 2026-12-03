import java.util.regex.Pattern;

/**
 * Base class representing a bookable meeting room.
 */
public class MeetingRoom {

    private static final Pattern ROOM_ID_PATTERN = Pattern.compile("^[A-Za-z0-9_-]{1,20}$");

    private final String roomID;
    private final String roomType;
    private final int capacity;

    public MeetingRoom(String roomID, String roomType, int capacity) {
        this.roomID = validateRoomID(roomID);
        if (roomType == null || roomType.trim().isEmpty()) {
            throw new IllegalArgumentException("Room type is required.");
        }
        if (capacity <= 0) {
            throw new IllegalArgumentException("Room capacity must be greater than zero.");
        }
        this.roomType = roomType.trim();
        this.capacity = capacity;
    }

    public static String validateRoomID(String roomID) {
        if (roomID == null || roomID.trim().isEmpty()) {
            throw new IllegalArgumentException("Room number / ID is required.");
        }
        String normalized = roomID.trim().toUpperCase();
        if (!ROOM_ID_PATTERN.matcher(normalized).matches()) {
            throw new IllegalArgumentException("Room number / ID must be 1-20 characters (letters, digits, '-', '_').");
        }
        return normalized;
    }

    public String getRoomID() {
        return roomID;
    }

    public String getRoomType() {
        return roomType;
    }

    public int getCapacity() {
        return capacity;
    }

    public double getHourlyRate() {
        return 20.0;
    }

    public double calculateCost(int hours) {
        if (hours < 1 || hours > 24) {
            throw new IllegalArgumentException("Duration must be between 1 and 24 hours.");
        }
        return hours * getHourlyRate();
    }

    @Override
    public String toString() {
        return "\nRoom ID: " + roomID
                + "\nRoom Type: " + roomType
                + "\nCapacity: " + capacity + " people"
                + "\nRate: RM " + String.format("%.2f", getHourlyRate()) + "/hr";
    }
}
