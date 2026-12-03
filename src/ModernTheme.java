import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

/**
 * Shared modern design system and custom-painted Swing components.
 */
public final class ModernTheme {

    public static final Color BG_APP = new Color(244, 246, 250);
    public static final Color BG_SURFACE = Color.WHITE;
    public static final Color BG_SUBTLE = new Color(248, 250, 252);
    public static final Color BG_HEADER = new Color(15, 23, 42);
    public static final Color BG_HEADER_CARD = new Color(30, 41, 59);

    public static final Color BORDER_SUBTLE = new Color(226, 232, 240);
    public static final Color BORDER_STRONG = new Color(203, 213, 225);

    public static final Color ACCENT = new Color(79, 70, 229);
    public static final Color ACCENT_HOVER = new Color(67, 56, 202);
    public static final Color ACCENT_PRESSED = new Color(55, 48, 163);
    public static final Color ACCENT_LIGHT = new Color(238, 242, 255);

    public static final Color SUCCESS = new Color(5, 150, 105);
    public static final Color SUCCESS_BG = new Color(236, 253, 245);
    public static final Color WARNING = new Color(180, 83, 9);
    public static final Color WARNING_BG = new Color(255, 251, 235);
    public static final Color DANGER = new Color(220, 38, 38);
    public static final Color DANGER_HOVER = new Color(185, 28, 28);
    public static final Color DANGER_BG = new Color(254, 242, 242);

    public static final Color TEXT_PRIMARY = new Color(15, 23, 42);
    public static final Color TEXT_SECONDARY = new Color(71, 85, 105);
    public static final Color TEXT_MUTED = new Color(148, 163, 184);

    private static final String FONT_FAMILY = "Segoe UI";
    public static final Font FONT_TITLE = new Font(FONT_FAMILY, Font.BOLD, 20);
    public static final Font FONT_SUBTITLE = new Font(FONT_FAMILY, Font.PLAIN, 12);
    public static final Font FONT_SECTION = new Font(FONT_FAMILY, Font.BOLD, 14);
    public static final Font FONT_LABEL = new Font(FONT_FAMILY, Font.BOLD, 12);
    public static final Font FONT_INPUT = new Font(FONT_FAMILY, Font.PLAIN, 13);
    public static final Font FONT_BUTTON = new Font(FONT_FAMILY, Font.BOLD, 13);
    public static final Font FONT_SMALL = new Font(FONT_FAMILY, Font.PLAIN, 11);
    public static final Font FONT_KPI_VAL = new Font(FONT_FAMILY, Font.BOLD, 16);
    public static final Font FONT_MONO = new Font("Consolas", Font.PLAIN, 12);

    private ModernTheme() {
    }

    public enum ButtonVariant {
        PRIMARY, SECONDARY, DANGER, GHOST
    }

    /**
     * Rounded card panel with clean 1px border.
     */
    public static class RoundedPanel extends JPanel {
        private final int radius;
        private Color fillColor;
        private Color borderColor;

        public RoundedPanel(int radius, Color fillColor, Color borderColor) {
            this.radius = radius;
            this.fillColor = fillColor;
            this.borderColor = borderColor;
            setOpaque(false);
        }

        public void setFillColor(Color fillColor) {
            this.fillColor = fillColor;
            repaint();
        }

