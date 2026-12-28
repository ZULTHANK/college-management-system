package Cms;

import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class FeesPanel extends JPanel {

    private final JComboBox<String> cmbStudent = new JComboBox<>();
    private final JComboBox<String> cmbType = new JComboBox<>(
        new String[]{"Tuition", "Registration", "Exam", "Library", "Other"});
    private final JTextField txtAmount = new JTextField();
    private final JTextField txtPaid = new JTextField("0");
    private final JTextField txtDate = new JTextField(LocalDate.now().toString());
    private final JTextField txtNote = new JTextField();
    private final JTextField txtSearch = new JTextField(18);

    private final JLabel lblTotal = new JLabel("$0.00");
    private final JLabel lblPaid = new JLabel("$0.00");
    private final JLabel lblDue = new JLabel("$0.00");

    // Column 9 (StudentId) waa la qarinayaa
    private final DefaultTableModel model = new DefaultTableModel(
        new String[]{"ID", "Student", "Fee Type", "Amount", "Paid", "Balance",
                     "Payment Date", "Status", "Note", "StudentId"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private int selectedId = -1;

    public FeesPanel() {
        setLayout(new BorderLayout(0, 18));
        setBackground(UI.BG);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        UI.styleField(txtAmount); UI.styleField(txtPaid); UI.styleField(txtDate);
        UI.styleField(txtNote);   UI.styleField(txtSearch);
        UI.styleCombo(cmbStudent); UI.styleCombo(cmbType);

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.add(buildStats());
        body.add(Box.createVerticalStrut(18));
        body.add(buildDetails());
        body.add(Box.createVerticalStrut(18));
        body.add(buildTable());
        add(body, BorderLayout.CENTER);

        table.removeColumn(table.getColumnModel().getColumn(9));

        table.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int r = table.getSelectedRow();
            if (r < 0) return;
            selectedId = Integer.parseInt(model.getValueAt(r, 0).toString());
            selectById(cmbStudent, cell(r, 9));
            cmbType.setSelectedItem(cell(r, 2));
            txtAmount.setText(cell(r, 3));
            txtPaid.setText(cell(r, 4));
            txtDate.setText(cell(r, 6));
            txtNote.setText(cell(r, 8));
        });

        addComponentListener(new ComponentAdapter() {
            @Override public void componentShown(ComponentEvent e) { loadStudents(); load(null); }
        });

        loadStudents();
        load(null);
    }

    private String cell(int r, int c) {
        Object v = model.getValueAt(r, c);
        return v == null ? "" : v.toString();
    }

    private static String money(BigDecimal v) {
        return String.format("$%,.2f", v);
    }

    // ===== Kaararka wadarta =====
    private JPanel buildStats() {
        JPanel row = new JPanel(new GridLayout(1, 3, 18, 0));
        row.setOpaque(false);
        row.setPreferredSize(new Dimension(0, 96));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 96));
        row.add(statCard("Total Fees", lblTotal, UI.BLUE));
        row.add(statCard("Collected", lblPaid, UI.GREEN));
        row.add(statCard("Outstanding", lblDue, UI.RED));
        return row;
    }

    private JPanel statCard(String title, JLabel value, Color color) {
        JPanel card = new JPanel(new GridLayout(2, 1, 0, 2));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(225, 230, 239)),
            new EmptyBorder(14, 20, 14, 20)));
        JLabel t = new JLabel(title);
        t.setForeground(new Color(105, 115, 132));
        t.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        value.setForeground(color);
        value.setFont(new Font("Segoe UI", Font.BOLD, 26));
        card.add(t);
        card.add(value);
        return card;
    }

    private void refreshStats() {
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) return;
            ResultSet rs = con.createStatement().executeQuery(
                "SELECT IFNULL(SUM(amount),0), IFNULL(SUM(paid),0) FROM fees");
            if (rs.next()) {
                BigDecimal total = rs.getBigDecimal(1);
                BigDecimal paid = rs.getBigDecimal(2);
                lblTotal.setText(money(total));
                lblPaid.setText(money(paid));
                lblDue.setText(money(total.subtract(paid)));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ===== Liiska ardayda =====
    private void loadStudents() {
        Object keep = cmbStudent.getSelectedItem();
        cmbStudent.removeAllItems();
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) return;
            ResultSet rs = con.createStatement().executeQuery(
                "SELECT id, full_name FROM students ORDER BY full_name");
            while (rs.next()) cmbStudent.addItem(rs.getInt(1) + " - " + rs.getString(2));
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (keep != null) cmbStudent.setSelectedItem(keep);
    }

    private void selectById(JComboBox<String> box, String id) {
        String prefix = id + " - ";
        for (int i = 0; i < box.getItemCount(); i++) {
            if (box.getItemAt(i).startsWith(prefix)) { box.setSelectedIndex(i); return; }
        }
    }

    private int studentId() {
        Object o = cmbStudent.getSelectedItem();
        if (o == null) return -1;
        String s = o.toString();
        try {
            return Integer.parseInt(s.substring(0, s.indexOf(" - ")));
        } catch (Exception e) {
            return -1;
        }
    }

    // ===== Foomka =====
    private JPanel buildDetails() {
        JPanel card = new JPanel(new BorderLayout(0, 16));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(225, 230, 239)),
            new EmptyBorder(18, 20, 18, 20)));

        JLabel heading = new JLabel("Fee Details");
        heading.setForeground(UI.TEXT);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 19));

        JPanel fields = new JPanel(new GridLayout(3, 4, 12, 12));
        fields.setOpaque(false);
        addField(fields, "Student *", cmbStudent);
        addField(fields, "Fee Type", cmbType);
        addField(fields, "Amount ($) *", txtAmount);
        addField(fields, "Paid ($)", txtPaid);
        addField(fields, "Payment Date (YYYY-MM-DD)", txtDate);
        addField(fields, "Note", txtNote);

        JButton bAdd = small("Add Fee", UI.BLUE);
        JButton bUpd = small("Update", new Color(30, 150, 95));
        JButton bDel = small("Delete", new Color(205, 55, 55));
        JButton bClr = small("Clear", new Color(105, 120, 140));
        bAdd.addActionListener(e -> addFee());
        bUpd.addActionListener(e -> updateFee());
        bDel.addActionListener(e -> deleteFee());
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

    // ===== Shaxda =====
    private JPanel buildTable() {
        JPanel card = new JPanel(new BorderLayout(0, 14));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(225, 230, 239)),
            new EmptyBorder(18, 20, 18, 20)));

        JLabel heading = new JLabel("Student Fees");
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
        String sql = "SELECT f.id, s.full_name, f.fee_type, f.amount, f.paid, "
                   + "(f.amount - f.paid), f.payment_date, "
                   + "CASE WHEN f.paid >= f.amount THEN 'Paid' "
                   + "WHEN f.paid > 0 THEN 'Partial' ELSE 'Unpaid' END, "
                   + "IFNULL(f.note,''), f.student_id "
                   + "FROM fees f JOIN students s ON f.student_id = s.id";
        if (filter) sql += " WHERE s.full_name LIKE ? OR f.fee_type LIKE ? OR f.note LIKE ?";
        sql += " ORDER BY f.id DESC";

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
                    rs.getBigDecimal(4), rs.getBigDecimal(5), rs.getBigDecimal(6),
                    rs.getDate(7), rs.getString(8), rs.getString(9), rs.getInt(10)});
            }
        } catch (Exception e) {
            e.printStackTrace();
            error("Khalad: " + e.getMessage());
        }
        refreshStats();
    }

    private BigDecimal parseMoney(String text, String name, boolean required) {
        String t = text.trim();
        if (t.isEmpty()) {
            if (required) { error(name + " waa loo baahan yahay!"); return null; }
            return BigDecimal.ZERO;
        }
        try {
            BigDecimal v = new BigDecimal(t);
            if (v.signum() < 0) { error(name + " ma noqon karo qiime taban."); return null; }
            return v;
        } catch (NumberFormatException e) {
            error(name + " waa inay noqotaa tiro (tusaale: 250.50).");
            return null;
        }
    }

    // Waxay hubisaa foomka, waxayna soo celisaa {amount, paid} ama null
    private BigDecimal[] readMoney() {
        if (studentId() < 0) { error("Marka hore ku dar arday (Students)."); return null; }
        BigDecimal amount = parseMoney(txtAmount.getText(), "Amount", true);
        if (amount == null) return null;
        if (amount.signum() == 0) { error("Amount waa inuu ka weyn yahay 0."); return null; }
        BigDecimal paid = parseMoney(txtPaid.getText(), "Paid", false);
        if (paid == null) return null;
        if (paid.compareTo(amount) > 0) {
            error("Lacagta la bixiyay ma ka badnaan karto lacagta la rabo.");
            return null;
        }
        return new BigDecimal[]{amount, paid};
    }

    private boolean bind(PreparedStatement ps, BigDecimal[] m) throws SQLException {
        String d = txtDate.getText().trim();
        java.sql.Date date = null;
        if (!d.isEmpty()) {
            try {
                date = java.sql.Date.valueOf(d);
            } catch (IllegalArgumentException ex) {
                error("Taariikhda waa inay noqotaa qaabkan: 2026-12-15");
                return false;
            }
        }
        ps.setInt(1, studentId());
        ps.setString(2, cmbType.getSelectedItem().toString());
        ps.setBigDecimal(3, m[0]);
        ps.setBigDecimal(4, m[1]);
        if (date == null) ps.setNull(5, Types.DATE); else ps.setDate(5, date);
        ps.setString(6, txtNote.getText().trim());
        return true;
    }

    private void addFee() {
        BigDecimal[] m = readMoney();
        if (m == null) return;
        String sql = "INSERT INTO fees (student_id, fee_type, amount, paid, payment_date, note) "
                   + "VALUES (?,?,?,?,?,?)";
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(sql);
            if (!bind(ps, m)) return;
            ps.executeUpdate();
            info("Diiwaanka lacagta waa lagu daray!");
            clearForm();
            load(null);
        } catch (Exception e) {
            e.printStackTrace();
            error("Khalad: " + e.getMessage());
        }
    }

    private void updateFee() {
        if (selectedId < 0) { error("Marka hore dooro diiwaan shaxda ka mid ah."); return; }
        BigDecimal[] m = readMoney();
        if (m == null) return;
        String sql = "UPDATE fees SET student_id=?, fee_type=?, amount=?, paid=?, "
                   + "payment_date=?, note=? WHERE id=?";
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(sql);
            if (!bind(ps, m)) return;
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

    private void deleteFee() {
        if (selectedId < 0) { error("Marka hore dooro diiwaan shaxda ka mid ah."); return; }
        int ok = JOptionPane.showConfirmDialog(this, "Ma hubtaa inaad tirtirto diiwaankan?",
            "Xaqiiji", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (ok != JOptionPane.YES_OPTION) return;
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement("DELETE FROM fees WHERE id=?");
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
        txtAmount.setText("");
        txtPaid.setText("0");
        txtNote.setText("");
        txtDate.setText(LocalDate.now().toString());
        cmbType.setSelectedIndex(0);
        if (cmbStudent.getItemCount() > 0) cmbStudent.setSelectedIndex(0);
        table.clearSelection();
    }

    private void info(String m)  { JOptionPane.showMessageDialog(this, m, "Guul", JOptionPane.INFORMATION_MESSAGE); }
    private void error(String m) { JOptionPane.showMessageDialog(this, m, "Khalad", JOptionPane.ERROR_MESSAGE); }
}