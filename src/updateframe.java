import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.TextStyle;
import java.util.Locale;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * Modal dialog for editing and re-validating an existing meeting room booking.
 */
public class updateframe extends javax.swing.JDialog {

    private static final String[] MONTHS = {
        "Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    };

    private final Booking booking;
    private final BookingList Book;
    private final Runnable onUpdated;

    private ModernTheme.ModernTextField nameField;
    private ModernTheme.ModernTextField phoneField;
    private ModernTheme.ModernTextField roomIdField;
    private ModernTheme.ModernTextField hoursField;
    private JComboBox<String> dayBox;
    private JComboBox<String> monthBox;
    private JComboBox<String> yearBox;
    private JComboBox<String> hourBox;
    private JComboBox<String> minBox;
    private ButtonGroup roomTypeGroup;
    private ModernTheme.RoomOptionCard smallCard;
    private ModernTheme.RoomOptionCard mediumCard;
    private ModernTheme.RoomOptionCard largeCard;

    private ModernTheme.RoundedPanel previewBanner;
    private JLabel previewLabel;
    private JLabel errorLabel;

    public updateframe(Booking booking, BookingList bookList) {
        this(null, booking, bookList, null);
    }

    public updateframe(Frame owner, Booking booking, BookingList bookList, Runnable onUpdated) {
        super(owner, "Update Booking - " + (booking != null ? booking.getBookingId() : ""), true);
        if (booking == null || bookList == null) {
            throw new IllegalArgumentException("Booking and BookingList are required.");
        }
        this.booking = booking;
        this.Book = bookList;
        this.onUpdated = onUpdated;

        initComponents();
        populateFromBooking();
        setLocationRelativeTo(owner);
    }

    private void initComponents() {
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        setResizable(false);
        setMinimumSize(new Dimension(500, 620));

        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(ModernTheme.BG_APP);
        setContentPane(root);

        // Dark header bar
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(ModernTheme.BG_HEADER);
        header.setBorder(new EmptyBorder(14, 20, 14, 20));
        JLabel title = new JLabel("Update Reservation " + booking.getBookingId());
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        title.setForeground(Color.WHITE);
        JLabel sub = new JLabel("Modify guest, room, or schedule (conflicts checked automatically)");
        sub.setFont(ModernTheme.FONT_SMALL);
        sub.setForeground(new Color(148, 163, 184));
        JPanel hText = new JPanel();
        hText.setOpaque(false);
        hText.setLayout(new BoxLayout(hText, BoxLayout.Y_AXIS));
        hText.add(title);
        hText.add(Box.createVerticalStrut(2));
        hText.add(sub);
        header.add(hText, BorderLayout.CENTER);
        root.add(header, BorderLayout.NORTH);

        // Card container
        JPanel bodyWrap = new JPanel(new BorderLayout());
        bodyWrap.setBackground(ModernTheme.BG_APP);
        bodyWrap.setBorder(new EmptyBorder(16, 18, 18, 18));

        ModernTheme.RoundedPanel card = new ModernTheme.RoundedPanel(
                16, ModernTheme.BG_SURFACE, ModernTheme.BORDER_SUBTLE);
        card.setLayout(new BorderLayout(0, 14));
        card.setBorder(new EmptyBorder(18, 20, 18, 20));

        JPanel fields = new JPanel();
        fields.setOpaque(false);
        fields.setLayout(new BoxLayout(fields, BoxLayout.Y_AXIS));

        // Name & Phone side by side
        nameField = new ModernTheme.ModernTextField("Guest full name");
        phoneField = new ModernTheme.ModernTextField("Phone number");
        JPanel userRow = new JPanel(new GridLayout(1, 2, 12, 0));
        userRow.setOpaque(false);
        userRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        userRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        userRow.add(labeledField("Guest Name", nameField));
        userRow.add(labeledField("Phone Number", phoneField));
        fields.add(userRow);
        fields.add(Box.createVerticalStrut(12));

        // Room ID & Duration side by side
        roomIdField = new ModernTheme.ModernTextField("e.g. 101");
        hoursField = new ModernTheme.ModernTextField("1");
        hoursField.setHorizontalAlignment(SwingConstants.CENTER);
        ModernTheme.ModernButton minusBtn = new ModernTheme.ModernButton("-", ModernTheme.ButtonVariant.SECONDARY);
        ModernTheme.ModernButton plusBtn = new ModernTheme.ModernButton("+", ModernTheme.ButtonVariant.SECONDARY);
        minusBtn.setBorder(new EmptyBorder(6, 10, 6, 10));
        plusBtn.setBorder(new EmptyBorder(6, 10, 6, 10));
        minusBtn.addActionListener(e -> adjustHours(-1));
        plusBtn.addActionListener(e -> adjustHours(1));

        JPanel durControl = new JPanel(new BorderLayout(4, 0));
        durControl.setOpaque(false);
        durControl.add(minusBtn, BorderLayout.WEST);
        durControl.add(hoursField, BorderLayout.CENTER);
        durControl.add(plusBtn, BorderLayout.EAST);

        JPanel roomDurRow = new JPanel(new GridLayout(1, 2, 12, 0));
        roomDurRow.setOpaque(false);
        roomDurRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        roomDurRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        roomDurRow.add(labeledField("Room Number / ID", roomIdField));
        roomDurRow.add(labeledField("Duration (Hours)", durControl));
        fields.add(roomDurRow);
        fields.add(Box.createVerticalStrut(12));

        // Room tier cards with proper ButtonGroup
        JLabel capLbl = ModernTheme.createFieldLabel("Room Tier & Capacity");
        capLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        fields.add(capLbl);
        fields.add(Box.createVerticalStrut(6));

        JPanel tierGrid = new JPanel(new GridLayout(1, 3, 8, 0));
        tierGrid.setOpaque(false);
        tierGrid.setAlignmentX(Component.LEFT_ALIGNMENT);
        tierGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 78));