        public void setBorderColor(Color borderColor) {
            this.borderColor = borderColor;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            Shape shape = new RoundRectangle2D.Float(0.5f, 0.5f, w - 1f, h - 1f, radius, radius);
            g2.setColor(fillColor);
            g2.fill(shape);
            if (borderColor != null) {
                g2.setColor(borderColor);
                g2.setStroke(new BasicStroke(1f));
                g2.draw(shape);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Modern flat rounded button with hover and disabled states.
     */
    public static class ModernButton extends JButton {
        private final ButtonVariant variant;
        private boolean hovered = false;
        private boolean pressed = false;

        public ModernButton(String text, ButtonVariant variant) {
            super(text);
            this.variant = variant;
            setFont(FONT_BUTTON);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(9, 16, 9, 16));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    pressed = false;
                    repaint();
                }

                @Override
                public void mousePressed(MouseEvent e) {
                    pressed = true;
                    repaint();
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    pressed = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Color bg;
            Color fg;
            Color border = null;

            switch (variant) {
                case PRIMARY:
                    bg = !isEnabled() ? new Color(165, 180, 252)
                            : pressed ? ACCENT_PRESSED
                            : hovered ? ACCENT_HOVER : ACCENT;
                    fg = Color.WHITE;
                    break;
                case DANGER:
                    bg = !isEnabled() ? new Color(252, 165, 165)
                            : pressed ? DANGER_HOVER
                            : hovered ? DANGER_HOVER : DANGER;
                    fg = Color.WHITE;
                    break;
                case SECONDARY:
                    bg = pressed ? new Color(226, 232, 240)
                            : hovered ? new Color(241, 245, 249) : BG_SURFACE;
                    fg = isEnabled() ? TEXT_PRIMARY : TEXT_MUTED;
                    border = BORDER_STRONG;
                    break;
                case GHOST:
                default:
                    bg = pressed ? new Color(226, 232, 240)
                            : hovered ? new Color(241, 245, 249) : new Color(0, 0, 0, 0);
                    fg = isEnabled() ? TEXT_SECONDARY : TEXT_MUTED;
                    break;
            }

            int w = getWidth();
            int h = getHeight();
            Shape shape = new RoundRectangle2D.Float(0.5f, 0.5f, w - 1f, h - 1f, 10, 10);
            g2.setColor(bg);
            g2.fill(shape);

            if (border != null) {
                g2.setColor(border);
                g2.setStroke(new BasicStroke(1f));
                g2.draw(shape);
            }

            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            int textX = (w - fm.stringWidth(getText())) / 2;
            int textY = (h - fm.getHeight()) / 2 + fm.getAscent();
            g2.setColor(fg);
            g2.drawString(getText(), textX, textY);

            g2.dispose();
        }
    }

    /**
     * Rounded text field with placeholder and focus/error ring.
     */
    public static class ModernTextField extends JTextField {
        private final String placeholder;
        private boolean focused = false;
        private boolean errorState = false;

        public ModernTextField(String placeholder) {
            this.placeholder = placeholder;
            setFont(FONT_INPUT);
            setForeground(TEXT_PRIMARY);
            setCaretColor(ACCENT);
            setOpaque(false);
            setBorder(new EmptyBorder(8, 12, 8, 12));

            addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent e) {
                    focused = true;
                    repaint();
                }

                @Override
                public void focusLost(FocusEvent e) {
                    focused = false;
                    repaint();
                }
            });
        }

        public void setErrorState(boolean errorState) {
            this.errorState = errorState;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            Shape shape = new RoundRectangle2D.Float(1f, 1f, w - 2f, h - 2f, 10, 10);
            g2.setColor(isEnabled() ? BG_SURFACE : BG_SUBTLE);
            g2.fill(shape);
            g2.dispose();

            super.paintComponent(g);

            if (getText().isEmpty() && placeholder != null && !placeholder.isEmpty()) {
                Graphics2D gp = (Graphics2D) g.create();
                gp.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                gp.setFont(FONT_INPUT);
                gp.setColor(TEXT_MUTED);
                FontMetrics fm = gp.getFontMetrics();
                int y = (h - fm.getHeight()) / 2 + fm.getAscent();
                gp.drawString(placeholder, 12, y);
                gp.dispose();
            }
        }

