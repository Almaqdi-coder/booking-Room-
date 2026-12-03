/**
 * Medium meeting room: capacity 10 people, RM 35/hour.
 */
public class MediumRoom extends MeetingRoom {

    public static final int CAPACITY = 10;
    public static final double HOURLY_RATE = 35.0;

    public MediumRoom(String id) {
        super(id, "Medium", CAPACITY);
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