        smallCard = new ModernTheme.RoomOptionCard("Small", "Up to 5 ppl", "RM 20/hr");
        mediumCard = new ModernTheme.RoomOptionCard("Medium", "Up to 10 ppl", "RM 35/hr");
        largeCard = new ModernTheme.RoomOptionCard("Large", "Up to 20 ppl", "RM 50/hr");

        roomTypeGroup = new ButtonGroup();
        roomTypeGroup.add(smallCard);
        roomTypeGroup.add(mediumCard);
        roomTypeGroup.add(largeCard);

        tierGrid.add(smallCard);
        tierGrid.add(mediumCard);
        tierGrid.add(largeCard);
        fields.add(tierGrid);
        fields.add(Box.createVerticalStrut(12));

        // Date selectors
        JLabel dateLbl = ModernTheme.createFieldLabel("Booking Date");
        dateLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        fields.add(dateLbl);
        fields.add(Box.createVerticalStrut(6));

        String[] days = new String[31];
        for (int i = 0; i < 31; i++) {
            days[i] = String.valueOf(i + 1);
        }
        dayBox = new JComboBox<>(days);
        monthBox = new JComboBox<>(MONTHS);
        int curYear = LocalDate.now().getYear();
        DefaultComboBoxModel<String> yearModel = new DefaultComboBoxModel<>();
        for (int i = 0; i < 5; i++) {
            yearModel.addElement(String.valueOf(curYear + i));
        }
        yearBox = new JComboBox<>(yearModel);
        ModernTheme.styleComboBox(dayBox);
        ModernTheme.styleComboBox(monthBox);
        ModernTheme.styleComboBox(yearBox);

        JPanel dateRow = new JPanel(new GridLayout(1, 3, 8, 0));
        dateRow.setOpaque(false);
        dateRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        dateRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        dateRow.add(dayBox);
        dateRow.add(monthBox);
        dateRow.add(yearBox);
        fields.add(dateRow);
        fields.add(Box.createVerticalStrut(12));

