/**
 * Small meeting room: capacity 5 people, RM 20/hour.
 */
public class SmallRoom extends MeetingRoom {

    public static final int CAPACITY = 5;
    public static final double HOURLY_RATE = 20.0;

    public SmallRoom(String id) {
        super(id, "Small", CAPACITY);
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
