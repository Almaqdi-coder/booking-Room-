import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

/**
 * Modern desktop dashboard for the Meeting Room Booking System.
 */
public class NewJFrame extends javax.swing.JFrame {

    private static final String[] MONTHS = {
        "Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    };

    final BookingList Book = new BookingList(100);

    // Form inputs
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

    // Live preview & feedback
    private ModernTheme.RoundedPanel previewBanner;
    private JLabel previewLabel;
    private JLabel formStatusLabel;

    // Header KPIs
    private JLabel kpiBookingsVal;
    private JLabel kpiRoomsVal;
    private JLabel kpiRevenueVal;

    // Right panel controls
    private ModernTheme.ModernTextField searchField;
    private JComboBox<String> typeFilterBox;
    private DefaultTableModel tableModel;
    private JTable bookingTable;
    private JTextArea outputArea;
    private JLabel tableCountLabel;

    private boolean isResetting = false;

    public NewJFrame() {
        initComponents();
        setLocationRelativeTo(null);
        resetFormToDefaults();
        refreshAllViews(null);
    }

    private void initComponents() {
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setTitle("Meeting Room Booking System");
        setMinimumSize(new Dimension(1120, 740));
        setPreferredSize(new Dimension(1240, 790));

        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(ModernTheme.BG_APP);
        setContentPane(root);

        root.add(buildHeaderBar(), BorderLayout.NORTH);

        JPanel mainBody = new JPanel(new BorderLayout(18, 0));
        mainBody.setBackground(ModernTheme.BG_APP);
        mainBody.setBorder(new EmptyBorder(18, 20, 20, 20));

        JPanel leftColumn = buildFormCard();
        leftColumn.setPreferredSize(new Dimension(420, 0));
        mainBody.add(leftColumn, BorderLayout.WEST);

        JPanel rightColumn = buildDashboardCard();
        mainBody.add(rightColumn, BorderLayout.CENTER);

        root.add(mainBody, BorderLayout.CENTER);
        pack();
    }

    private JPanel buildHeaderBar() {
        JPanel header = new JPanel(new BorderLayout(20, 0));
        header.setBackground(ModernTheme.BG_HEADER);
        header.setBorder(new EmptyBorder(16, 24, 16, 24));

        JPanel titleGroup = new JPanel();
        titleGroup.setOpaque(false);
        titleGroup.setLayout(new BoxLayout(titleGroup, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Meeting Room Booking");
        title.setFont(ModernTheme.FONT_TITLE);
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Reserve meeting spaces, prevent double-bookings & calculate rates in real time");
        subtitle.setFont(ModernTheme.FONT_SUBTITLE);
        subtitle.setForeground(new Color(148, 163, 184));

        titleGroup.add(title);
        titleGroup.add(Box.createVerticalStrut(3));
        titleGroup.add(subtitle);
        header.add(titleGroup, BorderLayout.WEST);

        JPanel kpiStrip = new JPanel(new GridLayout(1, 3, 12, 0));
        kpiStrip.setOpaque(false);

        kpiBookingsVal = new JLabel("0");
        kpiRoomsVal = new JLabel("0");
        kpiRevenueVal = new JLabel("RM 0.00");

        kpiStrip.add(buildKpiPill("Total Bookings", kpiBookingsVal));
        kpiStrip.add(buildKpiPill("Active Rooms", kpiRoomsVal));
        kpiStrip.add(buildKpiPill("Total Revenue", kpiRevenueVal));
        header.add(kpiStrip, BorderLayout.EAST);

        return header;
    }

    private JPanel buildKpiPill(String labelText, JLabel valueLabel) {
        ModernTheme.RoundedPanel pill = new ModernTheme.RoundedPanel(
                12, ModernTheme.BG_HEADER_CARD, new Color(51, 65, 85));
        pill.setLayout(new BoxLayout(pill, BoxLayout.Y_AXIS));
        pill.setBorder(new EmptyBorder(8, 16, 8, 16));
        pill.setPreferredSize(new Dimension(140, 54));

        JLabel lbl = new JLabel(labelText);
        lbl.setFont(ModernTheme.FONT_SMALL);
        lbl.setForeground(new Color(148, 163, 184));

        valueLabel.setFont(ModernTheme.FONT_KPI_VAL);
        valueLabel.setForeground(Color.WHITE);

        pill.add(lbl);
        pill.add(Box.createVerticalStrut(2));
        pill.add(valueLabel);
        return pill;
    }

    private JPanel buildFormCard() {
        ModernTheme.RoundedPanel card = new ModernTheme.RoundedPanel(
                16, ModernTheme.BG_SURFACE, ModernTheme.BORDER_SUBTLE);
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(new EmptyBorder(18, 20, 18, 20));

        JPanel cardHeader = new JPanel(new BorderLayout());
        cardHeader.setOpaque(false);
        JLabel sectionTitle = new JLabel("New Reservation");
        sectionTitle.setFont(ModernTheme.FONT_SECTION);
        sectionTitle.setForeground(ModernTheme.TEXT_PRIMARY);
        JLabel sectionHint = new JLabel("All fields validated automatically");
        sectionHint.setFont(ModernTheme.FONT_SMALL);
        sectionHint.setForeground(ModernTheme.TEXT_MUTED);
        cardHeader.add(sectionTitle, BorderLayout.WEST);
        cardHeader.add(sectionHint, BorderLayout.EAST);
        card.add(cardHeader, BorderLayout.NORTH);

        JPanel fieldsPanel = new JPanel();
        fieldsPanel.setOpaque(false);
        fieldsPanel.setLayout(new BoxLayout(fieldsPanel, BoxLayout.Y_AXIS));

        // Guest Name & Phone
        nameField = new ModernTheme.ModernTextField("e.g. Aisyah Rahman");
        phoneField = new ModernTheme.ModernTextField("e.g. +60 12-345 6789");
        fieldsPanel.add(labeledField("Guest Name", nameField));
        fieldsPanel.add(Box.createVerticalStrut(10));
        fieldsPanel.add(labeledField("Phone Number", phoneField));
        fieldsPanel.add(Box.createVerticalStrut(12));

        // Room Number + Quick Preset Chips
        roomIdField = new ModernTheme.ModernTextField("e.g. R-101 or 101");
        JPanel roomIdRow = new JPanel(new BorderLayout(8, 0));
        roomIdRow.setOpaque(false);
        roomIdRow.add(roomIdField, BorderLayout.CENTER);

        JPanel presetChips = new JPanel(new GridLayout(1, 3, 4, 0));
        presetChips.setOpaque(false);
        presetChips.add(createRoomPresetChip("101", "Small"));
        presetChips.add(createRoomPresetChip("201", "Medium"));
        presetChips.add(createRoomPresetChip("301", "Large"));
        roomIdRow.add(presetChips, BorderLayout.EAST);

        fieldsPanel.add(labeledField("Room Number / ID", roomIdRow));
        fieldsPanel.add(Box.createVerticalStrut(12));

        // Room Capacity Cards
        JLabel capLabel = ModernTheme.createFieldLabel("Room Tier & Capacity");
        capLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        fieldsPanel.add(capLabel);
        fieldsPanel.add(Box.createVerticalStrut(6));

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
        fieldsPanel.add(tierGrid);
        fieldsPanel.add(Box.createVerticalStrut(12));

        // Date selectors (Day / Month / Year)
        JLabel dateLbl = ModernTheme.createFieldLabel("Booking Date");
        dateLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        fieldsPanel.add(dateLbl);
        fieldsPanel.add(Box.createVerticalStrut(6));

        String[] days = new String[31];
        for (int i = 0; i < 31; i++) {
            days[i] = String.valueOf(i + 1);
        }
        dayBox = new JComboBox<>(days);
        monthBox = new JComboBox<>(MONTHS);
        int currentYear = LocalDate.now().getYear();
        String[] years = new String[5];
        for (int i = 0; i < 5; i++) {
            years[i] = String.valueOf(currentYear + i);
        }
        yearBox = new JComboBox<>(years);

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
        fieldsPanel.add(dateRow);
        fieldsPanel.add(Box.createVerticalStrut(12));

        // Start Time & Duration
        JPanel timeDurRow = new JPanel(new GridLayout(1, 2, 10, 0));
        timeDurRow.setOpaque(false);
        timeDurRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        timeDurRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 62));

        String[] hrs = new String[24];
        for (int i = 0; i < 24; i++) {
            hrs[i] = String.format("%02d", i);
        }
        hourBox = new JComboBox<>(hrs);
        minBox = new JComboBox<>(new String[]{"00", "10", "15", "20", "30", "40", "45", "50"});
        ModernTheme.styleComboBox(hourBox);
        ModernTheme.styleComboBox(minBox);

        JPanel timeInputs = new JPanel(new GridLayout(1, 2, 6, 0));
        timeInputs.setOpaque(false);
        timeInputs.add(hourBox);
        timeInputs.add(minBox);
        timeDurRow.add(labeledField("Start Time (24h)", timeInputs));

        hoursField = new ModernTheme.ModernTextField("1");
        hoursField.setHorizontalAlignment(SwingConstants.CENTER);
        ModernTheme.ModernButton minusBtn = new ModernTheme.ModernButton("-", ModernTheme.ButtonVariant.SECONDARY);
        ModernTheme.ModernButton plusBtn = new ModernTheme.ModernButton("+", ModernTheme.ButtonVariant.SECONDARY);
        minusBtn.setBorder(new EmptyBorder(6, 11, 6, 11));
        plusBtn.setBorder(new EmptyBorder(6, 11, 6, 11));
        minusBtn.addActionListener(e -> adjustHours(-1));
        plusBtn.addActionListener(e -> adjustHours(1));

        JPanel durControl = new JPanel(new BorderLayout(4, 0));
        durControl.setOpaque(false);
        durControl.add(minusBtn, BorderLayout.WEST);
        durControl.add(hoursField, BorderLayout.CENTER);
        durControl.add(plusBtn, BorderLayout.EAST);
        timeDurRow.add(labeledField("Duration (Hours)", durControl));

        fieldsPanel.add(timeDurRow);
        fieldsPanel.add(Box.createVerticalStrut(12));

        // Live Preview Banner
        previewBanner = new ModernTheme.RoundedPanel(10, ModernTheme.ACCENT_LIGHT, new Color(199, 210, 254));
        previewBanner.setLayout(new BorderLayout());
        previewBanner.setBorder(new EmptyBorder(10, 12, 10, 12));
        previewBanner.setAlignmentX(Component.LEFT_ALIGNMENT);
        previewBanner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));

