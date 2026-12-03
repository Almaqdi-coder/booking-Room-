import java.util.regex.Pattern;

/**
 * Represents a customer/guest making a meeting room booking.
 */
public class User {

    private static final Pattern NAME_PATTERN = Pattern.compile("^[\\p{L}\\p{M}\\p{N} .'-]{2,60}$");
    private static final Pattern HAS_LETTER = Pattern.compile(".*\\p{L}.*");
    private static final Pattern PHONE_CHARS = Pattern.compile("^[0-9+\\-() ]+$");

    private final String name;
    private final String phone;

    public User(String name, String phone) {
        this.name = validateName(name);
        this.phone = validatePhone(phone);
    }

    public static String validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Guest name is required.");
        }
        String trimmed = name.trim().replaceAll("\\s+", " ");
        if (trimmed.length() < 2 || trimmed.length() > 60) {
            throw new IllegalArgumentException("Guest name must be between 2 and 60 characters.");
        }
        if (!NAME_PATTERN.matcher(trimmed).matches() || !HAS_LETTER.matcher(trimmed).matches()) {
            throw new IllegalArgumentException("Guest name must contain letters and only valid characters (letters, spaces, ., ', -).");
        }
        return trimmed;
    }

    public static String validatePhone(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            throw new IllegalArgumentException("Phone number is required.");
        }
        String trimmed = phone.trim().replaceAll("\\s+", " ");
        if (!PHONE_CHARS.matcher(trimmed).matches()) {
            throw new IllegalArgumentException("Phone number may only contain digits, spaces, +, -, and parentheses.");
        }
        String digitsOnly = trimmed.replaceAll("[^0-9]", "");
        if (digitsOnly.length() < 7 || digitsOnly.length() > 15) {
            throw new IllegalArgumentException("Phone number must contain between 7 and 15 digits.");
        }
        return trimmed;
    }

    public String getName() {
        return name;
    }

    public String getPhone() {
        return phone;
    }

    @Override
    public String toString() {
        return "Name: " + name + "\nPhone: " + phone;
    }
}
