import javax.swing.*;
import java.awt.*;
import java.sql.*;

/**
 * Admin analytics / stats dashboard.
 * Shows: player count, coach count, attendance %, revenue collected vs outstanding.
 */
public class AnalyticsScreen extends JFrame {

    private final String adminEmail;

    public AnalyticsScreen(String adminEmail) {
        this.adminEmail = adminEmail;
        setTitle("Analytics & Reports");
        setSize(720, 560);
        setLocationRelativeTo(null);
        setResizable(true);
        setMinimumSize(new Dimension(540, 440));

        JPanel bg = new JPanel(new BorderLayout());
        bg.setBackground(UITheme.BG_DARK);
        bg.add(UITheme.headerPanel("\uD83D\uDCCA", "Analytics", "Academy performance overview"), BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(2, 3, 14, 14));
        grid.setBackground(UITheme.BG_DARK);
        grid.setBorder(BorderFactory.createEmptyBorder(20, 20, 14, 20));

        // Load all stats
        int[] players      = {0};
        int[] coaches      = {0};
        int[] sports       = {0};
        double[] attPct    = {0};
        int[] feeCollected = {0};
        int[] feeOutstand  = {0};

        try {
            String[] info = UITheme.fetchAcademyInfoByOwner(adminEmail);
            String code = info[1];
            Connection con = DBConnection.getConnection();

            PreparedStatement ps;

            // Player count
            ps = con.prepareStatement("SELECT COUNT(*) FROM users WHERE role='PLAYER' AND academy_code=?");
            ps.setString(1,code); ResultSet rs=ps.executeQuery(); if(rs.next()) players[0]=rs.getInt(1);

            // Coach count
            ps = con.prepareStatement("SELECT COUNT(*) FROM users WHERE role='COACH' AND academy_code=?");
            ps.setString(1,code); rs=ps.executeQuery(); if(rs.next()) coaches[0]=rs.getInt(1);

            // Sports count
            ps = con.prepareStatement("SELECT COUNT(*) FROM sports WHERE academy_code=?");
            ps.setString(1,code); rs=ps.executeQuery(); if(rs.next()) sports[0]=rs.getInt(1);

            // Attendance % (last 30 days)
            ps = con.prepareStatement(
                "SELECT COUNT(*) FILTER (WHERE status='PRESENT') AS present, COUNT(*) AS total " +
                "FROM attendance a JOIN users u ON u.email=a.player_email " +
                "WHERE u.academy_code=? AND a.date >= CURRENT_DATE - INTERVAL '30 days'");
            ps.setString(1,code); rs=ps.executeQuery();
            if(rs.next()) {
                int tot=rs.getInt("total");
                attPct[0] = tot>0 ? (rs.getInt("present")*100.0/tot) : 0;
            }

            // Revenue: approved payments
            ps = con.prepareStatement(
                "SELECT COALESCE(SUM(f.amount),0) FROM payments p " +
                "JOIN users u ON u.email=p.player_email " +
                "JOIN fees f ON f.academy_code=u.academy_code " +
                "WHERE u.academy_code=? AND p.status='APPROVED'");
            ps.setString(1,code); rs=ps.executeQuery(); if(rs.next()) feeCollected[0]=rs.getInt(1);

            // Outstanding: players with no approved payment
            ps = con.prepareStatement(
                "SELECT COALESCE(SUM(f.amount),0) FROM users u " +
                "LEFT JOIN fees f ON f.academy_code=u.academy_code " +
                "WHERE u.role='PLAYER' AND u.academy_code=? " +
                "AND NOT EXISTS (SELECT 1 FROM payments p WHERE p.player_email=u.email AND p.status='APPROVED')");
            ps.setString(1,code); rs=ps.executeQuery(); if(rs.next()) feeOutstand[0]=rs.getInt(1);

        } catch (Exception e) { e.printStackTrace(); }

        // Build stat cards
        grid.add(statCard("\uD83D\uDC64", "Players",             String.valueOf(players[0]),   UITheme.BTN_BLUE));
        grid.add(statCard("\uD83C\uDF3F", "Coaches",             String.valueOf(coaches[0]),   UITheme.BTN_TEAL));
        grid.add(statCard("\u26BD",       "Sports",              String.valueOf(sports[0]),    UITheme.BTN_PURPLE));
        grid.add(statCard("\uD83D\uDCCB", "Attendance (30d)",    String.format("%.1f%%",attPct[0]),
                          attPct[0]>=75 ? UITheme.BTN_GREEN : UITheme.BTN_ORANGE));
        grid.add(statCard("\uD83D\uDCB0", "Fee Collected (\u20B9)", String.format("%,d",feeCollected[0]), UITheme.BTN_GREEN));
        grid.add(statCard("\u26A0",       "Outstanding (\u20B9)", String.format("%,d",feeOutstand[0]),
                          feeOutstand[0]>0 ? UITheme.BTN_RED : UITheme.BTN_GREEN));

        // Attendance bar chart (last 7 days)
        JPanel chartPanel = buildAttendanceChart(adminEmail);

        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 10));
        south.setBackground(UITheme.BG_DARK);
        JButton close = UITheme.btn("\u2190 Close", UITheme.BTN_GRAY);
        close.addActionListener(e -> dispose());
        south.add(close);

        bg.add(grid,        BorderLayout.CENTER);
        bg.add(chartPanel,  BorderLayout.SOUTH);
        bg.add(south, BorderLayout.SOUTH);

        // Stack chart above close button
        JPanel bottomArea = new JPanel(new BorderLayout());
        bottomArea.setBackground(UITheme.BG_DARK);
        bottomArea.add(chartPanel, BorderLayout.CENTER);
        bottomArea.add(south,      BorderLayout.SOUTH);
        bg.add(bottomArea, BorderLayout.SOUTH);
        bg.remove(south); // re-added inside bottomArea

        setContentPane(bg);
        setVisible(true);
    }

    private JPanel statCard(String icon, String label, String value, Color accent) {
        JPanel card = new JPanel(new BorderLayout(0,6)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp=new GradientPaint(0,0,UITheme.BG_PANEL,0,getHeight(),UITheme.BG_CARD);
                g2.setPaint(gp); g2.fillRoundRect(0,0,getWidth(),getHeight(),14,14);
                // accent top bar
                g2.setColor(accent); g2.fillRoundRect(0,0,getWidth(),5,4,4);
                // border
                g2.setColor(UITheme.BORDER_COLOR); g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,14,14);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(14,16,14,16));

        JLabel ic=new JLabel(icon, JLabel.CENTER);
        ic.setFont(new Font("Segoe UI Emoji",Font.PLAIN,28));

        JLabel val=new JLabel(value, JLabel.CENTER);
        val.setFont(new Font("Segoe UI",Font.BOLD,26)); val.setForeground(UITheme.TEXT_PRIMARY);

        JLabel lbl=new JLabel(label, JLabel.CENTER);
        lbl.setFont(UITheme.fSmall()); lbl.setForeground(UITheme.TEXT_DIM);

        card.add(ic,  BorderLayout.NORTH);
        card.add(val, BorderLayout.CENTER);
        card.add(lbl, BorderLayout.SOUTH);
        return card;
    }

    /** Simple 7-day attendance bar chart using Swing painting. */
    private JPanel buildAttendanceChart(String adminEmail) {
        // Fetch last 7 days present/total counts
        int[] present = new int[7];
        int[] total   = new int[7];
        String[] labels = new String[7];
        try {
            String[] info = UITheme.fetchAcademyInfoByOwner(adminEmail);
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(
                "SELECT a.date, " +
                "COUNT(*) FILTER (WHERE a.status='PRESENT') AS pres, COUNT(*) AS tot " +
                "FROM attendance a JOIN users u ON u.email=a.player_email " +
                "WHERE u.academy_code=? AND a.date >= CURRENT_DATE - 6 " +
                "GROUP BY a.date ORDER BY a.date");
            ps.setString(1, info[1]);
            ResultSet rs = ps.executeQuery();
            int idx=0;
            while (rs.next() && idx<7) {
                present[idx]=rs.getInt("pres"); total[idx]=rs.getInt("tot");
                labels[idx]=rs.getString("date").substring(5); // MM-DD
                idx++;
            }
        } catch (Exception e) { e.printStackTrace(); }

        final int[] pArr=present, tArr=total; final String[] lArr=labels;
        JPanel chart = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UITheme.BG_PANEL); g2.fillRect(0,0,getWidth(),getHeight());

                int padL=40, padB=30, padT=12, padR=14;
                int chartW=getWidth()-padL-padR, chartH=getHeight()-padB-padT;
                int n=7;
                int barW=Math.max(10, chartW/n-8);

                // Axis
                g2.setColor(UITheme.BORDER_COLOR);
                g2.drawLine(padL,padT,padL,padT+chartH);
                g2.drawLine(padL,padT+chartH,padL+chartW,padT+chartH);

                for (int i=0;i<n;i++) {
                    int x = padL + i*(chartW/n) + (chartW/n-barW)/2;
                    int maxH = chartH-4;
                    // Total bar (gray)
                    if (tArr[i]>0) {
                        g2.setColor(UITheme.BTN_GRAY);
                        g2.fillRoundRect(x, padT+4, barW, maxH, 4,4);
                        // Present bar (green)
                        int ph = (int)(maxH*(pArr[i]/(double)tArr[i]));
                        g2.setColor(UITheme.BTN_GREEN);
                        g2.fillRoundRect(x, padT+4+maxH-ph, barW, ph, 4,4);
                    }
                    // Day label
                    g2.setColor(UITheme.TEXT_DIM);
                    g2.setFont(UITheme.fSmall());
                    String lbl = lArr[i]!=null ? lArr[i] : "";
                    g2.drawString(lbl, x+(barW-g2.getFontMetrics().stringWidth(lbl))/2,
                                  padT+chartH+18);
                }

                // Y-axis label
                g2.setColor(UITheme.TEXT_DIM); g2.setFont(UITheme.fSmall());
                g2.drawString("Players", 2, padT+chartH/2);

                // Legend
                g2.setColor(UITheme.BTN_GREEN); g2.fillRect(padL+chartW-80,padT,10,10);
                g2.setColor(UITheme.TEXT_DIM);  g2.drawString("Present",padL+chartW-66,padT+10);
                g2.setColor(UITheme.BTN_GRAY);  g2.fillRect(padL+chartW-80,padT+14,10,10);
                g2.setColor(UITheme.TEXT_DIM);  g2.drawString("Total",  padL+chartW-66,padT+24);

                g2.dispose();
            }
        };
        chart.setPreferredSize(new Dimension(0,160));
        chart.setBackground(UITheme.BG_PANEL);
        chart.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1,0,0,0,UITheme.BORDER_COLOR),
            BorderFactory.createEmptyBorder(8,14,8,14)));
        return chart;
    }
}
