package Cms;

import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class TeachersPanel extends JPanel {

    private final JTextField txtName = new JTextField();
    private final JComboBox<String> cmbGender = new JComboBox<>(new String[]{"Male", "Female"});
    private final JTextField txtPhone = new JTextField();
    private final JTextField txtEmail = new JTextField();
    private final JTextField txtSubject = new JTextField();
    private final JComboBox<String> cmbStatus = new JComboBox<>(new String[]{"Active", "Inactive"});
    private final JTextField txtSearch = new JTextField(18);

    private final DefaultTableModel model = new DefaultTableModel(
        new String[]{"ID", "Full Name", "Gender", "Phone", "Email", "Subject", "Status"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private int selectedId = -1;

    public TeachersPanel() {
        setLayout(new BorderLayout(0, 18));
        setBackground(UI.BG);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        UI.styleField(txtName);  UI.styleField(txtPhone); UI.styleField(txtEmail);
        UI.styleField(txtSubject); UI.styleField(txtSearch);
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
            txtName.setText(cell(r, 1));
            cmbGender.setSelectedItem(cell(r, 2));
            txtPhone.setText(cell(r, 3));
            txtEmail.setText(cell(r, 4));
            txtSubject.setText(cell(r, 5));
            cmbStatus.setSelectedItem(cell(r, 6));
        });

        load(null);
    }

    private String cell(int r, int c) {
        Object v = model.getValueAt(r, c);
        return v == null ? "" : v.toString();
    }

    private JPanel buildDetails() {
        JPanel card = new JPanel(new BorderLayout(0, 16));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(225, 230, 239)),
            new EmptyBorder(18, 20, 18, 20)));

        JLabel heading = new JLabel("Teacher Details");
        heading.setForeground(UI.TEXT);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 19));

        JPanel fields = new JPanel(new GridLayout(3, 4, 12, 12));
        fields.setOpaque(false);
        addField(fields, "Full Name *", txtName);
        addField(fields, "Gender", cmbGender);
        addField(fields, "Phone", txtPhone);
        addField(fields, "Email", txtEmail);
        addField(fields, "Subject *", txtSubject);
        addField(fields, "Status", cmbStatus);

        JButton bAdd = small("Add Teacher", UI.BLUE);
        JButton bUpd = small("Update", new Color(30, 150, 95));
        JButton bDel = small("Delete", new Color(205, 55, 55));
        JButton bClr = small("Clear", new Color(105, 120, 140));
        bAdd.addActionListener(e -> addTeacher());
        bUpd.addActionListener(e -> updateTeacher());
        bDel.addActionListener(e -> deleteTeacher());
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

        JLabel heading = new JLabel("Registered Teachers");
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
        String sql = "SELECT id, full_name, gender, phone, email, subject, status FROM teachers";
        if (filter) sql += " WHERE full_name LIKE ? OR phone LIKE ? OR email LIKE ? OR subject LIKE ?";
        sql += " ORDER BY id DESC";

        try (Connection con = DBConnection.getConnection()) {
            if (con == null) { error("Database lama xiri karo!"); return; }
            PreparedStatement ps = con.prepareStatement(sql);
            if (filter) {
                String k = "%" + q.trim() + "%";
                for (int i = 1; i <= 4; i++) ps.setString(i, k);
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{rs.getInt(1), rs.getString(2), rs.getString(3),
                    rs.getString(4), rs.getString(5), rs.getString(6), rs.getString(7)});
            }
        } catch (Exception e) {
            e.printStackTrace();
            error("Khalad: " + e.getMessage());
        }
    }

    private boolean valid() {
        if (txtName.getText().trim().isEmpty() || txtSubject.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Full Name iyo Subject waa loo baahan yahay!",
                "Digniin", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    private void bind(PreparedStatement ps) throws SQLException {
        ps.setString(1, txtName.getText().trim());
        ps.setString(2, cmbGender.getSelectedItem().toString());
        ps.setString(3, txtPhone.getText().trim());
        ps.setString(4, txtEmail.getText().trim());
        ps.setString(5, txtSubject.getText().trim());
        ps.setString(6, cmbStatus.getSelectedItem().toString());
    }

    private void addTeacher() {
        if (!valid()) return;
        String sql = "INSERT INTO teachers (full_name, gender, phone, email, subject, status) "
                   + "VALUES (?,?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(sql);
            bind(ps);
            ps.executeUpdate();
            info("Macallinka waa lagu daray!");
            clearForm();
            load(null);
        } catch (Exception e) {
            e.printStackTrace();
            error("Khalad: " + e.getMessage());
        }
    }

    private void updateTeacher() {
        if (selectedId < 0) { error("Marka hore dooro macallin shaxda ka mid ah."); return; }
        if (!valid()) return;
        String sql = "UPDATE teachers SET full_name=?, gender=?, phone=?, email=?, subject=?, "
                   + "status=? WHERE id=?";
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(sql);
            bind(ps);
            ps.setInt(7, selectedId);
            ps.executeUpdate();
            info("Xogta waa la cusboonaysiiyay!");
            clearForm();
            load(null);
        } catch (Exception e) {
            e.printStackTrace();
            error("Khalad: " + e.getMessage());
        }
    }

    private void deleteTeacher() {
        if (selectedId < 0) { error("Marka hore dooro macallin shaxda ka mid ah."); return; }
        int ok = JOptionPane.showConfirmDialog(this, "Ma hubtaa inaad tirtirto macallinkan?",
            "Xaqiiji", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (ok != JOptionPane.YES_OPTION) return;
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement("DELETE FROM teachers WHERE id=?");
            ps.setInt(1, selectedId);
            ps.executeUpdate();
            info("Macallinka waa la tirtiray.");
            clearForm();
            load(null);
        } catch (Exception e) {
            e.printStackTrace();
            error("Khalad: " + e.getMessage());
        }
    }

    private void clearForm() {
        selectedId = -1;
        txtName.setText(""); txtPhone.setText(""); txtEmail.setText(""); txtSubject.setText("");
        cmbGender.setSelectedIndex(0);
        cmbStatus.setSelectedIndex(0);
        table.clearSelection();
    }

    private void info(String m)  { JOptionPane.showMessageDialog(this, m, "Guul", JOptionPane.INFORMATION_MESSAGE); }
    private void error(String m) { JOptionPane.showMessageDialog(this, m, "Khalad", JOptionPane.ERROR_MESSAGE); }
}