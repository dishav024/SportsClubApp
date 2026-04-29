import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.sql.*;

public class AttendanceScreen extends JFrame {

    JTable table;
    DefaultTableModel model;
    String academyCode;   // null = called from admin (all players); set = coach's academy only

    /** Called from Admin (no filter). */
    public AttendanceScreen() {
        this(null);
    }

    /** Called from Coach — filters players to this academy only. */
    public AttendanceScreen(String academyCode) {
        this.academyCode = academyCode;
        setTitle("Mark Attendance");
        setSize(760, 520);
        setLocationRelativeTo(null);
        setResizable(true);

        JPanel bg = new JPanel(new BorderLayout());
        bg.setBackground(UITheme.BG_DARK);
        bg.add(UITheme.headerPanel("\uD83D\uDCCB", "Mark Attendance",
               "Select players then click Mark Present or Absent"), BorderLayout.NORTH);

        // Non-editable model — status set via buttons only
        model = new DefaultTableModel() {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        UITheme.styleTable(table);
        table.setRowHeight(32);
        table.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);

        // Colour-coded status column
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                setBackground(sel ? UITheme.BTN_BLUE :
                              (row%2==0 ? UITheme.ROW_ODD : UITheme.ROW_EVEN));
                setForeground(UITheme.TEXT_PRIMARY);
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                if (col == 2 && v != null) {
                    if ("PRESENT".equals(v.toString())) setForeground(UITheme.BTN_GREEN);
                    else if ("ABSENT".equals(v.toString())) setForeground(UITheme.BTN_RED);
                }
                return this;
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        UITheme.styleScroll(scroll);

        JLabel hint = new JLabel(
            "  \uD83D\uDEC8 Select one or more players, then use the buttons to mark attendance" +
            (academyCode != null ? "  \u2022  Showing: Academy " + academyCode : "  \u2022  Showing: All players"),
            JLabel.LEFT);
        hint.setFont(UITheme.fSmall()); hint.setForeground(UITheme.ACCENT);
        hint.setBackground(UITheme.BG_CARD); hint.setOpaque(true);
        hint.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));

        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(UITheme.BG_DARK);
        tablePanel.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));
        tablePanel.add(hint,   BorderLayout.NORTH);
        tablePanel.add(scroll, BorderLayout.CENTER);
        bg.add(tablePanel, BorderLayout.CENTER);

        // ── Buttons ───────────────────────────────────────────────────────────
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 10));
        btns.setBackground(UITheme.BG_DARK);

        JButton markPresent = UITheme.btn("\u2705 Mark Present", UITheme.BTN_GREEN);
        JButton markAbsent  = UITheme.btn("\u274C Mark Absent",  UITheme.BTN_RED);
        JButton markAll     = UITheme.btn("\u2714 All Present",  UITheme.BTN_TEAL);
        JButton saveAll     = UITheme.btn("\uD83D\uDCBE Save",   UITheme.BTN_BLUE);
        JButton back        = UITheme.btn("\u2190 Back",         UITheme.BTN_GRAY);

        for (JButton b : new JButton[]{markPresent, markAbsent, markAll, saveAll, back})
            b.setPreferredSize(new Dimension(140, 38));
        btns.add(markPresent); btns.add(markAbsent); btns.add(markAll);
        btns.add(Box.createHorizontalStrut(20));
        btns.add(saveAll); btns.add(back);
        bg.add(btns, BorderLayout.SOUTH);

        setContentPane(bg);

        markPresent.addActionListener(e -> setStatusForSelected("PRESENT"));
        markAbsent .addActionListener(e -> setStatusForSelected("ABSENT"));
        markAll    .addActionListener(e -> {
            for (int r = 0; r < model.getRowCount(); r++) model.setValueAt("PRESENT", r, 2);
        });
        saveAll.addActionListener(e -> saveAttendance());
        back   .addActionListener(e -> dispose());

        loadPlayers();
        setVisible(true);
    }

    private void loadPlayers() {
        try {
            Connection con = DBConnection.getConnection();

            // First fetch today's already-saved records so we can pre-fill status
            java.util.Map<String,String> todayStatus = new java.util.HashMap<>();
            PreparedStatement saved = con.prepareStatement(
                "SELECT player_email, status FROM attendance WHERE date = CURRENT_DATE");
            ResultSet sr = saved.executeQuery();
            while (sr.next())
                todayStatus.put(sr.getString("player_email"), sr.getString("status"));

            PreparedStatement ps;
            if (academyCode != null) {
                ps = con.prepareStatement(
                    "SELECT name, email FROM users WHERE role='PLAYER' AND academy_code=?");
                ps.setString(1, academyCode);
            } else {
                ps = con.prepareStatement(
                    "SELECT name, email FROM users WHERE role='PLAYER'");
            }
            ResultSet rs = ps.executeQuery();
            model.setRowCount(0); model.setColumnCount(0);
            model.addColumn("Name"); model.addColumn("Email"); model.addColumn("Status");
            while (rs.next()) {
                String email = rs.getString("email");
                // Use today's saved status if it exists, default to ABSENT
                String status = todayStatus.getOrDefault(email, "ABSENT");
                model.addRow(new Object[]{rs.getString("name"), email, status});
            }
            if (model.getRowCount() == 0)
                JOptionPane.showMessageDialog(this,
                    "\uD83D\uDCCB No players found" +
                    (academyCode != null ? " for academy " + academyCode : "") + ".");
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void setStatusForSelected(String status) {
        int[] rows = table.getSelectedRows();
        if (rows.length == 0) {
            JOptionPane.showMessageDialog(this, "\u26A0 Select at least one player first.");
            return;
        }
        for (int r : rows) model.setValueAt(status, r, 2);
    }

    /**
     * FIX 1: Uses BATCH INSERT — one executeBatch() call instead of N round-trips.
     * FIX 2: ON CONFLICT (player_email, date) DO UPDATE — prevents duplicate rows
     *         if coach saves attendance twice on the same day; last save wins.
     */
    private void saveAttendance() {
        if (model.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "\u26A0 No players to save!"); return;
        }
        try {
            Connection con = DBConnection.getConnection();
            con.setAutoCommit(false);   // transaction

            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO attendance (player_email, date, status) " +
                "VALUES (?, CURRENT_DATE, ?) " +
                "ON CONFLICT (player_email, date) DO UPDATE SET status = EXCLUDED.status"
            );

            for (int i = 0; i < model.getRowCount(); i++) {
                ps.setString(1, model.getValueAt(i, 1).toString());
                ps.setString(2, model.getValueAt(i, 2).toString());
                ps.addBatch();   // batch — no per-row round-trip
            }

            ps.executeBatch();
            con.commit();
            con.setAutoCommit(true);

            JOptionPane.showMessageDialog(this,
                "\u2705 Attendance saved for " + model.getRowCount() + " player(s)!\n" +
                "(Re-saving today will update existing records, not create duplicates)");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "\u274C Failed to save attendance:\n" + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
}