        // Start Time selectors
        JLabel timeLbl = ModernTheme.createFieldLabel("Start Time (24h)");
        timeLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        fields.add(timeLbl);
        fields.add(Box.createVerticalStrut(6));

        String[] hrs = new String[24];
        for (int i = 0; i < 24; i++) {
            hrs[i] = String.format("%02d", i);
        }
        hourBox = new JComboBox<>(hrs);
        minBox = new JComboBox<>(new String[]{"00", "10", "15", "20", "30", "40", "45", "50"});
        ModernTheme.styleComboBox(hourBox);
        ModernTheme.styleComboBox(minBox);

        JPanel timeRow = new JPanel(new GridLayout(1, 2, 8, 0));
        timeRow.setOpaque(false);
        timeRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        timeRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        timeRow.add(hourBox);
        timeRow.add(minBox);
        fields.add(timeRow);
        fields.add(Box.createVerticalStrut(14));

        // Live preview banner
        previewBanner = new ModernTheme.RoundedPanel(10, ModernTheme.ACCENT_LIGHT, new Color(199, 210, 254));
        previewBanner.setLayout(new BorderLayout());
        previewBanner.setBorder(new EmptyBorder(10, 12, 10, 12));
        previewBanner.setAlignmentX(Component.LEFT_ALIGNMENT);
        previewBanner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));
        previewLabel = new JLabel(" ");
        previewLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        previewLabel.setForeground(ModernTheme.ACCENT_PRESSED);
        previewBanner.add(previewLabel, BorderLayout.CENTER);
        fields.add(previewBanner);
        fields.add(Box.createVerticalStrut(8));

        errorLabel = new JLabel(" ");
        errorLabel.setFont(ModernTheme.FONT_SMALL);
        errorLabel.setForeground(ModernTheme.DANGER);
        errorLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        fields.add(errorLabel);

        card.add(fields, BorderLayout.CENTER);

        // Footer buttons
        JPanel actions = new JPanel(new GridLayout(1, 2, 10, 0));
        actions.setOpaque(false);
        ModernTheme.ModernButton cancelBtn = new ModernTheme.ModernButton("Cancel", ModernTheme.ButtonVariant.SECONDARY);
        ModernTheme.ModernButton saveBtn = new ModernTheme.ModernButton("Save Changes", ModernTheme.ButtonVariant.PRIMARY);
        cancelBtn.addActionListener(e -> dispose());
        saveBtn.addActionListener(e -> handleSave());
        actions.add(cancelBtn);
        actions.add(saveBtn);
        card.add(actions, BorderLayout.SOUTH);

        bodyWrap.add(card, BorderLayout.CENTER);
        root.add(bodyWrap, BorderLayout.CENTER);

        attachListeners();
        pack();
    }

    private JPanel labeledField(String labelText, JComponent field) {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        JLabel label = ModernTheme.createFieldLabel(labelText);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(label);
        panel.add(Box.createVerticalStrut(5));
        panel.add(field);
        return panel;
    }

    private void populateFromBooking() {
        nameField.setText(booking.getUserName());
        phoneField.setText(booking.getUserPhone());
        roomIdField.setText(booking.getRoomId());
        hoursField.setText(String.valueOf(booking.getDuration()));

        String type = booking.getRoomType();
        if ("Large".equalsIgnoreCase(type)) {
            largeCard.setSelected(true);
        } else if ("Medium".equalsIgnoreCase(type)) {
            mediumCard.setSelected(true);
        } else {
            smallCard.setSelected(true);
        }

        LocalDate d = booking.getLocalDate();
        dayBox.setSelectedItem(String.valueOf(d.getDayOfMonth()));
        monthBox.setSelectedItem(d.getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH));
        String yr = String.valueOf(d.getYear());
        ensureComboContains(yearBox, yr);
        yearBox.setSelectedItem(yr);

        LocalTime t = booking.getStartTime();
        hourBox.setSelectedItem(String.format("%02d", t.getHour()));
        String minStr = String.format("%02d", t.getMinute());
        ensureComboContains(minBox, minStr);
        minBox.setSelectedItem(minStr);

        updatePreview();
    }

    private void ensureComboContains(JComboBox<String> combo, String value) {
        DefaultComboBoxModel<String> model = (DefaultComboBoxModel<String>) combo.getModel();
        if (model.getIndexOf(value) == -1) {
            model.addElement(value);
        }
    }

    private void attachListeners() {
        DocumentListener dl = new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { updatePreview(); }
            @Override public void removeUpdate(DocumentEvent e) { updatePreview(); }
            @Override public void changedUpdate(DocumentEvent e) { updatePreview(); }
        };
        roomIdField.getDocument().addDocumentListener(dl);
        hoursField.getDocument().addDocumentListener(dl);

        smallCard.addActionListener(e -> updatePreview());
        mediumCard.addActionListener(e -> updatePreview());
        largeCard.addActionListener(e -> updatePreview());
        dayBox.addActionListener(e -> updatePreview());
        monthBox.addActionListener(e -> updatePreview());
        yearBox.addActionListener(e -> updatePreview());
        hourBox.addActionListener(e -> updatePreview());
        minBox.addActionListener(e -> updatePreview());
    }

    private void adjustHours(int delta) {
        int current = 1;
        try {
            current = Integer.parseInt(hoursField.getText().trim());
        } catch (NumberFormatException ignored) {
            current = 1;
        }
        hoursField.setText(String.valueOf(Math.max(1, Math.min(24, current + delta))));
        updatePreview();
    }

    private String getSelectedRoomType() {
        if (smallCard.isSelected()) return "Small";
        if (mediumCard.isSelected()) return "Medium";
        if (largeCard.isSelected()) return "Large";
        return null;
    }

    private void updatePreview() {
        String roomType = getSelectedRoomType();
        if (roomType == null) {
            setPreviewStyle(ModernTheme.WARNING_BG, new Color(253, 230, 138), ModernTheme.WARNING);
            previewLabel.setText("Please select a room tier.");
            return;
        }

        int dur;
        try {
            dur = BookingValidator.parseDuration(hoursField.getText());
        } catch (IllegalArgumentException ex) {
            setPreviewStyle(ModernTheme.DANGER_BG, new Color(254, 202, 202), ModernTheme.DANGER);
            previewLabel.setText(ex.getMessage());
            return;
        }

        String dateStr = dayBox.getSelectedItem() + " " + monthBox.getSelectedItem() + " " + yearBox.getSelectedItem();
        String timeStr = hourBox.getSelectedItem() + ":" + minBox.getSelectedItem();
        LocalTime parsedTime;
        try {
            Booking.parseDate(dateStr);
            parsedTime = Booking.parseTime(timeStr);
            Booking.validateDuration(parsedTime, dur);
        } catch (IllegalArgumentException ex) {
            setPreviewStyle(ModernTheme.DANGER_BG, new Color(254, 202, 202), ModernTheme.DANGER);
            previewLabel.setText("<html>" + escapeHtml(ex.getMessage()) + "</html>");
            return;
        }

        double rate = "Large".equals(roomType) ? LargeRoom.HOURLY_RATE
                : "Medium".equals(roomType) ? MediumRoom.HOURLY_RATE : SmallRoom.HOURLY_RATE;
        double total = rate * dur;
        int endMins = parsedTime.getHour() * 60 + parsedTime.getMinute() + dur * 60;
        String endTime = String.format("%02d:%02d", endMins / 60, endMins % 60);

        String rid = roomIdField.getText().trim();
        if (!rid.isEmpty()) {
            try {
                MeetingRoom tempRoom = BookingValidator.createRoom(rid, roomType);
                Booking probe = new Booking(new User("Preview Guest", "0123456789"), tempRoom, dateStr, timeStr, dur);
                String mismatch = Book.findRoomTypeMismatch(probe, booking.getBookingId());
                if (mismatch != null) {
                    setPreviewStyle(ModernTheme.WARNING_BG, new Color(253, 230, 138), ModernTheme.WARNING);
                    previewLabel.setText("<html>Room " + escapeHtml(tempRoom.getRoomID())
                            + " is already registered as " + escapeHtml(mismatch) + ".</html>");
                    return;
                }
                Booking conflict = Book.findConflict(probe, booking.getBookingId());
                if (conflict != null) {
                    setPreviewStyle(ModernTheme.DANGER_BG, new Color(254, 202, 202), ModernTheme.DANGER);
                    previewLabel.setText("<html>Conflict: Room " + escapeHtml(conflict.getRoomId())
                            + " booked " + conflict.getTime() + "-" + conflict.getEndTime()
                            + " by " + escapeHtml(conflict.getUserName()) + ".</html>");
                    return;
                }
            } catch (IllegalArgumentException ex) {
                setPreviewStyle(ModernTheme.WARNING_BG, new Color(253, 230, 138), ModernTheme.WARNING);
                previewLabel.setText("<html>" + escapeHtml(ex.getMessage()) + "</html>");
                return;
            }
        }

        setPreviewStyle(ModernTheme.ACCENT_LIGHT, new Color(199, 210, 254), ModernTheme.ACCENT_PRESSED);
        previewLabel.setText(String.format(
                "<html>Updated Total: <b>RM %.2f</b> (%d %s × RM %.0f/hr) &bull; %s - %s</html>",
                total, dur, dur == 1 ? "hr" : "hrs", rate, timeStr, endTime
        ));
    }

    private void setPreviewStyle(Color fill, Color border, Color fg) {
        previewBanner.setFillColor(fill);
        previewBanner.setBorderColor(border);
        previewLabel.setForeground(fg);
    }

    private void handleSave() {
        nameField.setErrorState(false);
        phoneField.setErrorState(false);
        roomIdField.setErrorState(false);
        hoursField.setErrorState(false);
        errorLabel.setText(" ");

        try {
            String candidateDateStr = dayBox.getSelectedItem() + " " + monthBox.getSelectedItem() + " " + yearBox.getSelectedItem();
            String candidateTimeStr = hourBox.getSelectedItem() + ":" + minBox.getSelectedItem();
            LocalDate candidateDate = Booking.parseDate(candidateDateStr);
            LocalTime candidateTime = Booking.parseTime(candidateTimeStr);
            boolean scheduleChanged = !candidateDate.equals(booking.getLocalDate())
                    || !candidateTime.equals(booking.getStartTime());

            Booking updated = BookingValidator.buildAndValidate(
                    nameField.getText(),
                    phoneField.getText(),
                    roomIdField.getText(),
                    getSelectedRoomType(),
                    (String) dayBox.getSelectedItem(),
                    (String) monthBox.getSelectedItem(),
                    (String) yearBox.getSelectedItem(),
                    (String) hourBox.getSelectedItem(),
                    (String) minBox.getSelectedItem(),
                    hoursField.getText(),
                    scheduleChanged
            );

            boolean saved = Book.updateBookingById(booking.getBookingId(), updated);
            if (!saved) {
                errorLabel.setText("Could not find original booking to update.");
                return;
            }

            if (onUpdated != null) {
                onUpdated.run();
            }
            dispose();
        } catch (IllegalArgumentException ex) {
            String msg = ex.getMessage();
            String lower = msg.toLowerCase(Locale.ENGLISH);
            if (lower.contains("guest name")) nameField.setErrorState(true);
            if (lower.contains("phone")) phoneField.setErrorState(true);
            if (lower.contains("room")) roomIdField.setErrorState(true);
            if (lower.contains("duration") || lower.contains("midnight")) hoursField.setErrorState(true);
            errorLabel.setText("<html>" + escapeHtml(msg) + "</html>");
            JOptionPane.showMessageDialog(this, msg, "Validation Error", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            errorLabel.setText("Error: " + ex.getMessage());
            JOptionPane.showMessageDialog(this, "Unable to update booking: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static String escapeHtml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
