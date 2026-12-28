package Cms;

import java.awt.*;
import java.sql.*;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class Dashboard extends JFrame {

    private final Color navy = new Color(24, 39, 75);
    private final Color blue = new Color(54, 105, 201);
    private final Color background = new Color(244, 247, 252);
    private final Color textColor = new Color(48, 58, 75);
    private final Color cardBorder = new Color(225, 230, 239);

    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final ArrayList<JButton> menuButtons = new ArrayList<>();

    private final JLabel lblStudents = new JLabel("0");
    private final JLabel lblTeachers = new JLabel("0");
    private final JLabel lblCourses = new JLabel("0");
    private final JLabel lblEnroll = new JLabel("0");

    private final DefaultTableModel recentModel = new DefaultTableModel(
        new String[]{"Student ID", "Full Name", "Department", "Status"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };

    public Dashboard(String username, String role) {
       setTitle(Brand.NAME + " | College Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 740);
        setMinimumSize(new Dimension(950, 620));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(background);
        root.add(createSidebar(), BorderLayout.WEST);

        content.setBackground(background);
        content.add(createHome(username), "Dashboard");
        content.add(new StudentsPanel(), "Students");
        content.add(new TeachersPanel(), "Teachers");
        content.add(new CoursesPanel(), "Courses");
        content.add(new EnrollmentPanel(), "Enrollment");
        content.add(new FeesPanel(), "Fees");
        content.add(new GradesPanel(), "Grades");
        content.add(new SettingsPanel(username, role), "Settings");
        root.add(content, BorderLayout.CENTER);

        setContentPane(root);
        setActive("Dashboard");
        loadStats();
    }

    // ===== Sidebar =====
    private JPanel createSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(240, 0));
        sidebar.setBackground(navy);
        sidebar.setBorder(BorderFactory.createEmptyBorder(24, 16, 20, 16));

        JPanel brand = new JPanel(new BorderLayout(12, 0));
brand.setOpaque(false);
brand.add(Brand.logo(60), BorderLayout.WEST);

JPanel texts = new JPanel(new GridLayout(2, 1));
texts.setOpaque(false);
JLabel title = new JLabel(Brand.NAME);
title.setForeground(Color.WHITE);
title.setFont(new Font("Segoe UI", Font.BOLD, 22));
JLabel subtitle = new JLabel(Brand.TAGLINE);
subtitle.setForeground(new Color(180, 195, 220));
subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 10));
texts.add(title);
texts.add(subtitle);
brand.add(texts, BorderLayout.CENTER);