        previewLabel = new JLabel("Estimated Total: RM 20.00");
        previewLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        previewLabel.setForeground(ModernTheme.ACCENT_PRESSED);
        previewBanner.add(previewLabel, BorderLayout.CENTER);
        fieldsPanel.add(previewBanner);
        fieldsPanel.add(Box.createVerticalStrut(8));

        // Inline validation / feedback label
        formStatusLabel = new JLabel(" ");
        formStatusLabel.setFont(ModernTheme.FONT_SMALL);
        formStatusLabel.setForeground(ModernTheme.DANGER);
        formStatusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        fieldsPanel.add(formStatusLabel);

        JScrollPane formScroll = new JScrollPane(fieldsPanel);
        formScroll.setBorder(null);
        formScroll.setOpaque(false);
        formScroll.getViewport().setOpaque(false);
        formScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        card.add(formScroll, BorderLayout.CENTER);

        // Action Buttons at bottom
        JPanel btnRow = new JPanel(new GridLayout(1, 2, 10, 0));
        btnRow.setOpaque(false);
        ModernTheme.ModernButton addBtn = new ModernTheme.ModernButton("Add Booking", ModernTheme.ButtonVariant.PRIMARY);
        ModernTheme.ModernButton clearBtn = new ModernTheme.ModernButton("Clear Form", ModernTheme.ButtonVariant.SECONDARY);
        addBtn.addActionListener(e -> handleAddBooking());
        clearBtn.addActionListener(e -> {
            resetFormToDefaults();
            showFormStatus("Form cleared.", false);
        });
        btnRow.add(clearBtn);
        btnRow.add(addBtn);
        card.add(btnRow, BorderLayout.SOUTH);

