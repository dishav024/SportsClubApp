import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;

public class UploadObjective extends JFrame {

    JTextField sport, sessionDate, time, venue;
    JTextArea description;
    String coachEmail;
    DashboardCoach parentDashboard;   // to refresh after save

    public UploadObjective(String email, DashboardCoach parent) {
        this.coachEmail = email;
        this.parentDashboard = parent;

        setTitle("Post Training Schedule");
        setSize(500, 540);
        setLocationRelativeTo(null);
        setResizable(true);  // ✅

        JPanel bg = new JPanel(new BorderLayout());
        bg.setBackground(UITheme.BG_DARK);
        bg.add(UITheme.headerPanel("\uD83D\uDCCB", "Post Schedule",
               "Post training schedule and objectives for players"), BorderLayout.NORTH);

        sport       = UITheme.field();
        sessionDate = UITheme.field();
        sessionDate.setText(LocalDate.now().toString());
        time        = UITheme.field();
        venue       = UITheme.field();
        description = UITheme.textArea();

        JPanel form = UITheme.cardPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        gbc.insets = new Insets(4,0,4,0); gbc.gridx = 0;

        Object[][] rows = {
            {"\u26BD  Sport Name",                         sport},
            {"\uD83D\uDCC5  Session Date  (YYYY-MM-DD)",   sessionDate},
            {"\u23F0  Time Slot  (e.g. 08:00-10:00 AM)",  time},
            {"\uD83D\uDCCD  Venue",                        venue}
        };
        for (int i = 0; i < rows.length; i++) {
            JLabel lbl = new JLabel((String) rows[i][0]);
            lbl.setFont(UITheme.fSmall()); lbl.setForeground(UITheme.TEXT_DIM);
            lbl.setBorder(BorderFactory.createEmptyBorder(6,2,0,0));
            gbc.gridy = i*2;   form.add(lbl,                     gbc);
            gbc.gridy = i*2+1; form.add((JComponent) rows[i][1], gbc);
        }

        JLabel dl = new JLabel("\uD83D\uDCDD  Description / Objectives (optional)");
        dl.setFont(UITheme.fSmall()); dl.setForeground(UITheme.TEXT_DIM);
        dl.setBorder(BorderFactory.createEmptyBorder(8,2,2,0));
        gbc.gridy = 8; form.add(dl, gbc);

        JScrollPane ds = new JScrollPane(description);
        ds.setPreferredSize(new Dimension(0,80)); UITheme.styleScroll(ds);
        gbc.gridy = 9; form.add(ds, gbc);

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setBackground(UITheme.BG_DARK);
        wrap.setBorder(BorderFactory.createEmptyBorder(14,26,10,26));
        wrap.add(form, BorderLayout.CENTER);

        JButton back   = UITheme.btn("\u2190 Back",          UITheme.BTN_GRAY);
        JButton upload = UITheme.btn("\uD83D\uDCE4 Publish", UITheme.BTN_TEAL);
        back.setPreferredSize(new Dimension(0,42));
        upload.setPreferredSize(new Dimension(0,42));
        JPanel btns = new JPanel(new GridLayout(1,2,12,0));
        btns.setBackground(UITheme.BG_DARK);
        btns.setBorder(BorderFactory.createEmptyBorder(0,26,22,26));
        btns.add(back); btns.add(upload);

        bg.add(wrap, BorderLayout.CENTER);
        bg.add(btns, BorderLayout.SOUTH);
        setContentPane(bg);

        upload.addActionListener(e -> saveObjective());
        back.addActionListener(e   -> dispose());
        setVisible(true);
    }

    private void saveObjective() {
        String sportVal = sport.getText().trim();
        String dateVal  = sessionDate.getText().trim();
        String timeVal  = time.getText().trim();
        String venueVal = venue.getText().trim();
        String descVal  = description.getText().trim();

        if (sportVal.isEmpty())  { JOptionPane.showMessageDialog(this, "\u26A0 Sport is required."); return; }
        if (dateVal.isEmpty())   { JOptionPane.showMessageDialog(this, "\u26A0 Date is required."); return; }
        if (!dateVal.matches("\\d{4}-\\d{2}-\\d{2}")) {
            JOptionPane.showMessageDialog(this, "\u274C Use format YYYY-MM-DD"); return; }
        if (timeVal.isEmpty())   { JOptionPane.showMessageDialog(this, "\u26A0 Time slot is required."); return; }
        if (venueVal.isEmpty())  { JOptionPane.showMessageDialog(this, "\u26A0 Venue is required."); return; }

        try {
            Connection con = DBConnection.getConnection();

            // ── Clash check BEFORE saving ─────────────────────────────────────
            PreparedStatement chk = con.prepareStatement(
                "SELECT coach_email FROM objectives " +
                "WHERE session_date=?::date AND time_slot=? AND coach_email!=?");
            chk.setString(1, dateVal); chk.setString(2, timeVal); chk.setString(3, coachEmail);
            ResultSet clashRs = chk.executeQuery();

            StringBuilder clashList = new StringBuilder();
            while (clashRs.next())
                clashList.append("  \u2022 ").append(clashRs.getString("coach_email")).append("\n");

            // ── INSERT ────────────────────────────────────────────────────────
            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO objectives(coach_email,sport_name,session_date,time_slot,venue,description) " +
                "VALUES(?,?,?,?,?,?)");
            ps.setString(1, coachEmail); ps.setString(2, sportVal);
            ps.setDate(3, java.sql.Date.valueOf(dateVal));
            ps.setString(4, timeVal); ps.setString(5, venueVal); ps.setString(6, descVal);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this,
                "\u2705 Schedule published!\n" + sportVal + "  \u2022  " + dateVal + "  \u2022  " + venueVal);

            // ── Notify coach of clash AFTER successful save ───────────────────
            if (clashList.length() > 0) {
                UITheme.showClashAlert(this,
                    "Your schedule was saved, but it clashes with another coach:\n\n" +
                    clashList + "\nDate: " + dateVal + "   Time: " + timeVal +
                    "\n\nPlease coordinate with the other coach or change the time.");
            }

            sport.setText(""); time.setText(""); venue.setText(""); description.setText("");
            sessionDate.setText(LocalDate.now().toString());

            // Refresh parent dashboard schedule view
            if (parentDashboard != null) parentDashboard.loadMySchedules();

        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this,
                "\u274C \"" + dateVal + "\" is not a valid date.", "Invalid Date", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "\u274C DB Error:\n" + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
}
