import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.io.File;
import java.util.*;

public class DashboardAdmin extends JFrame {

    JTable table;
    DefaultTableModel model;
    JPanel subBar;          // dynamic sub-action bar
    JTextField searchField;
    javax.swing.Timer autoRefresh;
    String adminEmail;
    String academyCode;
    Set<Integer> clashRows = new HashSet<>();
    Runnable currentLoader = null;   // tracks what's loaded for auto-refresh

    // Payment action buttons (shown only in Payments view)
    JButton approve, reject, viewImage;
    JButton deleteScheduleBtn;

    public DashboardAdmin(String email) {
        this.adminEmail  = email;
        String[] info    = UITheme.fetchAcademyInfoByOwner(email);
        String aName     = info[0];
        this.academyCode = info[1];

        setTitle("Admin — " + (aName!=null?aName:"Dashboard"));
        setSize(1080, 660);
        setLocationRelativeTo(null);
        setResizable(true);
        setMinimumSize(new Dimension(800,520));

        JPanel bg = new JPanel(new BorderLayout());
        bg.setBackground(UITheme.BG_DARK);

        // ── Header ───────────────────────────────────────────────────────────
        JPanel topArea = new JPanel(new BorderLayout());
        topArea.setBackground(UITheme.BG_DARK);
        topArea.add(UITheme.headerPanel("\uD83D\uDEE1","Admin Dashboard",
            "Manage your academy"), BorderLayout.NORTH);
        topArea.add(UITheme.academyInfoBar(aName, academyCode), BorderLayout.CENTER);

        // ── Sub-action bar (dynamic, hidden until section selected) ──────────
        approve          = UITheme.btn("\u2705 Approve",       UITheme.BTN_GREEN);
        reject           = UITheme.btn("\u274C Reject",         UITheme.BTN_RED);
        viewImage        = UITheme.btn("\uD83D\uDDBC Screenshot",UITheme.BTN_TEAL);
        deleteScheduleBtn= UITheme.btn("\uD83D\uDDD1 Delete",   UITheme.BTN_RED);

        subBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        subBar.setBackground(UITheme.BG_CARD);
        subBar.setBorder(BorderFactory.createMatteBorder(0,0,1,0,UITheme.BORDER_COLOR));
        subBar.setVisible(false);
        topArea.add(subBar, BorderLayout.SOUTH);
        bg.add(topArea, BorderLayout.NORTH);

        // ── Left sidebar ──────────────────────────────────────────────────────
        JPanel sidebar = UITheme.sidebarPanel();
        JButton bPeople   = UITheme.sidebarBtn("\uD83D\uDC65","People");
        JButton bPayments = UITheme.sidebarBtn("\uD83D\uDCB3","Payments");
        JButton bSchedule = UITheme.sidebarBtn("\uD83D\uDCC5","Schedule");
        JButton bAssets   = UITheme.sidebarBtn("\uD83D\uDCE6","Assets");
        JButton bAnalytic = UITheme.sidebarBtn("\uD83D\uDCCA","Analytics");
        JButton bProfile  = UITheme.sidebarBtn("\uD83D\uDC64","Profile");
        JButton bBack     = UITheme.sidebarBtn("\u2B05","Back");
        bBack.putClientProperty("active", false);

        for (JButton b : new JButton[]{bPeople,bPayments,bSchedule,bAssets,bAnalytic,bProfile})
            sidebar.add(b);
        sidebar.add(Box.createVerticalGlue());
        sidebar.add(bBack);
        bg.add(sidebar, BorderLayout.WEST);

        // ── Table + search ────────────────────────────────────────────────────
        model = new DefaultTableModel() {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        UITheme.styleTable(table);
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { if(e.getClickCount()==2) showRowDetail(); }
        });

        searchField = UITheme.searchBar();
        UITheme.wireSearch(searchField, table, model);

        JScrollPane scroll = new JScrollPane(table);
        UITheme.styleScroll(scroll);

        JLabel hintLbl = new JLabel(
            "  \uD83D\uDCCB Choose a section from the sidebar  \u2022  Double-click a row for full details  \u2022  \uD83D\uDD04 Auto-refreshes every 30s",
            JLabel.LEFT);
        hintLbl.setFont(UITheme.fSmall()); hintLbl.setForeground(UITheme.TEXT_DIM);
        hintLbl.setBackground(UITheme.BG_CARD); hintLbl.setOpaque(true);
        hintLbl.setBorder(BorderFactory.createEmptyBorder(5,10,5,10));

        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(UITheme.BG_DARK);
        tablePanel.setBorder(BorderFactory.createEmptyBorder(0,6,8,12));
        tablePanel.add(UITheme.tableTopBar(searchField, "Double-click any row for full details"), BorderLayout.NORTH);
        tablePanel.add(scroll, BorderLayout.CENTER);
        tablePanel.add(hintLbl, BorderLayout.SOUTH);
        bg.add(tablePanel, BorderLayout.CENTER);

