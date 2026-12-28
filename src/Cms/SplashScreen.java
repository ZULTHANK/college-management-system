package Cms;

import java.awt.*;
import java.sql.Connection;
import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

public class SplashScreen extends JWindow {

    private final JProgressBar bar = new JProgressBar(0, 100);
    private final JLabel percent = new JLabel("0%", SwingConstants.RIGHT);
    private final JLabel status = new JLabel("Initializing the application...", SwingConstants.CENTER);
    private int progress = 0;

    public SplashScreen() {
        Color navy = new Color(15, 23, 42);
        Color gold = new Color(212, 168, 67);

        JPanel root = new JPanel();
        root.setBackground(navy);
        root.setLayout(new BoxLayout(root, BoxLayout.Y_AXIS));
        root.setBorder(new CompoundBorder(
            new LineBorder(gold, 2),
            new EmptyBorder(35, 50, 30, 50)));

        JComponent logo = Brand.logo(190);
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel tagline = new JLabel("COLLEGE MANAGEMENT SYSTEM", SwingConstants.CENTER);
        tagline.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tagline.setForeground(gold);
        tagline.setAlignmentX(Component.CENTER_ALIGNMENT);

        bar.setBorderPainted(false);
        bar.setForeground(gold);
        bar.setBackground(new Color(51, 65, 85));
        bar.setPreferredSize(new Dimension(260, 8));

        percent.setFont(new Font("Segoe UI", Font.BOLD, 13));
        percent.setForeground(gold);
        percent.setPreferredSize(new Dimension(48, 18));

        // Bar + tirada boqolkiiba
        JPanel barRow = new JPanel(new BorderLayout(12, 0));
        barRow.setOpaque(false);
        barRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
        barRow.setAlignmentX(Component.CENTER_ALIGNMENT);
        JPanel barWrap = new JPanel(new GridBagLayout());
        barWrap.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1;
        barWrap.add(bar, g);
        barRow.add(barWrap, BorderLayout.CENTER);
        barRow.add(percent, BorderLayout.EAST);

        status.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        status.setForeground(new Color(148, 163, 184));
        status.setAlignmentX(Component.CENTER_ALIGNMENT);

        root.add(logo);
        root.add(Box.createVerticalStrut(14));
        root.add(tagline);
        root.add(Box.createVerticalStrut(28));
        root.add(barRow);
        root.add(Box.createVerticalStrut(12));
        root.add(status);

        setContentPane(root);
        setSize(480, 460);
        setLocationRelativeTo(null);
    }

    private void start() {
        setVisible(true);

        Timer timer = new Timer(40, null);
        timer.addActionListener(e -> {
            progress++;
            bar.setValue(progress);
            percent.setText(progress + "%");

            // Hubi database-ka marka la gaaro 50%
            if (progress == 50) {
                Connection con = DBConnection.getConnection();
                if (con != null) {
                    try { con.close(); } catch (Exception ex) { }
                } else {
                    status.setText("Database offline - start MySQL in XAMPP");
                    status.setForeground(new Color(248, 113, 113));
                }
            }

            if (progress >= 100) {
                timer.stop();
                dispose();
                new LoginForm().setVisible(true);
            }
        });
        timer.start();
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) { }
        SwingUtilities.invokeLater(() -> new SplashScreen().start());
    }
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
}