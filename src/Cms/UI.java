package Cms;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;

public class UI {

    public static final Color NAVY   = new Color(15, 23, 42);
    public static final Color BLUE   = new Color(37, 99, 235);
    public static final Color GREEN  = new Color(22, 163, 74);
    public static final Color RED    = new Color(220, 38, 38);
    public static final Color ORANGE = new Color(217, 119, 6);
    public static final Color PURPLE = new Color(147, 51, 234);
    public static final Color GRAY   = new Color(100, 116, 139);
    public static final Color BG     = new Color(241, 245, 249);
    public static final Color BORDER = new Color(226, 232, 240);
    public static final Color TEXT   = new Color(15, 23, 42);

    public static Font font(int style, int size) {
        return new Font("Segoe UI", style, size);
    }

    // ===== Kaarka cad ee geesaha leh =====
    public static class Card extends JPanel {
        public Card() {
            setOpaque(false);
            setBorder(new EmptyBorder(20, 24, 20, 24));
        }
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
            g2.setColor(BORDER);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ===== Badhan =====
    public static JButton button(String text, Color bg) {
        JButton b = new JButton(text);
        b.setFont(font(Font.BOLD, 13));
        b.setForeground(Color.WHITE);
        b.setBackground(bg);
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setBorder(new EmptyBorder(10, 22, 10, 22));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { b.setBackground(bg.darker()); }
            public void mouseExited(MouseEvent e)  { b.setBackground(bg); }
        });
        return b;
    }

    // ===== Goobaha qoraalka =====
    public static void styleField(JTextField f) {
        f.setFont(font(Font.PLAIN, 14));
        f.setBorder(new CompoundBorder(
            new LineBorder(new Color(203, 213, 225), 1, true),
            new EmptyBorder(6, 10, 6, 10)));
        f.setPreferredSize(new Dimension(200, 38));
    }

    public static void styleCombo(JComboBox<String> c) {
        c.setFont(font(Font.PLAIN, 14));
        c.setBackground(Color.WHITE);
        c.setPreferredSize(new Dimension(200, 38));
    }

    // ===== Shaxda (JTable) qurxoon =====
    public static JScrollPane styledTable(JTable t) {
        t.setRowHeight(38);
        t.setFont(font(Font.PLAIN, 14));
        t.setShowVerticalLines(false);
        t.setGridColor(BORDER);
        t.setIntercellSpacing(new Dimension(0, 1));
        t.setSelectionBackground(new Color(219, 234, 254));
        t.setSelectionForeground(TEXT);
        t.setFillsViewportHeight(true);

        JTableHeader h = t.getTableHeader();
        h.setPreferredSize(new Dimension(0, 42));
        h.setReorderingAllowed(false);
        h.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tb, Object v,
                    boolean s, boolean f, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(tb, v, s, f, r, c);
                l.setBackground(new Color(248, 250, 252));
                l.setForeground(GRAY);
                l.setFont(font(Font.BOLD, 13));
                l.setHorizontalAlignment(SwingConstants.LEFT);
                l.setBorder(new CompoundBorder(new MatteBorder(0, 0, 1, 0, BORDER),
                    new EmptyBorder(0, 12, 0, 12)));
                return l;
            }
        });

        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tb, Object v,
                    boolean s, boolean f, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(tb, v, s, f, r, c);
                l.setBorder(new EmptyBorder(0, 12, 0, 12));
                l.setFont(font(Font.PLAIN, 14));
                l.setForeground(TEXT);
                if (!s) l.setBackground(r % 2 == 0 ? Color.WHITE : new Color(248, 250, 252));
                if (v != null) {
                    String x = v.toString();
                    if (x.equals("Active") || x.equals("Paid"))      { l.setForeground(GREEN);  l.setFont(font(Font.BOLD, 14)); }
                    if (x.equals("Pending") || x.equals("Partial"))  { l.setForeground(ORANGE); l.setFont(font(Font.BOLD, 14)); }
                    if (x.equals("Inactive") || x.equals("Unpaid"))  { l.setForeground(RED);    l.setFont(font(Font.BOLD, 14)); }
                }
                return l;
            }
        });

        JScrollPane sp = new JScrollPane(t);
        sp.setBorder(new LineBorder(BORDER));
        sp.getViewport().setBackground(Color.WHITE);
        return sp;
    }
}