        attachLivePreviewListeners();
        return card;
    }

    private JButton createRoomPresetChip(String presetId, String tier) {
        ModernTheme.ModernButton chip = new ModernTheme.ModernButton(presetId, ModernTheme.ButtonVariant.SECONDARY);
        chip.setFont(ModernTheme.FONT_SMALL);
        chip.setBorder(new EmptyBorder(4, 8, 4, 8));
        chip.setToolTipText("Room " + presetId + " (" + tier + ")");
        chip.addActionListener(e -> {
            roomIdField.setText(presetId);
            selectRoomTier(tier);
            updateLivePreview();
        });
        return chip;
    }

    private JPanel labeledField(String labelText, JComponent field) {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));

        JLabel label = ModernTheme.createFieldLabel(labelText);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(label);
        panel.add(Box.createVerticalStrut(5));
        panel.add(field);
        return panel;
    }

    private JPanel buildDashboardCard() {
        JPanel container = new JPanel(new BorderLayout(0, 16));
        container.setOpaque(false);

        // Top Table Card
        ModernTheme.RoundedPanel tableCard = new ModernTheme.RoundedPanel(
                16, ModernTheme.BG_SURFACE, ModernTheme.BORDER_SUBTLE);
        tableCard.setLayout(new BorderLayout(0, 12));
        tableCard.setBorder(new EmptyBorder(18, 20, 16, 20));

        // Toolbar
        JPanel toolbar = new JPanel(new BorderLayout(12, 0));
        toolbar.setOpaque(false);

        JPanel searchGroup = new JPanel(new BorderLayout(8, 0));
        searchGroup.setOpaque(false);
        searchField = new ModernTheme.ModernTextField("Search by ID, guest name, phone, room, or date...");
        typeFilterBox = new JComboBox<>(new String[]{"All Types", "Small", "Medium", "Large"});
        ModernTheme.styleComboBox(typeFilterBox);
        typeFilterBox.setPreferredSize(new Dimension(120, 36));
        searchGroup.add(searchField, BorderLayout.CENTER);
        searchGroup.add(typeFilterBox, BorderLayout.EAST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        ModernTheme.ModernButton updateBtn = new ModernTheme.ModernButton("Update", ModernTheme.ButtonVariant.SECONDARY);
        ModernTheme.ModernButton deleteBtn = new ModernTheme.ModernButton("Delete", ModernTheme.ButtonVariant.DANGER);
        ModernTheme.ModernButton showAllBtn = new ModernTheme.ModernButton("Summary", ModernTheme.ButtonVariant.SECONDARY);
        ModernTheme.ModernButton exitBtn = new ModernTheme.ModernButton("Exit", ModernTheme.ButtonVariant.GHOST);

        updateBtn.addActionListener(e -> handleUpdateBooking());
        deleteBtn.addActionListener(e -> handleDeleteBooking());
        showAllBtn.addActionListener(e -> showAllFormattedSummary());
        exitBtn.addActionListener(e -> handleExit());

        actions.add(updateBtn);
        actions.add(deleteBtn);
        actions.add(showAllBtn);
        actions.add(exitBtn);

        toolbar.add(searchGroup, BorderLayout.CENTER);
        toolbar.add(actions, BorderLayout.EAST);
        tableCard.add(toolbar, BorderLayout.NORTH);

        // Table
        String[] columns = {"ID", "Guest Name", "Phone", "Room", "Type", "Date", "Time Slot", "Hours", "Total (RM)"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        bookingTable = new JTable(tableModel);
        bookingTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane tableScroll = new JScrollPane(bookingTable);
        ModernTheme.styleTable(bookingTable, tableScroll);

        bookingTable.getColumnModel().getColumn(0).setPreferredWidth(68);
        bookingTable.getColumnModel().getColumn(1).setPreferredWidth(145);
        bookingTable.getColumnModel().getColumn(2).setPreferredWidth(115);
        bookingTable.getColumnModel().getColumn(3).setPreferredWidth(68);
        bookingTable.getColumnModel().getColumn(4).setPreferredWidth(84);
        bookingTable.getColumnModel().getColumn(4).setCellRenderer(new ModernTheme.RoomTypeBadgeRenderer());
        bookingTable.getColumnModel().getColumn(5).setPreferredWidth(100);
        bookingTable.getColumnModel().getColumn(6).setPreferredWidth(110);
        bookingTable.getColumnModel().getColumn(7).setPreferredWidth(54);
        bookingTable.getColumnModel().getColumn(8).setPreferredWidth(88);

        bookingTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                displaySelectedRowDetails();
            }
        });

        bookingTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && bookingTable.getSelectedRow() >= 0) {
                    handleUpdateBooking();
                }
            }
        });

        tableCard.add(tableScroll, BorderLayout.CENTER);

        tableCountLabel = new JLabel("Showing 0 bookings");
        tableCountLabel.setFont(ModernTheme.FONT_SMALL);
        tableCountLabel.setForeground(ModernTheme.TEXT_MUTED);
        tableCard.add(tableCountLabel, BorderLayout.SOUTH);

        // Bottom Detail / Receipt Card
        ModernTheme.RoundedPanel detailCard = new ModernTheme.RoundedPanel(
                16, ModernTheme.BG_SURFACE, ModernTheme.BORDER_SUBTLE);
        detailCard.setLayout(new BorderLayout(0, 8));
        detailCard.setBorder(new EmptyBorder(14, 18, 14, 18));
        detailCard.setPreferredSize(new Dimension(0, 210));

        JPanel detailHeader = new JPanel(new BorderLayout());
        detailHeader.setOpaque(false);
        JLabel detailTitle = new JLabel("Booking Receipt & Details");
        detailTitle.setFont(ModernTheme.FONT_SECTION);
        detailTitle.setForeground(ModernTheme.TEXT_PRIMARY);
        JLabel detailSub = new JLabel("Select a row to inspect or click Summary for all bookings");
        detailSub.setFont(ModernTheme.FONT_SMALL);
        detailSub.setForeground(ModernTheme.TEXT_MUTED);
        detailHeader.add(detailTitle, BorderLayout.WEST);
        detailHeader.add(detailSub, BorderLayout.EAST);
        detailCard.add(detailHeader, BorderLayout.NORTH);

        outputArea = new JTextArea();
        outputArea.setEditable(false);
        outputArea.setFont(ModernTheme.FONT_MONO);
        outputArea.setForeground(ModernTheme.TEXT_PRIMARY);
        outputArea.setBackground(ModernTheme.BG_SUBTLE);
        outputArea.setBorder(new EmptyBorder(10, 12, 10, 12));
        outputArea.setText("No bookings yet. Use the reservation form on the left to add a booking.");

        JScrollPane detailScroll = new JScrollPane(outputArea);
        detailScroll.setBorder(BorderFactory.createLineBorder(ModernTheme.BORDER_SUBTLE, 1, true));
        detailCard.add(detailScroll, BorderLayout.CENTER);

        container.add(tableCard, BorderLayout.CENTER);
        container.add(detailCard, BorderLayout.SOUTH);

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { refreshTable(); }
            @Override public void removeUpdate(DocumentEvent e) { refreshTable(); }
            @Override public void changedUpdate(DocumentEvent e) { refreshTable(); }
        });
        typeFilterBox.addActionListener(e -> refreshTable());

        return container;
    }

    private void attachLivePreviewListeners() {
        DocumentListener dl = new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { onFormFieldChanged(); }
            @Override public void removeUpdate(DocumentEvent e) { onFormFieldChanged(); }
            @Override public void changedUpdate(DocumentEvent e) { onFormFieldChanged(); }
        };
        nameField.getDocument().addDocumentListener(dl);
        phoneField.getDocument().addDocumentListener(dl);
        roomIdField.getDocument().addDocumentListener(dl);
        hoursField.getDocument().addDocumentListener(dl);

        smallCard.addActionListener(e -> updateLivePreview());
        mediumCard.addActionListener(e -> updateLivePreview());
        largeCard.addActionListener(e -> updateLivePreview());
        dayBox.addActionListener(e -> updateLivePreview());
        monthBox.addActionListener(e -> updateLivePreview());
        yearBox.addActionListener(e -> updateLivePreview());
        hourBox.addActionListener(e -> updateLivePreview());
        minBox.addActionListener(e -> updateLivePreview());
    }

    private void onFormFieldChanged() {
        if (!isResetting) {
            clearFieldErrorHighlights();
            updateLivePreview();
        }
    }

    private void adjustHours(int delta) {
        int current = 1;
        try {
            current = Integer.parseInt(hoursField.getText().trim());
        } catch (NumberFormatException ignored) {
            current = 1;
        }
        int next = Math.max(1, Math.min(24, current + delta));
        hoursField.setText(String.valueOf(next));
        updateLivePreview();
    }

    private void selectRoomTier(String tier) {
        if ("Small".equalsIgnoreCase(tier)) {
            smallCard.setSelected(true);
        } else if ("Medium".equalsIgnoreCase(tier)) {
            mediumCard.setSelected(true);
        } else if ("Large".equalsIgnoreCase(tier)) {
            largeCard.setSelected(true);
        }
    }

    private String getSelectedRoomType() {
        if (smallCard.isSelected()) return "Small";
        if (mediumCard.isSelected()) return "Medium";
        if (largeCard.isSelected()) return "Large";
        return null;
    }

    private void resetFormToDefaults() {
        isResetting = true;
        try {
            nameField.setText("");
            phoneField.setText("");
            roomIdField.setText("");
            hoursField.setText("1");
            smallCard.setSelected(true);

            LocalDate defaultDate = LocalDate.now();
            int nextHour = LocalTime.now().getHour() + 1;
            if (nextHour >= 24) {
                defaultDate = defaultDate.plusDays(1);
                nextHour = 9;
            }
            dayBox.setSelectedItem(String.valueOf(defaultDate.getDayOfMonth()));
            monthBox.setSelectedItem(defaultDate.getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH));
            yearBox.setSelectedItem(String.valueOf(defaultDate.getYear()));
            hourBox.setSelectedItem(String.format("%02d", nextHour));
            minBox.setSelectedItem("00");
            clearFieldErrorHighlights();
        } finally {
            isResetting = false;
        }
        updateLivePreview();
    }

    private void clearFieldErrorHighlights() {
        nameField.setErrorState(false);
        phoneField.setErrorState(false);
        roomIdField.setErrorState(false);
        hoursField.setErrorState(false);
    }

    private void showFormStatus(String message, boolean isError) {
        formStatusLabel.setForeground(isError ? ModernTheme.DANGER : ModernTheme.SUCCESS);
        formStatusLabel.setText(message);
    }

    private void updateLivePreview() {
        if (isResetting) {
            return;
        }
        String roomType = getSelectedRoomType();
        if (roomType == null) {
            setPreviewStyle(ModernTheme.WARNING_BG, new Color(253, 230, 138), ModernTheme.WARNING);
            previewLabel.setText("Select a room tier (Small, Medium, or Large) to calculate cost.");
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

        LocalDate parsedDate;
        LocalTime parsedTime;
        try {
            parsedDate = Booking.parseDate(dateStr);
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
                String mismatch = Book.findRoomTypeMismatch(probe, null);
                if (mismatch != null) {
                    setPreviewStyle(ModernTheme.WARNING_BG, new Color(253, 230, 138), ModernTheme.WARNING);
                    previewLabel.setText("<html>Room " + escapeHtml(tempRoom.getRoomID())
                            + " is already registered as " + escapeHtml(mismatch) + ".</html>");
                    return;
                }
                Booking conflict = Book.findConflict(probe, null);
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
                "<html>Estimated Total: <b>RM %.2f</b> (%d %s × RM %.0f/hr) &bull; %s - %s</html>",
                total, dur, dur == 1 ? "hr" : "hrs", rate, timeStr, endTime
        ));
    }

    private void setPreviewStyle(Color fill, Color border, Color fg) {
        previewBanner.setFillColor(fill);
        previewBanner.setBorderColor(border);
        previewLabel.setForeground(fg);
    }

    private void handleAddBooking() {
        clearFieldErrorHighlights();
        try {
            Booking booking = BookingValidator.buildAndValidate(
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
                    true
            );

            boolean added = Book.addBooking(booking);
            if (!added) {
                showFormStatus("Booking list is full (max " + Book.getCapacity() + " bookings).", true);
                JOptionPane.showMessageDialog(this,
                        "Booking limit reached (" + Book.getCapacity() + " bookings). Delete old bookings first.",
                        "Capacity Full", JOptionPane.WARNING_MESSAGE);
                return;
            }

            resetFormToDefaults();
            refreshAllViews(booking.getBookingId());
            showFormStatus("Added " + booking.getBookingId() + " (" + booking.getRoomId() + ") successfully.", false);
        } catch (IllegalArgumentException ex) {
            highlightErroredField(ex.getMessage());
            showFormStatus("<html>" + escapeHtml(ex.getMessage()) + "</html>", true);
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            showFormStatus("Unexpected error: " + ex.getMessage(), true);
            JOptionPane.showMessageDialog(this, "Unable to add booking: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void highlightErroredField(String msg) {
        if (msg == null) return;
        String lower = msg.toLowerCase(Locale.ENGLISH);
        if (lower.contains("guest name")) nameField.setErrorState(true);
        if (lower.contains("phone")) phoneField.setErrorState(true);
        if (lower.contains("room number") || lower.contains("room ")) roomIdField.setErrorState(true);
        if (lower.contains("duration") || lower.contains("midnight")) hoursField.setErrorState(true);
    }

    private void handleUpdateBooking() {
        Booking target = resolveSelectedOrPromptedBooking("Enter guest name or booking ID to update:");
        if (target == null) {
            return;
        }
        updateframe dialog = new updateframe(this, target, Book, () -> {
            refreshAllViews(target.getBookingId());
            updateLivePreview();
            showFormStatus("Updated " + target.getBookingId() + " successfully.", false);
        });
        dialog.setVisible(true);
    }

    private void handleDeleteBooking() {
        Booking target = resolveSelectedOrPromptedBooking("Enter guest name or booking ID to delete:");
        if (target == null) {
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete booking " + target.getBookingId() + " for " + target.getUserName()
                        + " (Room " + target.getRoomId() + " on " + target.getDate() + ")?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        if (Book.deleteBookingById(target.getBookingId())) {
            refreshAllViews(null);
            updateLivePreview();
            showFormStatus("Deleted " + target.getBookingId() + ".", false);
        } else {
            JOptionPane.showMessageDialog(this, "Booking could not be deleted.", "Not Found", JOptionPane.WARNING_MESSAGE);
        }
    }

    private Booking resolveSelectedOrPromptedBooking(String promptMessage) {
        int selectedRow = bookingTable.getSelectedRow();
        if (selectedRow >= 0) {
            String bookingId = (String) tableModel.getValueAt(selectedRow, 0);
            Booking found = Book.searchBookingById(bookingId);
            if (found != null) {
                return found;
            }
        }
        String input = JOptionPane.showInputDialog(this, promptMessage);
        if (input == null || input.trim().isEmpty()) {
            return null;
        }
        Booking byId = Book.searchBookingById(input.trim());
        if (byId != null) {
            return byId;
        }
        Booking byName = Book.searchBooking(input.trim());
        if (byName == null) {
            JOptionPane.showMessageDialog(this, "No booking found matching \"" + input.trim() + "\".",
                    "Not Found", JOptionPane.INFORMATION_MESSAGE);
        }
        return byName;
    }

    private void showAllFormattedSummary() {
        bookingTable.clearSelection();
        outputArea.setText(Book.getFormattedBookings());
        outputArea.setCaretPosition(0);
    }

    private void handleExit() {
        if (Book.getCount() > 0) {
            int choice = JOptionPane.showConfirmDialog(
                    this,
                    "You have " + Book.getCount() + " active booking(s) in this session. Exit application?",
                    "Exit Confirmation",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE
            );
            if (choice != JOptionPane.YES_OPTION) {
                return;
            }
        }
        System.exit(0);
    }

    private void refreshAllViews(String selectBookingId) {
        kpiBookingsVal.setText(String.valueOf(Book.getCount()));
        kpiRoomsVal.setText(String.valueOf(Book.getDistinctRoomCount()));
        kpiRevenueVal.setText(String.format("RM %.2f", Book.getTotalRevenue()));
        refreshTable();

        if (selectBookingId != null) {
            for (int r = 0; r < tableModel.getRowCount(); r++) {
                if (selectBookingId.equals(tableModel.getValueAt(r, 0))) {
                    bookingTable.setRowSelectionInterval(r, r);
                    break;
                }
            }
        } else if (Book.getCount() == 0) {
            outputArea.setText("No bookings found. Use the reservation form on the left to add a booking.");
        }
    }

    private void refreshTable() {
        String query = searchField.getText();
        String typeFilter = (String) typeFilterBox.getSelectedItem();

        List<Booking> matches = Book.searchBookings(query);
        tableModel.setRowCount(0);

        int shown = 0;
        for (Booking b : matches) {
            if (typeFilter != null && !"All Types".equals(typeFilter)
                    && !b.getRoomType().equalsIgnoreCase(typeFilter)) {
                continue;
            }
            tableModel.addRow(new Object[]{
                b.getBookingId(),
                b.getUserName(),
                b.getUserPhone(),
                b.getRoomId(),
                b.getRoomType(),
                b.getDate(),
                b.getTime() + " - " + b.getEndTime(),
                b.getDuration() + "h",
                String.format("%.2f", b.getTotalCost())
            });
            shown++;
        }
        tableCountLabel.setText("Showing " + shown + " of " + Book.getCount() + " booking(s)");
    }

    private void displaySelectedRowDetails() {
        int row = bookingTable.getSelectedRow();
        if (row < 0) {
            return;
        }
        String id = (String) tableModel.getValueAt(row, 0);
        Booking b = Book.searchBookingById(id);
        if (b != null) {
            outputArea.setText(b.toString());
            outputArea.setCaretPosition(0);
        }
    }

    private static String escapeHtml(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    public static void main(String args[]) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        EventQueue.invokeLater(() -> new NewJFrame().setVisible(true));
    }
}
