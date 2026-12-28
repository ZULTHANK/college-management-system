package Cms;

import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class CoursesPanel extends JPanel {

    private static final String NONE = "0 - (No teacher)";

    private final JTextField txtCode = new JTextField();
    private final JTextField txtName = new JTextField();
    private final JTextField txtCredit = new JTextField();
    private final JComboBox<String> cmbTeacher = new JComboBox<>();
    private final JComboBox<String> cmbStatus = new JComboBox<>(new String[]{"Active", "Inactive"});
    private final JTextField txtSearch = new JTextField(18);

    // Column 6 = teacher_id (waa la qarinayaa)
    private final DefaultTableModel model = new DefaultTableModel(
        new String[]{"ID", "Course Code", "Course Name", "Credit Hours", "Teacher", "Status", "TeacherId"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private int selectedId = -1;

    public CoursesPanel() {
        setLayout(new BorderLayout(0, 18));
        setBackground(UI.BG);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        UI.styleField(txtCode); UI.styleField(txtName);
        UI.styleField(txtCredit); UI.styleField(txtSearch);
        UI.styleCombo(cmbTeacher); UI.styleCombo(cmbStatus);

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.add(buildDetails());
        body.add(Box.createVerticalStrut(18));
        body.add(buildTable());
        add(body, BorderLayout.CENTER);

        table.removeColumn(table.getColumnModel().getColumn(6)); // qari TeacherId

        table.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int r = table.getSelectedRow();
            if (r < 0) return;
            selectedId = Integer.parseInt(model.getValueAt(r, 0).toString());
            txtCode.setText(cell(r, 1));
            txtName.setText(cell(r, 2));
            txtCredit.setText(cell(r, 3));
            cmbStatus.setSelectedItem(cell(r, 5));
            selectTeacher(cell(r, 6));
        });

        // Marka bogga la furo, dib u cusboonaysii liiska macallimiinta
        addComponentListener(new ComponentAdapter() {
            @Override public void componentShown(ComponentEvent e) { loadTeachers(); load(null); }
        });

        loadTeachers();
        load(null);
    }

    private String cell(int r, int c) {
        Object v = model.getValueAt(r, c);
        return v == null ? "" : v.toString();
    }

    private void selectTeacher(String id) {
        String prefix = (id.isEmpty() ? "0" : id) + " - ";
        for (int i = 0; i < cmbTeacher.getItemCount(); i++) {
            if (cmbTeacher.getItemAt(i).startsWith(prefix)) {
                cmbTeacher.setSelectedIndex(i);
                return;
            }
        }
        cmbTeacher.setSelectedIndex(0);
    }

    private void loadTeachers() {
        Object keep = cmbTeacher.getSelectedItem();
        cmbTeacher.removeAllItems();
        cmbTeacher.addItem(NONE);
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) return;
            ResultSet rs = con.createStatement().executeQuery(
                "SELECT id, full_name FROM teachers ORDER BY full_name");
            while (rs.next()) cmbTeacher.addItem(rs.getInt(1) + " - " + rs.getString(2));
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (keep != null) cmbTeacher.setSelectedItem(keep);
    }

    private int teacherId() {
        String s = String.valueOf(cmbTeacher.getSelectedItem());
        try {
            return Integer.parseInt(s.substring(0, s.indexOf(" - ")));
        } catch (Exception e) {
            return 0;
        }
    }

    private JPanel buildDetails() {
        JPanel card = new JPanel(new BorderLayout(0, 16));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(225, 230, 239)),
            new EmptyBorder(18, 20, 18, 20)));

        JLabel heading = new JLabel("Course Details");
        heading.setForeground(UI.TEXT);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 19));

        JPanel fields = new JPanel(new GridLayout(3, 4, 12, 12));
        fields.setOpaque(false);
        addField(fields, "Course Code *", txtCode);
        addField(fields, "Course Name *", txtName);
        addField(fields, "Credit Hours *", txtCredit);
        addField(fields, "Teacher", cmbTeacher);
        addField(fields, "Status", cmbStatus);
        fields.add(new JLabel());
        fields.add(new JLabel());

        JButton bAdd = small("Add Course", UI.BLUE);
        JButton bUpd = small("Update", new Color(30, 150, 95));
        JButton bDel = small("Delete", new Color(205, 55, 55));
        JButton bClr = small("Clear", new Color(105, 120, 140));
        bAdd.addActionListener(e -> addCourse());
        bUpd.addActionListener(e -> updateCourse());
        bDel.addActionListener(e -> deleteCourse());
        bClr.addActionListener(e -> clearForm());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setOpaque(false);
        buttons.add(bAdd); buttons.add(bUpd); buttons.add(bDel); buttons.add(bClr);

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

        JLabel heading = new JLabel("Registered Courses");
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
        String sql = "SELECT c.id, c.course_code, c.course_name, c.credit_hours, "
                   + "IFNULL(t.full_name, '-'), c.status, IFNULL(c.teacher_id, 0) "
                   + "FROM courses c LEFT JOIN teachers t ON c.teacher_id = t.id";
        if (filter) sql += " WHERE c.course_code LIKE ? OR c.course_name LIKE ? OR t.full_name LIKE ?";
        sql += " ORDER BY c.id DESC";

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
                    rs.getInt(4), rs.getString(5), rs.getString(6), rs.getInt(7)});
            }
        } catch (Exception e) {
            e.printStackTrace();
            error("Khalad: " + e.getMessage());
        }
    }

    private boolean valid() {
        if (txtCode.getText().trim().isEmpty() || txtName.getText().trim().isEmpty()
                || txtCredit.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Course Code, Course Name iyo Credit Hours waa loo baahan yahay!",
                "Digniin", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        try {
            Integer.parseInt(txtCredit.getText().trim());
        } catch (NumberFormatException e) {
            error("Credit Hours waa inuu noqdaa tiro (tusaale: 3).");
            return false;
        }
        return true;
    }

    private void bind(PreparedStatement ps) throws SQLException {
        ps.setString(1, txtCode.getText().trim());
        ps.setString(2, txtName.getText().trim());
        ps.setInt(3, Integer.parseInt(txtCredit.getText().trim()));
        int tid = teacherId();
        if (tid == 0) ps.setNull(4, Types.INTEGER); else ps.setInt(4, tid);
        ps.setString(5, cmbStatus.getSelectedItem().toString());
    }

    private void addCourse() {
        if (!valid()) return;
        String sql = "INSERT INTO courses (course_code, course_name, credit_hours, teacher_id, status) "
                   + "VALUES (?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(sql);
            bind(ps);
            ps.executeUpdate();
            info("Koorsada waa lagu daray!");
            clearForm();
            load(null);
        } catch (SQLIntegrityConstraintViolationException e) {
            error("Course Code-kan horey ayaa loo isticmaalay.");
        } catch (Exception e) {
            e.printStackTrace();
            error("Khalad: " + e.getMessage());
        }
    }

    private void updateCourse() {
        if (selectedId < 0) { error("Marka hore dooro koorso shaxda ka mid ah."); return; }
        if (!valid()) return;
        String sql = "UPDATE courses SET course_code=?, course_name=?, credit_hours=?, "
                   + "teacher_id=?, status=? WHERE id=?";
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(sql);
            bind(ps);
            ps.setInt(6, selectedId);
            ps.executeUpdate();
            info("Xogta waa la cusboonaysiiyay!");
            clearForm();
            load(null);
        } catch (SQLIntegrityConstraintViolationException e) {
            error("Course Code-kan horey ayaa loo isticmaalay.");
        } catch (Exception e) {
            e.printStackTrace();
            error("Khalad: " + e.getMessage());
        }
    }

    private void deleteCourse() {
        if (selectedId < 0) { error("Marka hore dooro koorso shaxda ka mid ah."); return; }
        int ok = JOptionPane.showConfirmDialog(this, "Ma hubtaa inaad tirtirto koorsadan?",
            "Xaqiiji", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (ok != JOptionPane.YES_OPTION) return;
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement("DELETE FROM courses WHERE id=?");
            ps.setInt(1, selectedId);
            ps.executeUpdate();
            info("Koorsada waa la tirtiray.");
            clearForm();
            load(null);
        } catch (Exception e) {
            e.printStackTrace();
            error("Khalad: " + e.getMessage());
        }
    }

    private void clearForm() {
        selectedId = -1;
        txtCode.setText(""); txtName.setText(""); txtCredit.setText("");
        cmbTeacher.setSelectedIndex(0);
        cmbStatus.setSelectedIndex(0);
        table.clearSelection();
    }

    private void info(String m)  { JOptionPane.showMessageDialog(this, m, "Guul", JOptionPane.INFORMATION_MESSAGE); }
    private void error(String m) { JOptionPane.showMessageDialog(this, m, "Khalad", JOptionPane.ERROR_MESSAGE); }
}