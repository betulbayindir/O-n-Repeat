
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

// One place for colors, fonts and styled components so every screen looks the same.
public class Theme {

    // colors
    public static final Color BG = new Color(0xF6F5F2);        // page background
    public static final Color CARD = Color.WHITE;
    public static final Color BORDER = new Color(0xE2E0DB);
    public static final Color TEXT = new Color(0x1F2328);
    public static final Color MUTED = new Color(0x6B6F76);
    public static final Color ACCENT = new Color(0x1F6F5C);    // primary actions
    public static final Color ACCENT_HOVER = new Color(0x185A4A);
    public static final Color ACCENT_LIGHT = new Color(0xE3F1EC);
    public static final Color SIDEBAR = new Color(0x1F2328);
    public static final Color SIDEBAR_TEXT = new Color(0xB8BCC2);
    public static final Color SIDEBAR_HOVER = new Color(0x2B3037);
    public static final Color ERROR = new Color(0xB42318);
    public static final Color SUCCESS = new Color(0x067647);

    // fonts
    public static final Font H1 = new Font("SansSerif", Font.BOLD, 24);
    public static final Font H2 = new Font("SansSerif", Font.BOLD, 18);
    public static final Font BODY = new Font("SansSerif", Font.PLAIN, 14);
    public static final Font BOLD = new Font("SansSerif", Font.BOLD, 14);
    public static final Font SMALL = new Font("SansSerif", Font.PLAIN, 12);
    public static final Font CAPTION = new Font("SansSerif", Font.BOLD, 11);

    public static JLabel label(String text, Font font, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font);
        l.setForeground(color);
        return l;
    }

    // page header: big title with a gray subtitle under it
    public static JPanel header(String title, JLabel subtitle) {
        JPanel p = new JPanel(new GridLayout(2, 1));
        p.setOpaque(false);
        p.add(label(title, H1, TEXT));
        p.add(subtitle);
        return p;
    }

    // white panel with a thin border, used to group content
    public static JPanel card(LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setBackground(CARD);
        p.setBorder(new CompoundBorder(new LineBorder(BORDER, 1, true), new EmptyBorder(16, 16, 16, 16)));
        return p;
    }

    public static JButton primary(String text) {
        return new FlatButton(text, ACCENT, ACCENT_HOVER, Color.WHITE, null);
    }

    public static JButton secondary(String text) {
        return new FlatButton(text, CARD, new Color(0xF0EFEC), TEXT, BORDER);
    }

    // text field with padding and gray hint text when empty
    public static JTextField field(String hint) {
        JTextField f = new JTextField() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty() && !isFocusOwner()) {
                    Graphics2D g2 = (Graphics2D) g;
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    g2.setColor(MUTED);
                    g2.setFont(BODY);
                    Insets in = getInsets();
                    g2.drawString(hint, in.left, getHeight() / 2 + g2.getFontMetrics().getAscent() / 2 - 2);
                }
            }
        };
        f.setFont(BODY);
        f.setForeground(TEXT);
        f.setBorder(new CompoundBorder(new LineBorder(BORDER, 1, true), new EmptyBorder(8, 10, 8, 10)));
        f.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) { f.repaint(); }
            public void focusLost(FocusEvent e) { f.repaint(); }
        });
        return f;
    }

    // green text for success, red for errors
    public static void showStatus(JLabel status, String msg, boolean error) {
        status.setForeground(error ? ERROR : SUCCESS);
        status.setText(msg);
    }

    // flat button with rounded corners and a hover color
    static class FlatButton extends JButton {
        private Color bg, hover, border;
        private boolean over = false;

        FlatButton(String text, Color bg, Color hover, Color fg, Color border) {
            super(text);
            this.bg = bg;
            this.hover = hover;
            this.border = border;
            setForeground(fg);
            setFont(BOLD);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setBorder(new EmptyBorder(9, 18, 9, 18));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { over = true; repaint(); }
                public void mouseExited(MouseEvent e) { over = false; repaint(); }
            });
        }

        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color fill = !isEnabled() ? new Color(0xEDECE9) : (over ? hover : bg);
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            if (border != null && isEnabled()) {
                g2.setColor(border);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // sidebar menu item: highlighted with an accent bar when selected
    static class NavButton extends JButton {
        private boolean selected = false;
        private boolean over = false;

        NavButton(String text) {
            super(text);
            setFont(BOLD);
            setForeground(SIDEBAR_TEXT);
            setHorizontalAlignment(SwingConstants.LEFT);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setBorder(new EmptyBorder(12, 24, 12, 16));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
            addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { over = true; repaint(); }
                public void mouseExited(MouseEvent e) { over = false; repaint(); }
            });
        }

        void setSelectedItem(boolean s) {
            selected = s;
            setForeground(s ? Color.WHITE : SIDEBAR_TEXT);
            repaint();
        }

        protected void paintComponent(Graphics g) {
            if (selected || over) {
                g.setColor(SIDEBAR_HOVER);
                g.fillRect(0, 0, getWidth(), getHeight());
            }
            if (selected) {
                g.setColor(new Color(0x4FB39A));
                g.fillRect(0, 0, 4, getHeight());
            }
            super.paintComponent(g);
        }
    }
}
