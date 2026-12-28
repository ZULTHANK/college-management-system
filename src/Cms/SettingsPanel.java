package Cms;

import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class SettingsPanel extends JPanel {

    private String currentUser;
    private final String role;

    // My Account
    private final JTextField txtUser = new JTextField();
    private final JPasswordField txtOld = new JPasswordField();
    private final JPasswordField txtNew = new JPasswordField();
    private final JPasswordField txtConfirm = new JPasswordField();

    // Manage Users
    private final JTextField txtNewUser = new JTextField();
    private final JPasswordField txtNewUserPass = new JPasswordField();
    private final JComboBox<String> cmbRole = new JComboBox<>(new String[]{"admin", "staff"});

    private final DefaultTableModel model = new DefaultTableModel(
        new String[]{"ID", "Username", "Role"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private int selectedId = -1;
    private String selectedName = "";

    public SettingsPanel(String username, String role) {
        this.currentUser = username;
        this.role = role == null ? "" : role;

        setLayout(new BorderLayout());
        setBackground(UI.BG);
        setBorder(new EmptyBorder(24, 28, 24, 28));

        UI.styleField(txtUser); UI.styleField(txtOld);
        UI.styleField(txtNew);  UI.styleField(txtConfirm);
        UI.styleField(txtNewUser); UI.styleField(txtNewUserPass);
        UI.styleCombo(cmbRole);
        txtUser.setText(currentUser);

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.add(buildAccount());
        body.add(Box.createVerticalStrut(18));

        if (this.role.equalsIgnoreCase("admin")) {
            body.add(buildUsers());
        } else {
            body.add(noAccess());
        }

        JScrollPane sp = new JScrollPane(body);
        sp.setBorder(null);
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        add(sp, BorderLayout.CENTER);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int r = table.getSelectedRow();
            if (r < 0) return;
            selectedId = Integer.parseInt(model.getValueAt(r, 0).toString());
            selectedName = String.valueOf(model.getValueAt(r, 1));
        });

        if (this.role.equalsIgnoreCase("admin")) loadUsers();
    }

    // ===== Qaybaha muuqaalka =====
    private JPanel card() {
        JPanel card = new JPanel(new BorderLayout(0, 16));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(225, 230, 239)),
            new EmptyBorder(18, 20, 18, 20)));
        return card;
    }

    private JLabel heading(String text) {
        JLabel h = new JLabel(text);
        h.setForeground(UI.TEXT);
        h.setFont(new Font("Segoe UI", Font.BOLD, 19));
        return h;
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

    private JPanel buildAccount() {
        JPanel card = card();
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 280));

        JPanel fields = new JPanel(new GridLayout(2, 4, 12, 12));
        fields.setOpaque(false);
        addField(fields, "Username", txtUser);
        addField(fields, "Current Password *", txtOld);
        addField(fields, "New Password", txtNew);
        addField(fields, "Confirm Password", txtConfirm);

        JButton bUser = small("Update Username", new Color(30, 150, 95));
        JButton bPass = small("Change Password", UI.BLUE);
        bUser.addActionListener(e -> updateUsername());
        bPass.addActionListener(e -> changePassword());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setOpaque(false);
        buttons.add(bUser);
        buttons.add(bPass);

        JPanel center = new JPanel(new BorderLayout(0, 14));
        center.setOpaque(false);
        center.add(fields, BorderLayout.CENTER);
        center.add(buttons, BorderLayout.SOUTH);

        card.add(heading("My Account"), BorderLayout.NORTH);
        card.add(center, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildUsers() {
        JPanel card = card();
        card.setPreferredSize(new Dimension(0, 400));

        JPanel fields = new JPanel(new GridLayout(1, 6, 12, 0));
        fields.setOpaque(false);
        addField(fields, "Username *", txtNewUser);
        addField(fields, "Password *", txtNewUserPass);
        addField(fields, "Role", cmbRole);

        JButton bAdd = small("Add User", UI.BLUE);
        JButton bDel = small("Delete", new Color(205, 55, 55));
        JButton bClr = small("Clear", new Color(105, 120, 140));
        bAdd.addActionListener(e -> addUser());
        bDel.addActionListener(e -> deleteUser());
        bClr.addActionListener(e -> clearUserForm());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setOpaque(false);
        buttons.add(bAdd); buttons.add(bDel); buttons.add(bClr);

        JPanel form = new JPanel(new BorderLayout(0, 12));
        form.setOpaque(false);
        form.add(fields, BorderLayout.CENTER);
        form.add(buttons, BorderLayout.SOUTH);

        table.getColumnModel().getColumn(0).setMaxWidth(60);

        JPanel center = new JPanel(new BorderLayout(0, 14));
        center.setOpaque(false);
        center.add(form, BorderLayout.NORTH);
        center.add(UI.styledTable(table), BorderLayout.CENTER);

        card.add(heading("Manage Users"), BorderLayout.NORTH);
        card.add(center, BorderLayout.CENTER);
        return card;
    }

    private JPanel noAccess() {
        JPanel card = card();
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        JLabel l = new JLabel("User management waxaa arki kara admin kaliya.");
        l.setForeground(new Color(110, 120, 138));
        l.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        card.add(heading("Manage Users"), BorderLayout.NORTH);
        card.add(l, BorderLayout.CENTER);
        return card;
    }

    // ===== My Account =====
    private boolean verifyOld(Connection con, String pass) throws SQLException {
        PreparedStatement ps = con.prepareStatement(
            "SELECT id FROM users WHERE username=? AND password=?");
        ps.setString(1, currentUser);
        ps.setString(2, pass);
        return ps.executeQuery().next();
    }

    private void changePassword() {
        String old = new String(txtOld.getPassword());
        String n = new String(txtNew.getPassword());
        String c = new String(txtConfirm.getPassword());

        if (old.isEmpty() || n.isEmpty() || c.isEmpty()) {
            error("Buuxi Current, New iyo Confirm Password.");
            return;
        }
        if (n.length() < 4) { error("Password-ka cusub waa inuu ahaadaa 4 xaraf ama ka badan."); return; }
        if (!n.equals(c))   { error("Password-ka cusub iyo xaqiijintiisu isma laha."); return; }

        try (Connection con = DBConnection.getConnection()) {
            if (con == null) { error("Database lama xiri karo!"); return; }
            if (!verifyOld(con, old)) { error("Password-ka hadda jira waa khalad!"); return; }

            PreparedStatement ps = con.prepareStatement(
                "UPDATE users SET password=? WHERE username=?");
            ps.setString(1, n);
            ps.setString(2, currentUser);
            ps.executeUpdate();
            info("Password-ka waa la beddelay!");
            clearPasswordFields();
        } catch (Exception e) {
            e.printStackTrace();
            error("Khalad: " + e.getMessage());
        }
    }

    private void updateUsername() {
        String nu = txtUser.getText().trim();
        String old = new String(txtOld.getPassword());

        if (nu.isEmpty()) { error("Username waa loo baahan yahay."); return; }
        if (nu.equals(currentUser)) { error("Username-ka waa isla kii hore."); return; }
        if (old.isEmpty()) { error("Gali Current Password si aad u xaqiijiso."); return; }

        try (Connection con = DBConnection.getConnection()) {
            if (con == null) { error("Database lama xiri karo!"); return; }
            if (!verifyOld(con, old)) { error("Password-ka hadda jira waa khalad!"); return; }

            PreparedStatement ps = con.prepareStatement(
                "UPDATE users SET username=? WHERE username=?");
            ps.setString(1, nu);
            ps.setString(2, currentUser);
            ps.executeUpdate();
            currentUser = nu;
            info("Username-ka waa la beddelay! Marka xigta ee aad gasho, isticmaal: " + nu);
            clearPasswordFields();
            if (role.equalsIgnoreCase("admin")) loadUsers();
        } catch (SQLIntegrityConstraintViolationException e) {
            error("Username-kan horey ayaa loo isticmaalay.");
        } catch (Exception e) {
            e.printStackTrace();
            error("Khalad: " + e.getMessage());
        }
    }

    private void clearPasswordFields() {
        txtOld.setText("");
        txtNew.setText("");
        txtConfirm.setText("");
    }

    // ===== Manage Users =====
    private void loadUsers() {
        model.setRowCount(0);
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) return;
            ResultSet rs = con.createStatement().executeQuery(
                "SELECT id, username, role FROM users ORDER BY id");
            while (rs.next()) {
                model.addRow(new Object[]{rs.getInt(1), rs.getString(2), rs.getString(3)});
            }
        } catch (Exception e) {
            e.printStackTrace();
            error("Khalad: " + e.getMessage());
        }
    }

    private void addUser() {
        String u = txtNewUser.getText().trim();
        String p = new String(txtNewUserPass.getPassword());
        if (u.isEmpty() || p.isEmpty()) { error("Username iyo Password waa loo baahan yahay."); return; }
        if (p.length() < 4) { error("Password-ku waa inuu ahaadaa 4 xaraf ama ka badan."); return; }

        try (Connection con = DBConnection.getConnection()) {
            if (con == null) { error("Database lama xiri karo!"); return; }
            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO users (username, password, role) VALUES (?,?,?)");
            ps.setString(1, u);
            ps.setString(2, p);
            ps.setString(3, cmbRole.getSelectedItem().toString());
            ps.executeUpdate();
            info("User-ka waa lagu daray!");
            clearUserForm();
            loadUsers();
        } catch (SQLIntegrityConstraintViolationException e) {
            error("Username-kan horey ayaa loo isticmaalay.");
        } catch (Exception e) {
            e.printStackTrace();
            error("Khalad: " + e.getMessage());
        }
    }

    private void deleteUser() {
        if (selectedId < 0) { error("Marka hore dooro user shaxda ka mid ah."); return; }
        if (selectedName.equals(currentUser)) {
            error("Naftaada ma tirtiri kartid.");
            return;
        }
        int ok = JOptionPane.showConfirmDialog(this,
            "Ma hubtaa inaad tirtirto user-ka \"" + selectedName + "\"?",
            "Xaqiiji", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (ok != JOptionPane.YES_OPTION) return;

        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement("DELETE FROM users WHERE id=?");
            ps.setInt(1, selectedId);
            ps.executeUpdate();
            info("User-ka waa la tirtiray.");
            clearUserForm();
            loadUsers();
        } catch (Exception e) {
            e.printStackTrace();
            error("Khalad: " + e.getMessage());
        }
    }

    private void clearUserForm() {
        selectedId = -1;
        selectedName = "";
        txtNewUser.setText("");
        txtNewUserPass.setText("");
        cmbRole.setSelectedIndex(0);
        table.clearSelection();
    }

    private void info(String m)  { JOptionPane.showMessageDialog(this, m, "Guul", JOptionPane.INFORMATION_MESSAGE); }
    private void error(String m) { JOptionPane.showMessageDialog(this, m, "Khalad", JOptionPane.ERROR_MESSAGE); }
}