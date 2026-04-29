import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.LinkedHashMap;

public class DashboardPlayer extends JFrame {

    JTable table;
    DefaultTableModel model;
    JPanel subBar;
    JTextField searchField;
    javax.swing.Timer autoRefresh;
    String playerEmail;
    Runnable currentLoader = null;

    public DashboardPlayer(String email) {
        this.playerEmail = email;

        String academyCode = fetchAcademyCode(email);
        String[] info      = UITheme.fetchAcademyInfo(academyCode);
        String academyName = info[0];

        setTitle("Player — " + (academyName != null ? academyName : "Dashboard"));
        setSize(1040, 640);
        setLocationRelativeTo(null);
        setResizable(true);
        setMinimumSize(new Dimension(740, 480));

        JPanel bg = new JPanel(new BorderLayout());
        bg.setBackground(UITheme.BG_DARK);

        // ── Header + academy bar ──────────────────────────────────────────────
        JPanel topArea = new JPanel(new BorderLayout());
        topArea.setBackground(UITheme.BG_DARK);
        topArea.add(UITheme.headerPanel("\u26BD", "Player Dashboard",
                "View attendance, schedule, payments & upload videos"), BorderLayout.NORTH);
        topArea.add(UITheme.academyInfoBar(academyName, academyCode), BorderLayout.CENTER);

        // ── Sub-action bar ────────────────────────────────────────────────────
        subBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        subBar.setBackground(UITheme.BG_CARD);
        subBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER_COLOR));
        subBar.setVisible(false);
        topArea.add(subBar, BorderLayout.SOUTH);
        bg.add(topArea, BorderLayout.NORTH);

        // ── Left sidebar ──────────────────────────────────────────────────────
        JPanel sidebar = UITheme.sidebarPanel();
        JButton bAtt   = UITheme.sidebarBtn("\uD83D\uDCCB", "Attend.");
        JButton bSched = UITheme.sidebarBtn("\uD83D\uDCC5", "Schedule");
        JButton bPay   = UITheme.sidebarBtn("\uD83D\uDCB3", "Payments");
        JButton bMedia = UITheme.sidebarBtn("\uD83C\uDFA5", "Media");
        JButton bProf  = UITheme.sidebarBtn("\uD83D\uDC64", "Profile");
        JButton bBack  = UITheme.sidebarBtn("\u2B05", "Back");

        for (JButton b : new JButton[]{bAtt, bSched, bPay, bMedia, bProf})
            sidebar.add(b);
        sidebar.add(Box.createVerticalGlue());
        sidebar.add(bBack);
        bg.add(sidebar, BorderLayout.WEST);

        // ── Table ─────────────────────────────────────────────────────────────
        model = new DefaultTableModel() {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        UITheme.styleTable(table);
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) showRowDetail();
            }
        });
        // Status colour renderer
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                setBackground(sel ? UITheme.BTN_BLUE : (row%2==0 ? UITheme.ROW_ODD : UITheme.ROW_EVEN));
                setForeground(UITheme.TEXT_PRIMARY);
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                if (v != null) {
                    String s = v.toString();
                    if ("PRESENT".equals(s))  setForeground(UITheme.BTN_GREEN);
                    if ("ABSENT".equals(s))   setForeground(UITheme.BTN_RED);
                    if ("APPROVED".equals(s)) setForeground(UITheme.BTN_GREEN);
                    if ("PENDING".equals(s))  setForeground(UITheme.ACCENT);
                    if ("REJECTED".equals(s)) setForeground(UITheme.BTN_RED);
                }
                return this;
            }
        });

        searchField = UITheme.searchBar();
        UITheme.wireSearch(searchField, table, model);

        JScrollPane scroll = new JScrollPane(table);
        UITheme.styleScroll(scroll);

        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(UITheme.BG_DARK);
        tablePanel.setBorder(BorderFactory.createEmptyBorder(0, 6, 8, 12));
        tablePanel.add(UITheme.tableTopBar(searchField, "Double-click any row for full details"), BorderLayout.NORTH);
        tablePanel.add(scroll, BorderLayout.CENTER);

        JLabel hintLbl = new JLabel(
            "  \uD83D\uDCCB Choose a section from the sidebar  \u2022  Double-click row for details  \u2022  \uD83D\uDD04 Auto-refreshes every 30s",
            JLabel.LEFT);
        hintLbl.setFont(UITheme.fSmall()); hintLbl.setForeground(UITheme.TEXT_DIM);
        hintLbl.setBackground(UITheme.BG_CARD); hintLbl.setOpaque(true);
        hintLbl.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        tablePanel.add(hintLbl, BorderLayout.SOUTH);

        bg.add(tablePanel, BorderLayout.CENTER);
        setContentPane(bg);

        // ── Sidebar: Attendance ───────────────────────────────────────────────
        bAtt.addActionListener(e -> {
            UITheme.setSidebarActive(bAtt, bAtt, bSched, bPay, bMedia, bProf);
            currentLoader = this::loadAttendance;
            currentLoader.run();
            showSubBar();   // attendance has no extra sub-actions for player
        });

        // ── Sidebar: Schedule ─────────────────────────────────────────────────
        bSched.addActionListener(e -> {
            UITheme.setSidebarActive(bSched, bAtt, bSched, bPay, bMedia, bProf);
            currentLoader = this::loadSchedule;
            currentLoader.run();
            showSubBar();
        });

        // ── Sidebar: Payments ─────────────────────────────────────────────────
        bPay.addActionListener(e -> {
            UITheme.setSidebarActive(bPay, bAtt, bSched, bPay, bMedia, bProf);
            JButton pay    = UITheme.btn("\uD83D\uDCB3 Pay Fee",       UITheme.BTN_GREEN);
            JButton status = UITheme.btn("\uD83D\uDCCA My Status",     UITheme.BTN_BLUE);
            pay   .addActionListener(x -> new PaymentUpload(playerEmail));
            status.addActionListener(x -> { currentLoader=this::loadPaymentStatus; currentLoader.run(); });
            showSubBar(pay, status);
            // Default: show status immediately
            currentLoader = this::loadPaymentStatus;
            currentLoader.run();
        });

        // ── Sidebar: Media ────────────────────────────────────────────────────
        bMedia.addActionListener(e -> {
            UITheme.setSidebarActive(bMedia, bAtt, bSched, bPay, bMedia, bProf);
            JButton upload   = UITheme.btn("\uD83D\uDCE4 Upload Video", UITheme.BTN_ORANGE);
            JButton feedback = UITheme.btn("\uD83D\uDCAC My Feedback",  UITheme.ACCENT);
            feedback.setForeground(UITheme.BG_DARK);
            upload  .addActionListener(x -> new UploadVideo(playerEmail));
            feedback.addActionListener(x -> { currentLoader=this::loadFeedback; currentLoader.run(); });
            showSubBar(upload, feedback);
            currentLoader = this::loadFeedback;
            currentLoader.run();
        });

        // ── Sidebar: Profile ──────────────────────────────────────────────────
        bProf.addActionListener(e -> {
            UITheme.setSidebarActive(bProf, bAtt, bSched, bPay, bMedia, bProf);
            subBar.setVisible(false);
            new ProfileScreen(playerEmail, "PLAYER");
        });

        bBack.addActionListener(e -> { stopRefresh(); dispose(); new RoleSelection(); });

        // ── Auto-refresh every 30 s ───────────────────────────────────────────
        autoRefresh = new javax.swing.Timer(30_000, e -> {
            if (currentLoader != null) currentLoader.run();
        });
        autoRefresh.start();
        addWindowListener(new WindowAdapter() {
            public void windowClosed(WindowEvent e) { stopRefresh(); }
        });

        setVisible(true);
        SwingUtilities.invokeLater(this::checkFeeStatus);
    }

    private void showSubBar(JButton... buttons) {
        subBar.removeAll();
        for (JButton b : buttons) { b.setPreferredSize(new Dimension(150, 34)); subBar.add(b); }
        subBar.setVisible(buttons.length > 0);
        subBar.revalidate(); subBar.repaint();
    }

    private void stopRefresh() { if (autoRefresh != null) autoRefresh.stop(); }

    private String fetchAcademyCode(String email) {
        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement("SELECT academy_code FROM users WHERE email=?");
            ps.setString(1, email); ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getString("academy_code");
        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }

    private void checkFeeStatus() {
        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps1 = con.prepareStatement("SELECT academy_code FROM users WHERE email=?");
            ps1.setString(1, playerEmail); ResultSet r1 = ps1.executeQuery();
            if (!r1.next()) return;
            String code = r1.getString("academy_code");

            PreparedStatement ps2 = con.prepareStatement("SELECT amount FROM fees WHERE academy_code=?");
            ps2.setString(1, code); ResultSet r2 = ps2.executeQuery();
            if (!r2.next()) return;
            int amount = r2.getInt("amount");

            PreparedStatement ps3 = con.prepareStatement(
                "SELECT id FROM payments WHERE player_email=? AND status IN('PENDING','APPROVED')");
            ps3.setString(1, playerEmail); ResultSet r3 = ps3.executeQuery();
            if (!r3.next()) {
                JOptionPane.showMessageDialog(this,
                    "\u26A0\uFE0F  Fee Reminder\n\n" +
                    "Your monthly academy fee of \u20B9" + amount + " is due.\n" +
                    "Click the  \uD83D\uDCB3 Payments  sidebar section to pay.",
                    "Fee Due", JOptionPane.WARNING_MESSAGE);
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void showRowDetail() {
        int row = table.getSelectedRow(); if (row == -1) return;
        int mr  = table.convertRowIndexToModel(row);
        LinkedHashMap<String, String> fields = new LinkedHashMap<>();
        for (int c = 0; c < model.getColumnCount(); c++)
            fields.put(model.getColumnName(c),
                model.getValueAt(mr, c) != null ? model.getValueAt(mr, c).toString() : "—");
        UITheme.showDetailPopup(this, "Row Details", fields);
    }

    private void loadAttendance() {
        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(
                "SELECT date, status FROM attendance WHERE player_email=? ORDER BY date DESC");
            ps.setString(1, playerEmail); ResultSet rs = ps.executeQuery();
            model.setRowCount(0); model.setColumnCount(0);
            model.addColumn("Date"); model.addColumn("Status");
            while (rs.next())
                model.addRow(new Object[]{rs.getString("date"), rs.getString("status")});
            UITheme.wireSearch(searchField, table, model);
            if (model.getRowCount() == 0)
                JOptionPane.showMessageDialog(this, "\uD83D\uDCCB No attendance records yet.");
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void loadSchedule() {
        try {
            Connection con = DBConnection.getConnection();
            ResultSet rs = con.prepareStatement(
                "SELECT coach_email, sport_name, session_date, time_slot, venue, description " +
                "FROM objectives ORDER BY session_date DESC"
            ).executeQuery();
            model.setRowCount(0); model.setColumnCount(0);
            model.addColumn("Coach"); model.addColumn("Sport");
            model.addColumn("Date"); model.addColumn("Time");
            model.addColumn("Venue"); model.addColumn("Description");
            int count = 0;
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("coach_email"), rs.getString("sport_name"),
                    rs.getString("session_date"), rs.getString("time_slot"),
                    rs.getString("venue"), rs.getString("description")
                });
                count++;
            }
            UITheme.wireSearch(searchField, table, model);
            if (count == 0)
                JOptionPane.showMessageDialog(this, "\uD83D\uDCC5 No schedules posted yet.");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "\u274C Error: " + e.getMessage()); e.printStackTrace();
        }
    }

    private void loadPaymentStatus() {
        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(
                "SELECT transaction_id, status FROM payments WHERE player_email=? ORDER BY id DESC");
            ps.setString(1, playerEmail); ResultSet rs = ps.executeQuery();
            model.setRowCount(0); model.setColumnCount(0);
            model.addColumn("Transaction ID"); model.addColumn("Status");
            while (rs.next())
                model.addRow(new Object[]{rs.getString("transaction_id"), rs.getString("status")});
            UITheme.wireSearch(searchField, table, model);
            if (model.getRowCount() == 0)
                JOptionPane.showMessageDialog(this, "\uD83D\uDCB3 No payments found.");
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void loadFeedback() {
        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(
                "SELECT video_path, comment FROM videos WHERE player_email=?");
            ps.setString(1, playerEmail); ResultSet rs = ps.executeQuery();
            model.setRowCount(0); model.setColumnCount(0);
            model.addColumn("Video File"); model.addColumn("Coach Feedback");
            int count = 0;
            while (rs.next()) {
                String c = rs.getString("comment");
                model.addRow(new Object[]{
                    rs.getString("video_path"),
                    (c != null && !c.isEmpty()) ? c : "No comment yet"
                });
                count++;
            }
            UITheme.wireSearch(searchField, table, model);
            if (count == 0)
                JOptionPane.showMessageDialog(this, "\uD83C\uDFA5 No videos uploaded yet.");
        } catch (Exception e) { e.printStackTrace(); }
    }
}