        @Override
        protected void paintBorder(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            Shape shape = new RoundRectangle2D.Float(1f, 1f, w - 2f, h - 2f, 10, 10);
            if (errorState) {
                g2.setColor(DANGER);
                g2.setStroke(new BasicStroke(1.5f));
            } else if (focused) {
                g2.setColor(ACCENT);
                g2.setStroke(new BasicStroke(1.6f));
            } else {
                g2.setColor(BORDER_STRONG);
                g2.setStroke(new BasicStroke(1f));
            }
            g2.draw(shape);
            g2.dispose();
        }
    }

    /**
     * Interactive room tier card behaving like a radio button inside a ButtonGroup.
     */
    public static class RoomOptionCard extends JToggleButton {
        private final String roomTitle;
        private final String capacityLabel;
        private final String rateLabel;
        private boolean hovered = false;

        public RoomOptionCard(String roomTitle, String capacityLabel, String rateLabel) {
            this.roomTitle = roomTitle;
            this.capacityLabel = capacityLabel;
            this.rateLabel = rateLabel;
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(112, 76));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            boolean selected = isSelected();

            Shape card = new RoundRectangle2D.Float(1f, 1f, w - 2f, h - 2f, 12, 12);
            if (selected) {
                g2.setColor(ACCENT_LIGHT);
            } else if (hovered) {
                g2.setColor(BG_SUBTLE);
            } else {
                g2.setColor(BG_SURFACE);
            }
            g2.fill(card);

            g2.setColor(selected ? ACCENT : (hovered ? BORDER_STRONG : BORDER_SUBTLE));
            g2.setStroke(new BasicStroke(selected ? 1.8f : 1f));
            g2.draw(card);

            // Selection radio indicator dot at top-right
            int dotSize = 12;
            int dotX = w - dotSize - 10;
            int dotY = 10;
            g2.setColor(selected ? ACCENT : BORDER_STRONG);
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawOval(dotX, dotY, dotSize, dotSize);
            if (selected) {
                g2.fillOval(dotX + 3, dotY + 3, dotSize - 6, dotSize - 6);
            }

            // Title
            g2.setFont(new Font(FONT_FAMILY, Font.BOLD, 13));
            g2.setColor(selected ? ACCENT_PRESSED : TEXT_PRIMARY);
            g2.drawString(roomTitle, 11, 24);

            // Capacity
            g2.setFont(FONT_SMALL);
            g2.setColor(TEXT_SECONDARY);
            g2.drawString(capacityLabel, 11, 42);

            // Price pill
            g2.setFont(new Font(FONT_FAMILY, Font.BOLD, 12));
            g2.setColor(selected ? ACCENT : SUCCESS);
            g2.drawString(rateLabel, 11, 61);

            g2.dispose();
        }
    }

    public static void styleComboBox(JComboBox<String> combo) {
        combo.setFont(FONT_INPUT);
        combo.setBackground(BG_SURFACE);
        combo.setForeground(TEXT_PRIMARY);
        combo.setFocusable(true);
        combo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_STRONG, 1, true),
                new EmptyBorder(3, 6, 3, 6)
        ));
    }

    public static JLabel createFieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_LABEL);
        label.setForeground(TEXT_SECONDARY);
        return label;
    }

    public static void styleTable(JTable table, JScrollPane scrollPane) {
        table.setFont(FONT_INPUT);
        table.setForeground(TEXT_PRIMARY);
        table.setRowHeight(38);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(new Color(241, 245, 249));
        table.setSelectionBackground(ACCENT_LIGHT);
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font(FONT_FAMILY, Font.BOLD, 12));
        header.setBackground(BG_SUBTLE);
        header.setForeground(TEXT_SECONDARY);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 36));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_SUBTLE));
        header.setReorderingAllowed(false);

        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable tbl, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(tbl, value, isSelected, false, row, column);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? BG_SURFACE : new Color(250, 251, 253));
                }
                return c;
            }
        };
        table.setDefaultRenderer(Object.class, cellRenderer);

        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_SUBTLE, 1, true));
        scrollPane.getViewport().setBackground(BG_SURFACE);
    }

    /**
     * Pill badge renderer for the Room Type column ("Small", "Medium", "Large").
     */
    public static class RoomTypeBadgeRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            String type = value == null ? "" : value.toString();
            JPanel wrapper = new JPanel(new GridBagLayout());
            wrapper.setOpaque(true);
            wrapper.setBackground(isSelected
                    ? ACCENT_LIGHT
                    : (row % 2 == 0 ? BG_SURFACE : new Color(250, 251, 253)));

            Color pillBg;
            Color pillFg;
            if ("Large".equalsIgnoreCase(type)) {
                pillBg = new Color(238, 242, 255);
                pillFg = ACCENT;
            } else if ("Medium".equalsIgnoreCase(type)) {
                pillBg = WARNING_BG;
                pillFg = WARNING;
            } else {
                pillBg = SUCCESS_BG;
                pillFg = SUCCESS;
            }

            JLabel badge = new JLabel(type) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(pillBg);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            badge.setFont(new Font(FONT_FAMILY, Font.BOLD, 11));
            badge.setForeground(pillFg);
            badge.setBorder(new EmptyBorder(3, 10, 3, 10));
            wrapper.add(badge);
            return wrapper;
        }
    }
}
