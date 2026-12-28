package Cms;

import java.awt.*;
import java.net.URL;
import javax.swing.*;

public class Brand {

    // ===== BEDDEL MAGACA HALKAN =====
  public static final String NAME = "USTADIK COLLEGE";
public static final String TAGLINE = "MANAGEMENT SYSTEM";
    // ================================

    public static JComponent logo(int size) {
        // Haddii faylka logo.png uu ku jiro folder-ka Cms, isagaa la isticmaalayaa
        URL url = Brand.class.getResource("/Cms/logo.png");
        if (url != null) {
            Image img = new ImageIcon(url).getImage()
                .getScaledInstance(size, size, Image.SCALE_SMOOTH);
            JLabel l = new JLabel(new ImageIcon(img));
            fix(l, size);
            return l;
        }

        // Haddii kale, logo-ga waa la sawirayaa
        JComponent c = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                int s = Math.min(getWidth(), getHeight());
                Color blue = new Color(37, 99, 235);

                g2.setPaint(new GradientPaint(0, 0, new Color(59, 130, 246),
                        s, s, new Color(29, 78, 216)));
                g2.fillRoundRect(0, 0, s, s, s / 3, s / 3);

                g2.setColor(Color.WHITE);
                // Koofiyadda dusheeda
                g2.fillPolygon(
                    new int[]{s * 50 / 100, s * 88 / 100, s * 50 / 100, s * 12 / 100},
                    new int[]{s * 20 / 100, s * 40 / 100, s * 60 / 100, s * 40 / 100}, 4);
                // Koofiyadda salkeeda
                g2.fillPolygon(
                    new int[]{s * 27 / 100, s * 50 / 100, s * 73 / 100, s * 73 / 100, s * 50 / 100, s * 27 / 100},
                    new int[]{s * 52 / 100, s * 64 / 100, s * 52 / 100, s * 70 / 100, s * 82 / 100, s * 70 / 100}, 6);
                // Xariiq buluug ah oo kala saaraya
                g2.setColor(blue);
                g2.setStroke(new BasicStroke(Math.max(1f, s / 45f)));
                g2.drawLine(s * 27 / 100, s * 52 / 100, s * 50 / 100, s * 64 / 100);
                g2.drawLine(s * 50 / 100, s * 64 / 100, s * 73 / 100, s * 52 / 100);
                // Dabada koofiyadda
                g2.setColor(Color.WHITE);
                g2.drawLine(s * 82 / 100, s * 43 / 100, s * 82 / 100, s * 64 / 100);
                g2.fillOval(s * 78 / 100, s * 62 / 100, s * 8 / 100 + 1, s * 8 / 100 + 1);
                g2.dispose();
            }
        };
        fix(c, size);
        return c;
    }

    private static void fix(JComponent c, int size) {
        Dimension d = new Dimension(size, size);
        c.setPreferredSize(d);
        c.setMinimumSize(d);
        c.setMaximumSize(d);
    }
}