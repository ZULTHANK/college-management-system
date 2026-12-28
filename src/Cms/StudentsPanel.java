package Cms;

import java.awt.*;
import java.sql.*;
import java.time.LocalDate;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class StudentsPanel extends JPanel {

    private final JTextField txtNumber = new JTextField();
    private final JTextField txtFirst = new JTextField();
    private final JTextField txtLast = new JTextField();
    private final JComboBox<String> cmbGender = new JComboBox<>(new String[]{"Male", "Female"});
    private final JTextField txtEmail = new JTextField();
    private final JTextField txtPhone = new JTextField();
    private final JTextField txtDept = new JTextField();
    private final JTextField txtDate = new JTextField(LocalDate.now().toString());
    private final JComboBox<String> cmbStatus = new JComboBox<>(new String[]{"Active", "Pending", "Inactive"});
    private final JTextField txtSearch = new JTextField(18);

    private final DefaultTableModel model = new DefaultTableModel(
        new String[]{"ID", "Student Number", "Full Name", "Gender", "Phone", "Email",
                     "Department", "Enrollment Date", "Status"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private int selectedId = -1;

    public StudentsPanel() {
        setLayout(new BorderLayout(0, 18));
        setBackground(UI.BG);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        UI.styleField(txtNumber); UI.styleField(txtFirst); UI.styleField(txtLast);
        UI.styleField(txtEmail);  UI.styleField(txtPhone); UI.styleField(txtDept);
        UI.styleField(txtDate);   UI.styleField(txtSearch);
        UI.styleCombo(cmbGender); UI.styleCombo(cmbStatus);

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.add(buildDetails());
        body.add(Box.createVerticalStrut(18));
        body.add(buildTable());
        add(body, BorderLayout.CENTER);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int r = table.getSelectedRow();
            if (r < 0) return;
            selectedId = Integer.parseInt(model.getValueAt(r, 0).toString());
            txtNumber.setText(cell(r, 1));

            String full = cell(r, 2).trim();
            int sp = full.indexOf(' ');
            txtFirst.setText(sp < 0 ? full : full.substring(0, sp));
            txtLast.setText(sp < 0 ? "" : full.substring(sp + 1).trim());

            cmbGender.setSelectedItem(cell(r, 3));
            txtPhone.setText(cell(r, 4));
            txtEmail.setText(cell(r, 5));
            txtDept.setText(cell(r, 6));
            txtDate.setText(cell(r, 7));
            cmbStatus.setSelectedItem(cell(r, 8));
        });

        load(null);
    }

    private String cell(int r, int c) {
        Object v = model.getValueAt(r, c);
        return v == null ? "" : v.toString();
    }

    // ===== Student Details =====
    private JPanel buildDetails() {
        JPanel card = new JPanel(new BorderLayout(0, 16));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(225, 230, 239)),
            new EmptyBorder(18, 20, 18, 20)));

        JLabel heading = new JLabel("Student Details");
        heading.setForeground(UI.TEXT);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 19));

        JPanel fields = new JPanel(new GridLayout(5, 4, 12, 12));
        fields.setOpaque(false);
        addField(fields, "Student Number *", txtNumber);
        addField(fields, "First Name *", txtFirst);
        addField(fields, "Last Name *", txtLast);
        addField(fields, "Gender", cmbGender);
        addField(fields, "Email", txtEmail);
        addField(fields, "Phone", txtPhone);
        addField(fields, "Department *", txtDept);
        addField(fields, "Enrollment Date (YYYY-MM-DD) *", txtDate);
        addField(fields, "Status", cmbStatus);
        fields.add(new JLabel());
        fields.add(new JLabel());

        JButton bAdd = small("Add Student", UI.BLUE);
        JButton bUpd = small("Update", new Color(30, 150, 95));
        JButton bDel = small("Delete", new Color(205, 55, 55));
        JButton bClr = small("Clear", new Color(105, 120, 140));
        bAdd.addActionListener(e -> addStudent());
        bUpd.addActionListener(e -> updateStudent());
        bDel.addActionListener(e -> deleteStudent());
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

    // ===== Registered Students =====
    private JPanel buildTable() {
        JPanel card = new JPanel(new BorderLayout(0, 14));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(225, 230, 239)),
            new EmptyBorder(18, 20, 18, 20)));

        JLabel heading = new JLabel("Registered Students");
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

    // ===== Database =====
    private void load(String q) {
        model.setRowCount(0);
        boolean filter = q != null && !q.trim().isEmpty();
        String sql = "SELECT id, student_number, full_name, gender, phone, email, department, "
                   + "enroll_date, status FROM students";
        if (filter) sql += " WHERE student_number LIKE ? OR full_name LIKE ? OR phone LIKE ? "
                         + "OR email LIKE ? OR department LIKE ?";
        sql += " ORDER BY id DESC";

        try (Connection con = DBConnection.getConnection()) {
            if (con == null) { error("Database lama xiri karo!"); return; }
            PreparedStatement ps = con.prepareStatement(sql);
            if (filter) {
                String k = "%" + q.trim() + "%";
                for (int i = 1; i <= 5; i++) ps.setString(i, k);
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{rs.getInt(1), rs.getString(2), rs.getString(3),
                    rs.getString(4), rs.getString(5), rs.getString(6), rs.getString(7),
                    rs.getDate(8), rs.getString(9)});
            }
        } catch (Exception e) {
            e.printStackTrace();
            error("Khalad: " + e.getMessage());
        }
    }

    private boolean valid() {
        if (txtNumber.getText().trim().isEmpty() || txtFirst.getText().trim().isEmpty()
                || txtLast.getText().trim().isEmpty() || txtDept.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Student Number, First Name, Last Name iyo Department waa loo baahan yahay!",
                "Digniin", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    private java.sql.Date parseDate() {
        String d = txtDate.getText().trim();
        if (d.isEmpty()) return java.sql.Date.valueOf(LocalDate.now());
        try {
            return java.sql.Date.valueOf(d);
        } catch (IllegalArgumentException ex) {
            error("Taariikhda waa inay noqotaa qaabkan: 2026-12-15");
            return null;
        }
    }

    private String fullName() {
        return txtFirst.getText().trim() + " " + txtLast.getText().trim();
    }

    private void addStudent() {
        if (!valid()) return;
        java.sql.Date date = parseDate();
        if (date == null) return;

        String sql = "INSERT INTO students (student_number, first_name, last_name, full_name, "
                   + "gender, phone, email, department, status, enroll_date) VALUES (?,?,?,?,?,?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, txtNumber.getText().trim());
            ps.setString(2, txtFirst.getText().trim());
            ps.setString(3, txtLast.getText().trim());
            ps.setString(4, fullName());
            ps.setString(5, cmbGender.getSelectedItem().toString());
            ps.setString(6, txtPhone.getText().trim());
            ps.setString(7, txtEmail.getText().trim());
            ps.setString(8, txtDept.getText().trim());
            ps.setString(9, cmbStatus.getSelectedItem().toString());
            ps.setDate(10, date);
            ps.executeUpdate();
            info("Ardayga waa lagu daray!");
            clearForm();
            load(null);
        } catch (SQLIntegrityConstraintViolationException e) {
            error("Student Number-kan horey ayaa loo isticmaalay. Isticmaal mid kale.");
        } catch (Exception e) {
            e.printStackTrace();
            error("Khalad: " + e.getMessage());
        }
    }

    private void updateStudent() {
        if (selectedId < 0) { error("Marka hore dooro arday shaxda ka mid ah."); return; }
        if (!valid()) return;
        java.sql.Date date = parseDate();
        if (date == null) return;

        String sql = "UPDATE students SET student_number=?, first_name=?, last_name=?, full_name=?, "
                   + "gender=?, phone=?, email=?, department=?, status=?, enroll_date=? WHERE id=?";
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, txtNumber.getText().trim());
            ps.setString(2, txtFirst.getText().trim());
            ps.setString(3, txtLast.getText().trim());
            ps.setString(4, fullName());
            ps.setString(5, cmbGender.getSelectedItem().toString());
            ps.setString(6, txtPhone.getText().trim());
            ps.setString(7, txtEmail.getText().trim());
            ps.setString(8, txtDept.getText().trim());
            ps.setString(9, cmbStatus.getSelectedItem().toString());
            ps.setDate(10, date);
            ps.setInt(11, selectedId);
            ps.executeUpdate();
            info("Xogta waa la cusboonaysiiyay!");
            clearForm();
            load(null);
        } catch (SQLIntegrityConstraintViolationException e) {
            error("Student Number-kan horey ayaa loo isticmaalay. Isticmaal mid kale.");
        } catch (Exception e) {
            e.printStackTrace();
            error("Khalad: " + e.getMessage());
        }
    }

    private void deleteStudent() {
        if (selectedId < 0) { error("Marka hore dooro arday shaxda ka mid ah."); return; }
        int ok = JOptionPane.showConfirmDialog(this, "Ma hubtaa inaad tirtirto ardaygan?",
            "Xaqiiji", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (ok != JOptionPane.YES_OPTION) return;

        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement("DELETE FROM students WHERE id=?");
            ps.setInt(1, selectedId);
            ps.executeUpdate();
            info("Ardayga waa la tirtiray.");
            clearForm();
            load(null);
        } catch (Exception e) {
            e.printStackTrace();
            error("Khalad: " + e.getMessage());
        }
    }

    private void clearForm() {
        selectedId = -1;
        txtNumber.setText(""); txtFirst.setText(""); txtLast.setText("");
        txtPhone.setText("");  txtEmail.setText(""); txtDept.setText("");
        txtDate.setText(LocalDate.now().toString());
        cmbGender.setSelectedIndex(0);
        cmbStatus.setSelectedIndex(0);
        table.clearSelection();
    }

    private void info(String m)  { JOptionPane.showMessageDialog(this, m, "Guul", JOptionPane.INFORMATION_MESSAGE); }
    private void error(String m) { JOptionPane.showMessageDialog(this, m, "Khalad", JOptionPane.ERROR_MESSAGE); }
}