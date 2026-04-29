import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class AssetManagement extends JFrame {

    JTextField name, quantity, location, academyCode;
    JComboBox<String> sportBox;
    JTable table;
    DefaultTableModel model;
    String adminEmail;

    public AssetManagement(String adminEmail) {
        this.adminEmail = adminEmail;
        setTitle("Asset Management");
        setSize(800, 580);
        setLocationRelativeTo(null);

        JPanel bg = new JPanel(new BorderLayout());
        bg.setBackground(UITheme.BG_DARK);

        bg.add(UITheme.headerPanel("\uD83D\uDCE6", "Asset Management", "Add, view and delete sports assets"), BorderLayout.NORTH);

        // ── Form ──────────────────────────────────────────────────────────────
        name        = UITheme.field();
        quantity    = UITheme.field();
        location    = UITheme.field();
        academyCode = UITheme.field();
        sportBox    = UITheme.comboBox();
        loadSports();

        JPanel form = UITheme.cardPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Row 0: Asset Name | Quantity
        gbc.gridy=0; gbc.gridx=0; gbc.weightx=0.3;
        form.add(fieldLabel("\uD83C\uDFF7  Asset Name"), gbc);
        gbc.gridx=1; gbc.weightx=0.7; form.add(name, gbc);
        gbc.gridx=2; gbc.weightx=0.3; form.add(fieldLabel("\uD83D\uDD22  Quantity"), gbc);
        gbc.gridx=3; gbc.weightx=0.7; form.add(quantity, gbc);

        // Row 1: Location | Academy Code
        gbc.gridy=1; gbc.gridx=0; gbc.weightx=0.3;
        form.add(fieldLabel("\uD83D\uDCCD  Location"), gbc);
        gbc.gridx=1; gbc.weightx=0.7; form.add(location, gbc);
        gbc.gridx=2; gbc.weightx=0.3; form.add(fieldLabel("\uD83C\uDFDF  Academy Code"), gbc);
        gbc.gridx=3; gbc.weightx=0.7; form.add(academyCode, gbc);

        // Row 2: Sport
        gbc.gridy=2; gbc.gridx=0; gbc.weightx=0.3;
        form.add(fieldLabel("\u26BD  Sport"), gbc);
        gbc.gridx=1; gbc.weightx=0.7; form.add(sportBox, gbc);

        JPanel formWrap = new JPanel(new BorderLayout());
        formWrap.setBackground(UITheme.BG_DARK);
        formWrap.setBorder(BorderFactory.createEmptyBorder(10,14,0,14));
        formWrap.add(form, BorderLayout.CENTER);

        // ── Toolbar ───────────────────────────────────────────────────────────
        JPanel toolbar = UITheme.toolbarPanel();
        JButton addBtn    = UITheme.btn("\u2795 Add Asset",    UITheme.BTN_GREEN);
        JButton viewBtn   = UITheme.btn("\uD83D\uDD04 Refresh", UITheme.BTN_BLUE);
        JButton deleteBtn = UITheme.btn("\uD83D\uDDD1 Delete",  UITheme.BTN_RED);
        JButton clearBtn  = UITheme.btn("\u274C Clear Form",   UITheme.BTN_GRAY);
        JButton backBtn   = UITheme.btn("\u2190 Back",         UITheme.BTN_GRAY);

        toolbar.add(addBtn); toolbar.add(viewBtn);
        toolbar.add(deleteBtn); toolbar.add(clearBtn); toolbar.add(backBtn);

        // ── Table ─────────────────────────────────────────────────────────────
        model = new DefaultTableModel() {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        UITheme.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scroll = new JScrollPane(table);
        UITheme.styleScroll(scroll);

        // Status bar
        JLabel statusBar = new JLabel("  \uD83D\uDCCB Fill in the form above and click Add Asset, or click Refresh to view all assets.", JLabel.LEFT);
        statusBar.setFont(UITheme.fSmall()); statusBar.setForeground(UITheme.TEXT_DIM);
        statusBar.setBackground(UITheme.BG_CARD); statusBar.setOpaque(true);
        statusBar.setBorder(BorderFactory.createEmptyBorder(5,10,5,10));

        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(UITheme.BG_DARK);
        tablePanel.setBorder(BorderFactory.createEmptyBorder(8,14,14,14));
        tablePanel.add(statusBar, BorderLayout.NORTH);
        tablePanel.add(scroll,    BorderLayout.CENTER);

        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(UITheme.BG_DARK);
        center.add(formWrap,   BorderLayout.NORTH);
        center.add(toolbar,    BorderLayout.CENTER);
        center.add(tablePanel, BorderLayout.SOUTH);

        // Give the table more space
        tablePanel.setPreferredSize(new Dimension(0, 280));

        bg.add(center, BorderLayout.CENTER);
        setContentPane(bg);

        // ── Actions ───────────────────────────────────────────────────────────
        addBtn.addActionListener(e    -> addAsset(statusBar));
        viewBtn.addActionListener(e   -> { loadAssets(); statusBar.setText("  \uD83D\uDCCB Showing all assets. Select a row and click Delete to remove it."); });
        deleteBtn.addActionListener(e -> deleteAsset(statusBar));
        clearBtn.addActionListener(e  -> clearForm());
        backBtn.addActionListener(e   -> { dispose(); new DashboardAdmin(adminEmail); });

        loadAssets();
        setVisible(true);
    }

    private JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UITheme.fSmall()); l.setForeground(UITheme.TEXT_DIM);
        return l;
    }

    private void loadSports() {
        try {
            Connection con = DBConnection.getConnection();
            ResultSet rs = con.prepareStatement("SELECT name FROM sports").executeQuery();
            sportBox.removeAllItems();
            while (rs.next()) sportBox.addItem(rs.getString("name"));
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void addAsset(JLabel statusBar) {
        try {
            if (name.getText().trim().isEmpty() || quantity.getText().trim().isEmpty()
                    || location.getText().trim().isEmpty() || academyCode.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "\u26A0 Please fill in all fields!");
                return;
            }
            int qty = Integer.parseInt(quantity.getText().trim());
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO assets (name, quantity, original_quantity, location, academy_code, sport_name) VALUES (?, ?, ?, ?, ?, ?)");
            ps.setString(1, name.getText().trim());
            ps.setInt(2, qty);
            ps.setInt(3, qty);
            ps.setString(4, location.getText().trim());
            ps.setString(5, academyCode.getText().trim());
            ps.setString(6, sportBox.getSelectedItem() != null ? sportBox.getSelectedItem().toString() : "");
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "\u2705 Asset added successfully!");
            clearForm();
            loadAssets();
            statusBar.setText("  \u2705 Asset added. Table refreshed.");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "\u274C Quantity must be a number!");
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void deleteAsset(JLabel statusBar) {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "\u26A0 Please select an asset from the table to delete.");
            return;
        }
        String assetName = model.getValueAt(row, 1).toString();
        int confirm = JOptionPane.showConfirmDialog(this,
            "\uD83D\uDDD1 Delete asset \"" + assetName + "\"?\nThis cannot be undone.",
            "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            int id = Integer.parseInt(model.getValueAt(row, 0).toString());
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement("DELETE FROM assets WHERE id=?");
            ps.setInt(1, id);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "\u2705 Asset deleted.");
            loadAssets();
            statusBar.setText("  \uD83D\uDDD1 Asset \"" + assetName + "\" deleted.");
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void loadAssets() {
        try {
            Connection con = DBConnection.getConnection();
            ResultSet rs = con.prepareStatement("SELECT id, name, quantity, original_quantity, location, academy_code, sport_name FROM assets").executeQuery();
            model.setRowCount(0); model.setColumnCount(0);
            model.addColumn("ID"); model.addColumn("Name");
            model.addColumn("Qty"); model.addColumn("Original Qty");
            model.addColumn("Location"); model.addColumn("Academy"); model.addColumn("Sport");
            while (rs.next())
                model.addRow(new Object[]{
                    rs.getInt("id"), rs.getString("name"),
                    rs.getInt("quantity"), rs.getInt("original_quantity"),
                    rs.getString("location"), rs.getString("academy_code"), rs.getString("sport_name")
                });
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void clearForm() {
        name.setText(""); quantity.setText("");
        location.setText(""); academyCode.setText("");
        if (sportBox.getItemCount() > 0) sportBox.setSelectedIndex(0);
    }
}
