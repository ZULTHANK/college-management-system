package Cms;

import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

public class GradesPanel extends JPanel {

    private final JComboBox<String> cmbEnroll = new JComboBox<>();
    private final JTextField txtMarks = new JTextField();
    private final JLabel lblGrade = new JLabel("-");
    private final JTextField txtSearch = new JTextField(18);

    // Column 5 (EnrollmentId) waa la qarinayaa
    private final DefaultTableModel model = new DefaultTableModel(
        new String[]{"ID", "Student", "Course", "Marks", "Grade", "EnrollmentId"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private int selectedId = -1;

    public GradesPanel() {
        setLayout(new BorderLayout(0, 18));
        setBackground(UI.BG);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        UI.styleField(txtMarks); UI.styleField(txtSearch);
        UI.styleCombo(cmbEnroll);
        lblGrade.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblGrade.setForeground(UI.BLUE);

        txtMarks.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e)  { preview(); }
            public void removeUpdate(DocumentEvent e)  { preview(); }
            public void changedUpdate(DocumentEvent e) { preview(); }
        });

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.add(buildDetails());
        body.add(Box.createVerticalStrut(18));
        body.add(buildTable());
        add(body, BorderLayout.CENTER);

        table.removeColumn(table.getColumnModel().getColumn(5));

