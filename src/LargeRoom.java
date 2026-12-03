/**
 * Large meeting room: capacity 20 people, RM 50/hour.
 */
public class LargeRoom extends MeetingRoom {

    public static final int CAPACITY = 20;
    public static final double HOURLY_RATE = 50.0;

    public LargeRoom(String id) {
        super(id, "Large", CAPACITY);
    }

    @Override
    public double getHourlyRate() {
        return HOURLY_RATE;
    }

    @Override
    public double calculateCost(int hours) {
        if (hours < 1 || hours > 24) {
            throw new IllegalArgumentException("Duration must be between 1 and 24 hours.");
        }
        return hours * HOURLY_RATE;
    }
}