        setContentPane(bg);

        // ── Sidebar: People ───────────────────────────────────────────────────
        bPeople.addActionListener(e -> {
            UITheme.setSidebarActive(bPeople,bPeople,bPayments,bSchedule,bAssets,bAnalytic,bProfile);
            JButton p=UITheme.btn("\uD83D\uDC64 Players",UITheme.BTN_BLUE);
            JButton c=UITheme.btn("\uD83C\uDF3F Coaches",UITheme.BTN_TEAL);
            JButton mark=UITheme.btn("\uD83D\uDCCB Mark Today",UITheme.BTN_PURPLE);
            JButton viewAtt=UITheme.btn("\uD83D\uDCC4 View Records",UITheme.BTN_TEAL);
            p.addActionListener(x->{ currentLoader=()->loadUsers("PLAYER"); currentLoader.run(); });
            c.addActionListener(x->{ currentLoader=()->loadUsers("COACH");  currentLoader.run(); });
            mark.addActionListener(x->new AttendanceScreen());
            viewAtt.addActionListener(x->{ currentLoader=this::loadAttendanceRecords; currentLoader.run(); });
            showSubBar(p,c,mark,viewAtt);
        });

        // ── Sidebar: Payments ─────────────────────────────────────────────────
        bPayments.addActionListener(e -> {
            UITheme.setSidebarActive(bPayments,bPeople,bPayments,bSchedule,bAssets,bAnalytic,bProfile);
            JButton all=UITheme.btn("\uD83D\uDCB3 All Payments",UITheme.BTN_GREEN);
            JButton unpaid=UITheme.btn("\u26A0 Unpaid",         UITheme.BTN_RED);
            JButton fee=UITheme.btn("\uD83D\uDCB0 Set Fee",      UITheme.BTN_ORANGE);
            all.addActionListener(x->{ currentLoader=this::loadPayments; currentLoader.run(); });
            unpaid.addActionListener(x->{ currentLoader=this::loadUnpaidPlayers; currentLoader.run(); });
            fee.addActionListener(x->new SetFeeScreen());
            showSubBar(all,unpaid,fee,approve,reject,viewImage);
        });

        // ── Sidebar: Schedules ────────────────────────────────────────────────
        bSchedule.addActionListener(e -> {
            UITheme.setSidebarActive(bSchedule,bPeople,bPayments,bSchedule,bAssets,bAnalytic,bProfile);
            JButton view=UITheme.btn("\uD83D\uDCC5 View All", UITheme.BTN_BLUE);
            view.addActionListener(x->{ currentLoader=this::loadAllSchedules; currentLoader.run(); });
            showSubBar(view, deleteScheduleBtn);
        });

        // ── Sidebar: Assets ───────────────────────────────────────────────────
        bAssets.addActionListener(e -> {
            UITheme.setSidebarActive(bAssets,bPeople,bPayments,bSchedule,bAssets,bAnalytic,bProfile);
            JButton mgmt=UITheme.btn("\uD83D\uDCE6 Manage Assets",UITheme.BTN_GRAY);
            JButton sport=UITheme.btn("\u26BD Add Sport",          UITheme.ACCENT);
            sport.setForeground(UITheme.BG_DARK);
            mgmt.addActionListener(x->new AssetManagement(adminEmail));
            sport.addActionListener(x->new AddSport());
            showSubBar(mgmt,sport);
            subBar.setVisible(true);
        });

        // ── Sidebar: Analytics ────────────────────────────────────────────────
        bAnalytic.addActionListener(e -> {
            UITheme.setSidebarActive(bAnalytic,bPeople,bPayments,bSchedule,bAssets,bAnalytic,bProfile);
            subBar.setVisible(false);
            new AnalyticsScreen(adminEmail);
        });

        // ── Sidebar: Profile ──────────────────────────────────────────────────
        bProfile.addActionListener(e -> {
            UITheme.setSidebarActive(bProfile,bPeople,bPayments,bSchedule,bAssets,bAnalytic,bProfile);
            subBar.setVisible(false);
            new ProfileScreen(adminEmail,"OWNER");
        });

        bBack.addActionListener(e -> { stopRefresh(); dispose(); new RoleSelection(); });

        // Payment action buttons
        approve.addActionListener(e   -> updatePaymentStatus("APPROVED"));
        reject.addActionListener(e    -> updatePaymentStatus("REJECTED"));
        viewImage.addActionListener(e -> openImage());
        deleteScheduleBtn.addActionListener(e -> deleteSchedule());