sidebar.add(brand, BorderLayout.NORTH);

       String[] items = {"Dashboard", "Students", "Teachers", "Courses", "Enrollment", "Fees", "Grades", "Settings"};
        JPanel menu = new JPanel(new GridLayout(items.length, 1, 0, 10));
        menu.setOpaque(false);
        for (String item : items) {
            JButton b = new JButton(item);
            b.setHorizontalAlignment(SwingConstants.LEFT);
            b.setFont(new Font("Segoe UI", Font.PLAIN, 15));
            b.setForeground(Color.WHITE);
            b.setBackground(navy);
            b.setFocusPainted(false);
            b.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 8));
            b.setOpaque(true);
            b.setPreferredSize(new Dimension(0, 44));
            b.setCursor(new Cursor(Cursor.HAND_CURSOR));
            b.addActionListener(e -> navigate(item));
            menuButtons.add(b);
            menu.add(b);
        }

        JPanel menuWrap = new JPanel(new BorderLayout());
        menuWrap.setOpaque(false);
        menuWrap.setBorder(BorderFactory.createEmptyBorder(35, 0, 0, 0));
        menuWrap.add(menu, BorderLayout.NORTH);
        sidebar.add(menuWrap, BorderLayout.CENTER);

        JButton logout = new JButton("Logout");
        logout.setHorizontalAlignment(SwingConstants.LEFT);
        logout.setFont(new Font("Segoe UI", Font.BOLD, 15));
        logout.setForeground(Color.WHITE);
        logout.setBackground(new Color(220, 38, 38));
        logout.setFocusPainted(false);
        logout.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 8));
        logout.setOpaque(true);
        logout.setPreferredSize(new Dimension(0, 44));
        logout.setCursor(new Cursor(Cursor.HAND_CURSOR));
        logout.addActionListener(e -> { dispose(); new LoginForm().setVisible(true); });
        sidebar.add(logout, BorderLayout.SOUTH);

        return sidebar;
    }

    private void navigate(String name) {
        cards.show(content, name);
        setActive(name);
        if (name.equals("Dashboard")) loadStats();
    }

    private void setActive(String name) {
        for (JButton b : menuButtons) {
            b.setBackground(b.getText().equals(name) ? blue : navy);
        }
    }

    // ===== Bogga Dashboard =====
    private JPanel createHome(String username) {
        JPanel home = new JPanel(new BorderLayout(0, 22));
        home.setBackground(background);
        home.setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 32));

        JLabel heading = new JLabel(Brand.NAME + " Dashboard");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 27));
        heading.setForeground(textColor);
        JLabel welcome = new JLabel("Welcome back, " + username);
        welcome.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        welcome.setForeground(new Color(110, 120, 138));

        JPanel headingGroup = new JPanel(new GridLayout(2, 1, 0, 5));
        headingGroup.setOpaque(false);
        headingGroup.add(heading);
        headingGroup.add(welcome);

        JPanel body = new JPanel(new BorderLayout(0, 22));
        body.setOpaque(false);
        body.add(createStatCards(), BorderLayout.NORTH);
        body.add(createRecentStudents(), BorderLayout.CENTER);

        home.add(headingGroup, BorderLayout.NORTH);
        home.add(body, BorderLayout.CENTER);
        return home;
    }

    private JPanel createStatCards() {
        JPanel row = new JPanel(new GridLayout(1, 4, 18, 0));
        row.setOpaque(false);
        row.add(createStatCard("Total Students", lblStudents, "Registered learners"));
        row.add(createStatCard("Teachers", lblTeachers, "Teaching staff"));
        row.add(createStatCard("Courses", lblCourses, "Active courses"));
        row.add(createStatCard("Enrollments", lblEnroll, "Course registrations"));
        return row;
    }

    private JPanel createStatCard(String title, JLabel number, String note) {
        JPanel card = new JPanel(new GridLayout(3, 1, 0, 5));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(cardBorder),
            BorderFactory.createEmptyBorder(18, 20, 18, 20)));

        JLabel t = new JLabel(title);
        t.setForeground(new Color(105, 115, 132));
        t.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        number.setForeground(navy);
        number.setFont(new Font("Segoe UI", Font.BOLD, 32));

        JLabel n = new JLabel(note);
        n.setForeground(new Color(125, 135, 150));
        n.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        card.add(t);
        card.add(number);
        card.add(n);
        return card;
    }

    private JPanel createRecentStudents() {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(cardBorder),
            BorderFactory.createEmptyBorder(18, 20, 18, 20)));

        JLabel title = new JLabel("Recent Students");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(textColor);

        JTable table = new JTable(recentModel);
        panel.add(title, BorderLayout.NORTH);
        panel.add(UI.styledTable(table), BorderLayout.CENTER);
        return panel;
    }

    private JPanel placeholder(String name) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(background);
        JLabel l = new JLabel(name + " section will be added next.");
        l.setFont(new Font("Segoe UI", Font.BOLD, 20));
        l.setForeground(new Color(110, 120, 138));
        p.add(l);
        return p;
    }

    // ===== Xogta database-ka =====
    private void loadStats() {
        lblStudents.setText(count("students"));
        lblTeachers.setText(count("teachers"));
        lblCourses.setText(count("courses"));
        lblEnroll.setText(count("enrollments"));

        recentModel.setRowCount(0);
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) return;
            ResultSet rs = con.createStatement().executeQuery(
                "SELECT id, full_name, department, status FROM students ORDER BY id DESC LIMIT 8");
            while (rs.next()) {
                recentModel.addRow(new Object[]{
                    String.format("STU-%03d", rs.getInt(1)),
                    rs.getString(2), rs.getString(3), rs.getString(4)});
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private String count(String table) {
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) return "0";
            ResultSet rs = con.createStatement().executeQuery("SELECT COUNT(*) FROM " + table);
            if (rs.next()) return String.valueOf(rs.getInt(1));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "0";
    }
}