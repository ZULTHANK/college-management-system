package Cms;

import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class LoginForm extends JFrame {

    private JTextField txtUser;
    private JPasswordField txtPass;

    public LoginForm() {
        setTitle(Brand.NAME + " - Login");
        setSize(820, 480);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(new GridLayout(1, 2));

        // ===== Bidixda (naqshad) =====
        JPanel left = new JPanel(new GridBagLayout());
        left.setBackground(new Color(30, 64, 175));
       JPanel brandBox = new JPanel();
brandBox.setOpaque(false);
brandBox.setLayout(new BoxLayout(brandBox, BoxLayout.Y_AXIS));

JComponent logo = Brand.logo(140);
logo.setAlignmentX(Component.CENTER_ALIGNMENT);

JLabel name = new JLabel(Brand.NAME);
name.setFont(new Font("Segoe UI", Font.BOLD, 36));
name.setForeground(Color.WHITE);
name.setAlignmentX(Component.CENTER_ALIGNMENT);

JLabel tag = new JLabel(Brand.TAGLINE);
tag.setFont(new Font("Segoe UI", Font.PLAIN, 12));
tag.setForeground(new Color(191, 219, 254));
tag.setAlignmentX(Component.CENTER_ALIGNMENT);

brandBox.add(logo);
brandBox.add(Box.createVerticalStrut(18));
brandBox.add(name);
brandBox.add(Box.createVerticalStrut(6));
brandBox.add(tag);
left.add(brandBox);

        // ===== Midigta (foomka) =====
        JPanel right = new JPanel();
        right.setBackground(Color.WHITE);
        right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));
        right.setBorder(new EmptyBorder(60, 50, 40, 50));

        JLabel welcome = new JLabel("Welcome Back");
        welcome.setFont(new Font("Segoe UI", Font.BOLD, 26));
        welcome.setForeground(new Color(30, 41, 59));
        welcome.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sub = new JLabel("Please login to continue");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        sub.setForeground(Color.GRAY);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblUser = makeLabel("Username");
        txtUser = new JTextField();
        styleField(txtUser);

        JLabel lblPass = makeLabel("Password");
        txtPass = new JPasswordField();
        styleField(txtPass);

        JButton btnLogin = new JButton("LOGIN");
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btnLogin.setBackground(new Color(30, 64, 175));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFocusPainted(false);
        btnLogin.setBorderPainted(false);
        btnLogin.setOpaque(true);
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogin.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btnLogin.addActionListener(e -> login());

        right.add(welcome);
        right.add(Box.createVerticalStrut(5));
        right.add(sub);
        right.add(Box.createVerticalStrut(30));
        right.add(lblUser);
        right.add(Box.createVerticalStrut(5));
        right.add(txtUser);
        right.add(Box.createVerticalStrut(15));
        right.add(lblPass);
        right.add(Box.createVerticalStrut(5));
        right.add(txtPass);
        right.add(Box.createVerticalStrut(30));
        right.add(btnLogin);

        add(left);
        add(right);

        // Enter = Login
        getRootPane().setDefaultButton(btnLogin);
    }

    private JLabel makeLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 13));
        l.setForeground(new Color(71, 85, 105));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private void styleField(JTextField f) {
        f.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        f.setAlignmentX(Component.LEFT_ALIGNMENT);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(203, 213, 225)),
            new EmptyBorder(5, 10, 5, 10)));
    }

    private void login() {
        String user = txtUser.getText().trim();
        String pass = new String(txtPass.getPassword());

        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Fadlan buuxi username iyo password!",
                "Digniin", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try (Connection con = DBConnection.getConnection()) {
            if (con == null) {
                JOptionPane.showMessageDialog(this,
                    "Database lama xiri karo! Hubi in MySQL (XAMPP) shidan yahay.",
                    "Khalad", JOptionPane.ERROR_MESSAGE);
                return;
            }
            PreparedStatement ps = con.prepareStatement(
                "SELECT role FROM users WHERE username=? AND password=?");
            ps.setString(1, user);
            ps.setString(2, pass);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                new Dashboard(user, rs.getString("role")).setVisible(true);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this,
                    "Username ama password waa khalad!",
                    "Login Failed", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Khalad: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) { }
        SwingUtilities.invokeLater(() -> new LoginForm().setVisible(true));
    }
}