        // ── Auto-refresh every 30 s ───────────────────────────────────────────
        autoRefresh = new javax.swing.Timer(30_000, e -> { if(currentLoader!=null) currentLoader.run(); });
        autoRefresh.start();
        addWindowListener(new WindowAdapter(){ public void windowClosed(WindowEvent e){ stopRefresh(); } });

        setVisible(true);
    }

    private void showSubBar(JButton... buttons) {
        subBar.removeAll();
        for (JButton b : buttons) { b.setPreferredSize(new Dimension(140,34)); subBar.add(b); }
        subBar.setVisible(true);
        subBar.revalidate(); subBar.repaint();
    }

    private void stopRefresh() { if(autoRefresh!=null) autoRefresh.stop(); }

    // ── Data loaders ──────────────────────────────────────────────────────────
    // Shows all attendance records across every player — admin gets the full picture
    private void loadAttendanceRecords() {
        try {
            Connection con = DBConnection.getConnection();
            ResultSet rs = con.prepareStatement(
                "SELECT a.player_email, u.name, a.date, a.status " +
                "FROM attendance a JOIN users u ON u.email=a.player_email " +
                "ORDER BY a.date DESC, u.name"
            ).executeQuery();
            model.setRowCount(0); model.setColumnCount(0);
            model.addColumn("Player Email"); model.addColumn("Name");
            model.addColumn("Date"); model.addColumn("Status");
            int count = 0;
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("player_email"), rs.getString("name"),
                    rs.getString("date"), rs.getString("status")
                });
                count++;
            }
            UITheme.styleTable(table);
            UITheme.wireSearch(searchField, table, model);
            approve.setVisible(false); reject.setVisible(false);
            viewImage.setVisible(false); deleteScheduleBtn.setVisible(false);
            if (count == 0)
                JOptionPane.showMessageDialog(this, "\uD83D\uDCCB No attendance records found yet.");
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void loadUsers(String role) {
        try {
            Connection con=DBConnection.getConnection();
            PreparedStatement ps=con.prepareStatement(
                "SELECT name,email,phone,academy_code FROM users WHERE role=?");
            ps.setString(1,role); ResultSet rs=ps.executeQuery();
            model.setRowCount(0); model.setColumnCount(0);
            model.addColumn("Name"); model.addColumn("Email");
            model.addColumn("Phone"); model.addColumn("Academy");
            while(rs.next()) model.addRow(new Object[]{
                rs.getString("name"),rs.getString("email"),
                rs.getString("phone"),rs.getString("academy_code")});
            UITheme.styleTable(table);
            approve.setVisible(false); reject.setVisible(false);
            viewImage.setVisible(false); deleteScheduleBtn.setVisible(false);
        } catch(Exception e){ e.printStackTrace(); }
    }

    private void loadPayments() {
        try {
            Connection con=DBConnection.getConnection();
            ResultSet rs=con.prepareStatement(
                "SELECT id,player_email,transaction_id,screenshot_path,status FROM payments ORDER BY id DESC"
            ).executeQuery();
            model.setRowCount(0); model.setColumnCount(0);
            model.addColumn("ID"); model.addColumn("Player Email");
            model.addColumn("Txn ID"); model.addColumn("Screenshot"); model.addColumn("Status");
            while(rs.next()) model.addRow(new Object[]{
                rs.getInt("id"),rs.getString("player_email"),
                rs.getString("transaction_id"),rs.getString("screenshot_path"),rs.getString("status")});
            UITheme.styleTable(table);
            approve.setVisible(true); reject.setVisible(true);
            viewImage.setVisible(true); deleteScheduleBtn.setVisible(false);
        } catch(Exception e){ e.printStackTrace(); }
    }

    private void loadUnpaidPlayers() {
        try {
            Connection con=DBConnection.getConnection();
            ResultSet rs=con.prepareStatement(
                "SELECT u.name,u.email,u.academy_code,COALESCE(f.amount,0) AS fee_due " +
                "FROM users u LEFT JOIN fees f ON f.academy_code=u.academy_code " +
                "WHERE u.role='PLAYER' AND NOT EXISTS(" +
                "  SELECT 1 FROM payments p WHERE p.player_email=u.email AND p.status IN('PENDING','APPROVED'))"
            ).executeQuery();
            model.setRowCount(0); model.setColumnCount(0);
            model.addColumn("Name"); model.addColumn("Email");
            model.addColumn("Academy"); model.addColumn("Fee Due (\u20B9)");
            int count=0;
            while(rs.next()){ model.addRow(new Object[]{
                rs.getString("name"),rs.getString("email"),
                rs.getString("academy_code"),rs.getInt("fee_due")}); count++; }
            UITheme.styleTable(table);
            approve.setVisible(false); reject.setVisible(false);
            viewImage.setVisible(false); deleteScheduleBtn.setVisible(false);
            if(count==0) JOptionPane.showMessageDialog(this,"\u2705 All players have paid!");
        } catch(Exception e){ e.printStackTrace(); }
    }

    private void loadAllSchedules() {
        try {
            Connection con=DBConnection.getConnection();
            ResultSet rs=con.prepareStatement(
                "SELECT id,coach_email,sport_name,session_date,time_slot,venue,description " +
                "FROM objectives ORDER BY session_date DESC,time_slot").executeQuery();
            model.setRowCount(0); model.setColumnCount(0);
            model.addColumn("ID"); model.addColumn("Coach");
            model.addColumn("Sport"); model.addColumn("Date");
            model.addColumn("Time"); model.addColumn("Venue"); model.addColumn("Description");
            java.util.List<Object[]> rows=new ArrayList<>();
            while(rs.next()) rows.add(new Object[]{
                rs.getInt("id"),rs.getString("coach_email"),rs.getString("sport_name"),
                rs.getString("session_date"),rs.getString("time_slot"),
                rs.getString("venue"),rs.getString("description")});
            // Clash detection
            clashRows=new HashSet<>();
            for(int i=0;i<rows.size();i++) for(int j=i+1;j<rows.size();j++) {
                if(safeEq(rows.get(i)[3],rows.get(j)[3]) && safeEq(rows.get(i)[4],rows.get(j)[4])
                        && !safeEq(rows.get(i)[1],rows.get(j)[1])) {
                    clashRows.add(i); clashRows.add(j); } }
            for(Object[] r:rows) model.addRow(r);
            UITheme.styleTableWithClash(table,clashRows);
            deleteScheduleBtn.setVisible(true);
            approve.setVisible(false); reject.setVisible(false); viewImage.setVisible(false);
            if(!clashRows.isEmpty()){
                StringBuilder sb=new StringBuilder("Overlapping date + time slot:\n\n");
                for(int idx:clashRows) sb.append("  \u2022 ").append(rows.get(idx)[1])
                    .append("  [").append(rows.get(idx)[3]).append(" ").append(rows.get(idx)[4]).append("]\n");
                UITheme.showClashAlert(this,sb.toString());
            }
        } catch(Exception e){ JOptionPane.showMessageDialog(this,"\u274C "+e.getMessage()); e.printStackTrace(); }
    }

    private boolean safeEq(Object a,Object b){ return a!=null&&b!=null&&a.toString().equalsIgnoreCase(b.toString()); }

    private void deleteSchedule(){
        int row=table.getSelectedRow(); if(row==-1){JOptionPane.showMessageDialog(this,"\u26A0 Select a row first.");return;}
        int mr=table.convertRowIndexToModel(row);
        int id=Integer.parseInt(model.getValueAt(mr,0).toString());
        if(JOptionPane.showConfirmDialog(this,"\uD83D\uDDD1 Delete this schedule?","Confirm",
                JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION) return;
        try{ Connection con=DBConnection.getConnection();
            PreparedStatement ps=con.prepareStatement("DELETE FROM objectives WHERE id=?");
            ps.setInt(1,id); ps.executeUpdate();
            JOptionPane.showMessageDialog(this,"\u2705 Deleted."); loadAllSchedules();
        } catch(Exception e){ e.printStackTrace(); }
    }

    private void updatePaymentStatus(String status){
        int row=table.getSelectedRow(); if(row==-1){JOptionPane.showMessageDialog(this,"\u26A0 Select a row!");return;}
        int mr=table.convertRowIndexToModel(row);
        int id=Integer.parseInt(model.getValueAt(mr,0).toString());
        try{ Connection con=DBConnection.getConnection();
            PreparedStatement ps=con.prepareStatement("UPDATE payments SET status=? WHERE id=?");
            ps.setString(1,status); ps.setInt(2,id); ps.executeUpdate(); loadPayments();
        } catch(Exception e){ e.printStackTrace(); }
    }

    private void openImage(){
        int row=table.getSelectedRow(); if(row==-1) return;
        int mr=table.convertRowIndexToModel(row);
        try{ Desktop.getDesktop().open(new File(model.getValueAt(mr,3).toString())); }
        catch(Exception e){ e.printStackTrace(); }
    }

    private void showRowDetail(){
        int row=table.getSelectedRow(); if(row==-1) return;
        int mr=table.convertRowIndexToModel(row);
        LinkedHashMap<String,String> fields=new LinkedHashMap<>();
        for(int c=0;c<model.getColumnCount();c++)
            fields.put(model.getColumnName(c), model.getValueAt(mr,c)!=null?model.getValueAt(mr,c).toString():"—");
        UITheme.showDetailPopup(this,"Row Details",fields);
    }
}