        table.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int r = table.getSelectedRow();
            if (r < 0) return;
            selectedId = Integer.parseInt(model.getValueAt(r, 0).toString());
            selectEnrollment(cell(r, 5));
            txtMarks.setText(cell(r, 3));
        });

        addComponentListener(new ComponentAdapter() {
            @Override public void componentShown(ComponentEvent e) { loadEnrollments(); load(null); }
        });

        loadEnrollments();
        load(null);
    }

    private String cell(int r, int c) {
        Object v = model.getValueAt(r, c);
        return v == null ? "" : v.toString();
    }

    // ===== Xisaabinta grade-ka =====
    private static String gradeOf(double m) {
        if (m >= 90) return "A";
        if (m >= 80) return "B";
        if (m >= 70) return "C";
        if (m >= 60) return "D";
        if (m >= 50) return "E";
        return "F";
    }

    private void preview() {
        try {
            double m = Double.parseDouble(txtMarks.getText().trim());
            lblGrade.setText(m < 0 || m > 100 ? "-" : gradeOf(m));
        } catch (NumberFormatException e) {
            lblGrade.setText("-");
        }
    }

    private void loadEnrollments() {
        Object keep = cmbEnroll.getSelectedItem();
        cmbEnroll.removeAllItems();
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) return;
            ResultSet rs = con.createStatement().executeQuery(
                "SELECT e.id, s.full_name, c.course_name FROM enrollments e "
              + "JOIN students s ON e.student_id = s.id "
              + "JOIN courses c ON e.course_id = c.id ORDER BY s.full_name");
            while (rs.next())
                cmbEnroll.addItem(rs.getInt(1) + " - " + rs.getString(2) + " / " + rs.getString(3));
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (keep != null) cmbEnroll.setSelectedItem(keep);
    }

    private void selectEnrollment(String id) {
        String prefix = id + " - ";
        for (int i = 0; i < cmbEnroll.getItemCount(); i++) {
            if (cmbEnroll.getItemAt(i).startsWith(prefix)) { cmbEnroll.setSelectedIndex(i); return; }
        }
    }

    private int enrollmentId() {
        Object o = cmbEnroll.getSelectedItem();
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

        JLabel heading = new JLabel("Grade Details");
        heading.setForeground(UI.TEXT);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 19));

        JPanel fields = new JPanel(new GridLayout(2, 4, 12, 12));
        fields.setOpaque(false);
        addField(fields, "Student / Course *", cmbEnroll);
        addField(fields, "Marks (0 - 100) *", txtMarks);
        addField(fields, "Grade (auto)", lblGrade);
        fields.add(new JLabel());
        fields.add(new JLabel());

        JButton bSave = small("Save Grade", UI.BLUE);
        JButton bDel = small("Delete", new Color(205, 55, 55));
        JButton bClr = small("Clear", new Color(105, 120, 140));
        bSave.addActionListener(e -> saveGrade());
        bDel.addActionListener(e -> deleteGrade());
        bClr.addActionListener(e -> clearForm());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setOpaque(false);
        buttons.add(bSave); buttons.add(bDel); buttons.add(bClr);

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

        JLabel heading = new JLabel("Student Grades");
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
        String sql = "SELECT g.id, s.full_name, c.course_name, g.marks, g.grade, g.enrollment_id "
                   + "FROM grades g JOIN enrollments e ON g.enrollment_id = e.id "
                   + "JOIN students s ON e.student_id = s.id "
                   + "JOIN courses c ON e.course_id = c.id";
        if (filter) sql += " WHERE s.full_name LIKE ? OR c.course_name LIKE ? OR g.grade LIKE ?";
        sql += " ORDER BY g.id DESC";

        try (Connection con = DBConnection.getConnection()) {
            if (con == null) { error("Database lama xiri karo!"); return; }
            PreparedStatement ps = con.prepareStatement(sql);
            if (filter) {
                String k = "%" + q.trim() + "%";
                for (int i = 1; i <= 3; i++) ps.setString(i, k);
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{rs.getInt(1), rs.getString(2), rs.getString(3),
                    rs.getBigDecimal(4), rs.getString(5), rs.getInt(6)});
            }
        } catch (Exception e) {
            e.printStackTrace();
            error("Khalad: " + e.getMessage());
        }
    }

    private void saveGrade() {
        int eid = enrollmentId();
        if (eid < 0) {
            error("Marka hore ardayga koorso ku diiwaangeli (Enrollment).");
            return;
        }
        double marks;
        try {
            marks = Double.parseDouble(txtMarks.getText().trim());
        } catch (NumberFormatException e) {
            error("Marks waa inay noqdaan tiro (tusaale: 85).");
            return;
        }
        if (marks < 0 || marks > 100) {
            error("Marks waa inay u dhexeeyaan 0 iyo 100.");
            return;
        }
        String grade = gradeOf(marks);

        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement chk = con.prepareStatement("SELECT id FROM grades WHERE enrollment_id=?");
            chk.setInt(1, eid);
            ResultSet rs = chk.executeQuery();
            if (rs.next()) {
                PreparedStatement up = con.prepareStatement(
                    "UPDATE grades SET marks=?, grade=? WHERE id=?");
                up.setDouble(1, marks);
                up.setString(2, grade);
                up.setInt(3, rs.getInt(1));
                up.executeUpdate();
                info("Dhibcaha waa la cusboonaysiiyay! Grade: " + grade);
            } else {
                PreparedStatement ins = con.prepareStatement(
                    "INSERT INTO grades (enrollment_id, marks, grade) VALUES (?,?,?)");
                ins.setInt(1, eid);
                ins.setDouble(2, marks);
                ins.setString(3, grade);
                ins.executeUpdate();
                info("Dhibcaha waa la keydiyay! Grade: " + grade);
            }
            clearForm();
            load(null);
        } catch (Exception e) {
            e.printStackTrace();
            error("Khalad: " + e.getMessage());
        }
    }

    private void deleteGrade() {
        if (selectedId < 0) { error("Marka hore dooro natiijo shaxda ka mid ah."); return; }
        int ok = JOptionPane.showConfirmDialog(this, "Ma hubtaa inaad tirtirto natiijadan?",
            "Xaqiiji", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (ok != JOptionPane.YES_OPTION) return;
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement("DELETE FROM grades WHERE id=?");
            ps.setInt(1, selectedId);
            ps.executeUpdate();
            info("Natiijada waa la tirtiray.");
            clearForm();
            load(null);
        } catch (Exception e) {
            e.printStackTrace();
            error("Khalad: " + e.getMessage());
        }
    }

    private void clearForm() {
        selectedId = -1;
        txtMarks.setText("");
        lblGrade.setText("-");
        if (cmbEnroll.getItemCount() > 0) cmbEnroll.setSelectedIndex(0);
        table.clearSelection();
    }

    private void info(String m)  { JOptionPane.showMessageDialog(this, m, "Guul", JOptionPane.INFORMATION_MESSAGE); }
    private void error(String m) { JOptionPane.showMessageDialog(this, m, "Khalad", JOptionPane.ERROR_MESSAGE); }
}