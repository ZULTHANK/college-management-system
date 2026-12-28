package Cms;

import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.sql.*;
import java.time.LocalDate;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class EnrollmentPanel extends JPanel {

    private final JComboBox<String> cmbStudent = new JComboBox<>();
    private final JComboBox<String> cmbCourse = new JComboBox<>();
    private final JTextField txtDate = new JTextField(LocalDate.now().toString());
    private final JTextField txtSearch = new JTextField(18);

    // Columns 4 iyo 5 (StudentId, CourseId) waa la qarinayaa
    private final DefaultTableModel model = new DefaultTableModel(
        new String[]{"ID", "Student", "Course", "Enrollment Date", "StudentId", "CourseId"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private int selectedId = -1;

    public EnrollmentPanel() {
        setLayout(new BorderLayout(0, 18));
        setBackground(UI.BG);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        UI.styleField(txtDate); UI.styleField(txtSearch);
        UI.styleCombo(cmbStudent); UI.styleCombo(cmbCourse);

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.add(buildDetails());
        body.add(Box.createVerticalStrut(18));
        body.add(buildTable());
        add(body, BorderLayout.CENTER);

        table.removeColumn(table.getColumnModel().getColumn(5));
        table.removeColumn(table.getColumnModel().getColumn(4));

        table.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int r = table.getSelectedRow();
            if (r < 0) return;
            selectedId = Integer.parseInt(model.getValueAt(r, 0).toString());
            selectById(cmbStudent, cell(r, 4));
            selectById(cmbCourse, cell(r, 5));
            txtDate.setText(cell(r, 3));
        });

        addComponentListener(new ComponentAdapter() {
            @Override public void componentShown(ComponentEvent e) { loadCombos(); load(null); }
        });

        loadCombos();
        load(null);
    }

    private String cell(int r, int c) {
        Object v = model.getValueAt(r, c);
        return v == null ? "" : v.toString();
    }

    private void loadCombos() {
        fill(cmbStudent, "SELECT id, full_name FROM students ORDER BY full_name");
        fill(cmbCourse, "SELECT id, course_name FROM courses ORDER BY course_name");
    }

    private void fill(JComboBox<String> box, String sql) {
        Object keep = box.getSelectedItem();
        box.removeAllItems();
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) return;
            ResultSet rs = con.createStatement().executeQuery(sql);
            while (rs.next()) box.addItem(rs.getInt(1) + " - " + rs.getString(2));
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (keep != null) box.setSelectedItem(keep);
    }

    private void selectById(JComboBox<String> box, String id) {
        String prefix = id + " - ";
        for (int i = 0; i < box.getItemCount(); i++) {
            if (box.getItemAt(i).startsWith(prefix)) { box.setSelectedIndex(i); return; }
        }
    }

    private int idOf(JComboBox<String> box) {
        Object o = box.getSelectedItem();
        if (o == null) return -1;
        String s = o.toString();
        try {
            return Integer.parseInt(s.substring(0, s.indexOf(" - ")));
        } catch (Exception e) {
            return -1;
        }
    }

    private JPanel buildDetails() {
        JPanel card = new JPanel(new BorderLayout(0, 16));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(225, 230, 239)),
            new EmptyBorder(18, 20, 18, 20)));

        JLabel heading = new JLabel("Enrollment Details");
        heading.setForeground(UI.TEXT);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 19));

        JPanel fields = new JPanel(new GridLayout(2, 4, 12, 12));
        fields.setOpaque(false);
        addField(fields, "Student *", cmbStudent);
        addField(fields, "Course *", cmbCourse);
        addField(fields, "Enrollment Date (YYYY-MM-DD)", txtDate);
        fields.add(new JLabel());
        fields.add(new JLabel());

        JButton bAdd = small("Enroll Student", UI.BLUE);
        JButton bDel = small("Delete", new Color(205, 55, 55));
        JButton bClr = small("Clear", new Color(105, 120, 140));
        bAdd.addActionListener(e -> addEnrollment());
        bDel.addActionListener(e -> deleteEnrollment());
        bClr.addActionListener(e -> clearForm());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setOpaque(false);
        buttons.add(bAdd); buttons.add(bDel); buttons.add(bClr);

        JPanel center = new JPanel(new BorderLayout(0, 14));
        center.setOpaque(false);
        center.add(fields, BorderLayout.CENTER);
        center.add(buttons, BorderLayout.SOUTH);

        card.add(heading, BorderLayout.NORTH);
        card.add(center, BorderLayout.CENTER);
        return card;
    }

    private void addField(JPanel panel, String text, Component field) {
        JLabel label = new JLabel(text);
        label.setForeground(new Color(95, 108, 130));
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        panel.add(label);
        panel.add(field);
    }

    private JButton small(String text, Color color) {
        JButton b = UI.button(text, color);
        b.setBorder(new EmptyBorder(8, 16, 8, 16));
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        return b;
    }

    private JPanel buildTable() {
        JPanel card = new JPanel(new BorderLayout(0, 14));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(225, 230, 239)),
            new EmptyBorder(18, 20, 18, 20)));

        JLabel heading = new JLabel("Course Enrollments");
        heading.setForeground(UI.TEXT);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 19));

        JButton bSearch = small("Search", UI.BLUE);
        JButton bAll = small("Show All", new Color(105, 120, 140));
        bSearch.addActionListener(e -> load(txtSearch.getText()));
        bAll.addActionListener(e -> { txtSearch.setText(""); load(null); });
        txtSearch.addActionListener(e -> load(txtSearch.getText()));

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchPanel.setOpaque(false);
        searchPanel.add(txtSearch); searchPanel.add(bSearch); searchPanel.add(bAll);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(heading, BorderLayout.WEST);
        top.add(searchPanel, BorderLayout.EAST);

        table.getColumnModel().getColumn(0).setMaxWidth(60);
        card.add(top, BorderLayout.NORTH);
        card.add(UI.styledTable(table), BorderLayout.CENTER);
        return card;
    }

    private void load(String q) {
        model.setRowCount(0);
        boolean filter = q != null && !q.trim().isEmpty();
        String sql = "SELECT e.id, s.full_name, c.course_name, e.enroll_date, e.student_id, e.course_id "
                   + "FROM enrollments e JOIN students s ON e.student_id = s.id "
                   + "JOIN courses c ON e.course_id = c.id";
        if (filter) sql += " WHERE s.full_name LIKE ? OR c.course_name LIKE ?";
        sql += " ORDER BY e.id DESC";

        try (Connection con = DBConnection.getConnection()) {
            if (con == null) { error("Database lama xiri karo!"); return; }
            PreparedStatement ps = con.prepareStatement(sql);
            if (filter) {
                String k = "%" + q.trim() + "%";
                ps.setString(1, k);
                ps.setString(2, k);
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{rs.getInt(1), rs.getString(2), rs.getString(3),
                    rs.getDate(4), rs.getInt(5), rs.getInt(6)});
            }
        } catch (Exception e) {
            e.printStackTrace();
            error("Khalad: " + e.getMessage());
        }
    }

    private void addEnrollment() {
        int sid = idOf(cmbStudent);
        int cid = idOf(cmbCourse);
        if (sid < 0 || cid < 0) {
            error("Marka hore ku dar arday iyo koorso (Students / Courses).");
            return;
        }
        java.sql.Date date;
        try {
            date = java.sql.Date.valueOf(txtDate.getText().trim());
        } catch (IllegalArgumentException ex) {
            error("Taariikhda waa inay noqotaa qaabkan: 2026-12-15");
            return;
        }

        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement chk = con.prepareStatement(
                "SELECT COUNT(*) FROM enrollments WHERE student_id=? AND course_id=?");
            chk.setInt(1, sid);
            chk.setInt(2, cid);
            ResultSet rs = chk.executeQuery();
            if (rs.next() && rs.getInt(1) > 0) {
                error("Ardaygan horey ayaa loogu diiwaangeliyay koorsadan.");
                return;
            }
            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO enrollments (student_id, course_id, enroll_date) VALUES (?,?,?)");
            ps.setInt(1, sid);
            ps.setInt(2, cid);
            ps.setDate(3, date);
            ps.executeUpdate();
            info("Ardayga waa lagu diiwaangeliyay koorsada!");
            clearForm();
            load(null);
        } catch (Exception e) {
            e.printStackTrace();
            error("Khalad: " + e.getMessage());
        }
    }

    private void deleteEnrollment() {
        if (selectedId < 0) { error("Marka hore dooro diiwaan shaxda ka mid ah."); return; }
        int ok = JOptionPane.showConfirmDialog(this,
            "Ma hubtaa inaad tirtirto diiwaankan? Dhibcaha la xiriira sidoo kale waa la tirtirayaa.",
            "Xaqiiji", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (ok != JOptionPane.YES_OPTION) return;
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement("DELETE FROM enrollments WHERE id=?");
            ps.setInt(1, selectedId);
            ps.executeUpdate();
            info("Diiwaanka waa la tirtiray.");
            clearForm();
            load(null);
        } catch (Exception e) {
            e.printStackTrace();
            error("Khalad: " + e.getMessage());
        }
    }

    private void clearForm() {
        selectedId = -1;
        txtDate.setText(LocalDate.now().toString());
        if (cmbStudent.getItemCount() > 0) cmbStudent.setSelectedIndex(0);
        if (cmbCourse.getItemCount() > 0) cmbCourse.setSelectedIndex(0);
        table.clearSelection();
    }

    private void info(String m)  { JOptionPane.showMessageDialog(this, m, "Guul", JOptionPane.INFORMATION_MESSAGE); }
    private void error(String m) { JOptionPane.showMessageDialog(this, m, "Khalad", JOptionPane.ERROR_MESSAGE); }
}