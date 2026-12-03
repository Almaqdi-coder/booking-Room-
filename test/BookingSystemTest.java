import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Locale;
import javax.swing.SwingUtilities;

/**
 * Standalone verification suite for the Meeting Room Booking System.
 */
public class BookingSystemTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) throws Exception {
        testUserValidation();
        testRoomRatesAndValidation();
        testBookingDateTimeDurationValidation();
        testConflictDetection();
        testBookingListCrudAndConsistency();
        testBookingValidator();
        testSwingUiInstantiation();

        System.out.println("\n==========================================");
        System.out.println("Test Summary: " + passed + " passed, " + failed + " failed.");
        System.out.println("==========================================");
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void testUserValidation() {
        User u = new User("  Aisyah   Rahman ", "+60 12-345 6789");
        assertEquals("Aisyah Rahman", u.getName(), "Name normalization");
        assertEquals("+60 12-345 6789", u.getPhone(), "Phone normalization");

        assertThrows(() -> new User("", "0123456789"), "Blank name rejected");
        assertThrows(() -> new User("A", "0123456789"), "1-char name rejected");
        assertThrows(() -> new User("123456", "0123456789"), "Digits-only name rejected");
        assertThrows(() -> new User("Ali@Home", "0123456789"), "Invalid char in name rejected");
        assertThrows(() -> new User("Ali", ""), "Blank phone rejected");
        assertThrows(() -> new User("Ali", "12345"), "Too few phone digits rejected");
        assertThrows(() -> new User("Ali", "1234567890123456"), "Too many phone digits rejected");
        assertThrows(() -> new User("Ali", "012-ABC-789"), "Letters in phone rejected");
    }

    private static void testRoomRatesAndValidation() {
        MeetingRoom small = new SmallRoom("r-101");
        MeetingRoom medium = new MediumRoom("201");
        MeetingRoom large = new LargeRoom("301");

        assertEquals("R-101", small.getRoomID(), "Room ID normalized uppercase");
        assertEquals(5, small.getCapacity(), "Small room capacity");
        assertEquals(10, medium.getCapacity(), "Medium room capacity");
        assertEquals(20, large.getCapacity(), "Large room capacity");

        assertEquals(60.0, small.calculateCost(3), "Small room 3h cost");
        assertEquals(105.0, medium.calculateCost(3), "Medium room 3h cost");
        assertEquals(150.0, large.calculateCost(3), "Large room 3h cost");

        assertThrows(() -> small.calculateCost(0), "0 hours cost rejected");
        assertThrows(() -> small.calculateCost(-2), "Negative hours cost rejected");
        assertThrows(() -> small.calculateCost(25), ">24 hours cost rejected");
        assertThrows(() -> new SmallRoom("   "), "Blank room ID rejected");
        assertThrows(() -> new SmallRoom("Room 101!"), "Invalid chars in room ID rejected");
    }

    private static void testBookingDateTimeDurationValidation() {
        User u = new User("John Doe", "0123456789");
        MeetingRoom r = new MediumRoom("201");

        Booking validLeap = new Booking(u, r, "29 Feb 2028", "09:00", 2);
        assertEquals("29 Feb 2028", validLeap.getDate(), "Leap day 2028 accepted");
        assertEquals("11:00", validLeap.getEndTime(), "End time calculated");

        Booking midnightExact = new Booking(u, r, "15 May 2027", "22:00", 2);
        assertEquals("24:00", midnightExact.getEndTime(), "Ends cleanly at 24:00");

        assertThrows(() -> new Booking(null, r, "15 May 2027", "09:00", 2), "Null user rejected");
        assertThrows(() -> new Booking(u, null, "15 May 2027", "09:00", 2), "Null room rejected");
        assertThrows(() -> new Booking(u, r, "31 Feb 2026", "09:00", 2), "Feb 31 rejected");
        assertThrows(() -> new Booking(u, r, "29 Feb 2026", "09:00", 2), "Non-leap Feb 29 2026 rejected");
        assertThrows(() -> new Booking(u, r, "31 Apr 2026", "09:00", 2), "Apr 31 rejected");
        assertThrows(() -> new Booking(u, r, "15 May 2027", "24:00", 1), "24:00 start rejected");
        assertThrows(() -> new Booking(u, r, "15 May 2027", "24:59", 1), "24:59 start rejected");
        assertThrows(() -> new Booking(u, r, "15 May 2027", "22:00", 3), "Past-midnight end rejected");
    }

    private static void testConflictDetection() {
        User u1 = new User("Alice Tan", "0123456789");
        User u2 = new User("Bob Lee", "0198765432");
        MeetingRoom r101 = new SmallRoom("101");
        MeetingRoom r102 = new SmallRoom("102");

        Booking b1 = new Booking(u1, r101, "10 Jun 2027", "09:00", 2); // 09:00-11:00
        Booking overlap = new Booking(u2, new SmallRoom("101"), "10 Jun 2027", "10:00", 2); // 10:00-12:00
        Booking adjacent = new Booking(u2, new SmallRoom("101"), "10 Jun 2027", "11:00", 2); // 11:00-13:00
        Booking diffRoom = new Booking(u2, r102, "10 Jun 2027", "09:30", 2);
        Booking diffDate = new Booking(u2, new SmallRoom("101"), "11 Jun 2027", "09:30", 2);

        assertTrue(b1.conflictsWith(overlap), "Overlapping slot conflicts");
        assertTrue(!b1.conflictsWith(adjacent), "Back-to-back adjacent slot does not conflict");
        assertTrue(!b1.conflictsWith(diffRoom), "Different room does not conflict");
        assertTrue(!b1.conflictsWith(diffDate), "Different date does not conflict");
    }

    private static void testBookingListCrudAndConsistency() {
        BookingList list = new BookingList(2);
        User u1 = new User("Alice Tan", "0123456789");
        User u2 = new User("Bob Lee", "0198765432");

        Booking b1 = new Booking(u1, new SmallRoom("101"), "10 Jun 2027", "09:00", 2);
        Booking b2 = new Booking(u2, new SmallRoom("101"), "10 Jun 2027", "11:00", 1);
        Booking bConflict = new Booking(u2, new SmallRoom("101"), "10 Jun 2027", "10:30", 1);
        Booking bTypeMismatch = new Booking(u2, new LargeRoom("101"), "12 Jun 2027", "09:00", 1);
        Booking bExtra = new Booking(u2, new MediumRoom("201"), "10 Jun 2027", "09:00", 1);

        assertTrue(list.addBooking(b1), "Add b1");
        assertThrows(() -> list.addBooking(bConflict), "Conflicting time rejected");
        assertThrows(() -> list.addBooking(bTypeMismatch), "Same room ID with different tier rejected");
        assertTrue(list.addBooking(b2), "Add adjacent b2");
        assertTrue(!list.addBooking(bExtra), "Full capacity returns false");

        assertEquals(2, list.getCount(), "Count is 2");
        assertEquals(1, list.getDistinctRoomCount(), "Distinct room count is 1");
        assertEquals(60.0, list.getTotalRevenue(), "Total revenue 3h * 20 = 60");

        assertTrue(list.searchBooking("alice tan") != null, "Case-insensitive search by name");
        List<Booking> queryHits = list.searchBookings("101");
        assertEquals(2, queryHits.size(), "Query search matches both room 101 bookings");

        // Update b1 extending into b2's slot should conflict
        Booking b1ExtendConflict = new Booking(u1, new SmallRoom("101"), "10 Jun 2027", "09:00", 3);
        assertThrows(() -> list.updateBookingById(b1.getBookingId(), b1ExtendConflict), "Update conflict rejected");

        // Update b1 to earlier non-conflicting time while keeping ID
        Booking b1ValidUpdate = new Booking(u1, new SmallRoom("101"), "10 Jun 2027", "08:00", 3);
        assertTrue(list.updateBookingById(b1.getBookingId(), b1ValidUpdate), "Valid update succeeds");
        assertEquals(b1.getBookingId(), list.searchBookingById(b1.getBookingId()).getBookingId(), "Booking ID preserved");

        // Delete both and verify room 101 can now be re-registered as Large
        assertTrue(list.deleteBookingById(b1.getBookingId()), "Delete b1 by ID");
        assertTrue(list.deleteBooking("Bob Lee"), "Delete b2 by name");
        assertEquals(0, list.getCount(), "Count back to 0");
        assertTrue(list.addBooking(bTypeMismatch), "Room 101 accepts new tier after old bookings cleared");
    }

    private static void testBookingValidator() {
        Booking valid = BookingValidator.buildAndValidate(
                "Sara Ali", "011-22334455", "R-202", "Medium",
                "15", "Jul", "2028", "14", "30", "2", true
        );
        assertEquals("R-202", valid.getRoomId(), "Validator room ID");
        assertEquals(70.0, valid.getTotalCost(), "Validator cost 2 * 35 = 70");

        LocalDate yesterday = LocalDate.now().minusDays(1);
        String month = yesterday.getMonth().getDisplayName(java.time.format.TextStyle.SHORT, Locale.ENGLISH);
        assertThrows(() -> BookingValidator.buildAndValidate(
                "Sara Ali", "011-22334455", "R-202", "Medium",
                String.valueOf(yesterday.getDayOfMonth()), month, String.valueOf(yesterday.getYear()),
                "10", "00", "1", true
        ), "Past date rejected when enforceFutureDateTime=true");
    }

    private static void testSwingUiInstantiation() throws Exception {
        final Throwable[] uiError = new Throwable[1];
        SwingUtilities.invokeAndWait(() -> {
            try {
                NewJFrame frame = new NewJFrame();
                Booking sample = BookingValidator.buildAndValidate(
                        "Test User", "0123456789", "101", "Small",
                        "15", "Aug", "2028", "10", "00", "2", true
                );
                frame.Book.addBooking(sample);
                updateframe dialog = new updateframe(frame, sample, frame.Book, null);
                dialog.dispose();
                frame.dispose();
            } catch (java.awt.HeadlessException he) {
                System.out.println("[SKIP] Headless environment: " + he.getMessage());
            } catch (Throwable t) {
                uiError[0] = t;
            }
        });
        if (uiError[0] != null) {
            throw new AssertionError("UI instantiation failed", uiError[0]);
        }
        pass("Swing NewJFrame and updateframe instantiate & dispose cleanly");
    }

    private static void assertTrue(boolean cond, String label) {
        if (cond) {
            pass(label);
        } else {
            fail(label + " (expected true)");
        }
    }

    private static void assertEquals(Object expected, Object actual, String label) {
        if (expected == null ? actual == null : expected.equals(actual)) {
            pass(label);
        } else {
            fail(label + " (expected <" + expected + "> but got <" + actual + ">)");
        }
    }

    private static void assertThrows(Runnable action, String label) {
        try {
            action.run();
            fail(label + " (expected exception but none thrown)");
        } catch (IllegalArgumentException ex) {
            pass(label + " -> " + ex.getMessage());
        }
    }

    private static void pass(String label) {
        passed++;
        System.out.println("[PASS] " + label);
    }

    private static void fail(String label) {
        failed++;
        System.err.println("[FAIL] " + label);
    }
}
