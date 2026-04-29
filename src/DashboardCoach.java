import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.io.File;
import java.util.*;

public class DashboardCoach extends JFrame {

    JTable table;
    DefaultTableModel model;
    JPanel subBar;
    JTextField searchField;
    javax.swing.Timer autoRefresh;
    String coachEmail, coachAcademyCode;
    Set<Integer> clashRows = new HashSet<>();
    Runnable currentLoader = null;

    public DashboardCoach(String email) {
        this.coachEmail        = email;
        this.coachAcademyCode  = fetchAcademyCode(email);
        String[] info          = UITheme.fetchAcademyInfo(coachAcademyCode);
        String aName           = info[0];

        setTitle("Coach — " + (aName!=null?aName:"Dashboard"));
        setSize(1060, 640);
        setLocationRelativeTo(null);
        setResizable(true);
        setMinimumSize(new Dimension(780,500));

        JPanel bg = new JPanel(new BorderLayout());
        bg.setBackground(UITheme.BG_DARK);

        JPanel topArea = new JPanel(new BorderLayout());
        topArea.setBackground(UITheme.BG_DARK);
        topArea.add(UITheme.headerPanel("\uD83C\uDF3F","Coach Dashboard","Manage attendance, schedules, assets & videos"), BorderLayout.NORTH);
        topArea.add(UITheme.academyInfoBar(aName, coachAcademyCode), BorderLayout.CENTER);

        subBar = new JPanel(new FlowLayout(FlowLayout.LEFT,8,6));
        subBar.setBackground(UITheme.BG_CARD);
        subBar.setBorder(BorderFactory.createMatteBorder(0,0,1,0,UITheme.BORDER_COLOR));
        subBar.setVisible(false);
        topArea.add(subBar, BorderLayout.SOUTH);
        bg.add(topArea, BorderLayout.NORTH);

        // ── Sidebar ───────────────────────────────────────────────────────────
        JPanel sidebar = UITheme.sidebarPanel();
        JButton bAtt   = UITheme.sidebarBtn("\uD83D\uDCCB","Attend.");
        JButton bSched = UITheme.sidebarBtn("\uD83D\uDCC5","Schedule");
        JButton bAsset = UITheme.sidebarBtn("\uD83D\uDCE6","Assets");
        JButton bVid   = UITheme.sidebarBtn("\uD83C\uDFA5","Videos");
        JButton bProf  = UITheme.sidebarBtn("\uD83D\uDC64","Profile");
        JButton bBack  = UITheme.sidebarBtn("\u2B05","Back");

        for (JButton b : new JButton[]{bAtt,bSched,bAsset,bVid,bProf}) sidebar.add(b);
        sidebar.add(Box.createVerticalGlue());
        sidebar.add(bBack);
        bg.add(sidebar, BorderLayout.WEST);

        // ── Table ─────────────────────────────────────────────────────────────
        model = new DefaultTableModel() {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        UITheme.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { if(e.getClickCount()==2) showRowDetail(); }
        });

        searchField = UITheme.searchBar();
        UITheme.wireSearch(searchField, table, model);

        JScrollPane scroll = new JScrollPane(table);
        UITheme.styleScroll(scroll);

        JLabel hint = new JLabel(
            "  \uD83D\uDCCB Choose a section from the sidebar  \u2022  Double-click row for full details  \u2022  Auto-refreshes every 30s",
            JLabel.LEFT);
        hint.setFont(UITheme.fSmall()); hint.setForeground(UITheme.TEXT_DIM);
        hint.setBackground(UITheme.BG_CARD); hint.setOpaque(true);
        hint.setBorder(BorderFactory.createEmptyBorder(5,10,5,10));

        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(UITheme.BG_DARK);
        tablePanel.setBorder(BorderFactory.createEmptyBorder(0,6,8,12));
        tablePanel.add(UITheme.tableTopBar(searchField,"Double-click any row for full details"), BorderLayout.NORTH);
        tablePanel.add(scroll, BorderLayout.CENTER);
        tablePanel.add(hint,   BorderLayout.SOUTH);
        bg.add(tablePanel, BorderLayout.CENTER);

        setContentPane(bg);

        // ── Sidebar: Attendance ───────────────────────────────────────────────
        bAtt.addActionListener(e -> {
            UITheme.setSidebarActive(bAtt,bAtt,bSched,bAsset,bVid,bProf);
            if(coachAcademyCode==null){ JOptionPane.showMessageDialog(this,"\u274C Academy code not found."); return; }
            JButton mark=UITheme.btn("\uD83D\uDCCB Mark Today",UITheme.BTN_PURPLE);
            JButton view=UITheme.btn("\uD83D\uDCC4 View Records",UITheme.BTN_BLUE);
            mark.addActionListener(x->new AttendanceScreen(coachAcademyCode));
            view.addActionListener(x->{ currentLoader=this::loadAttendanceRecords; currentLoader.run(); });
            showSubBar(mark,view); subBar.setVisible(true);
        });

        // ── Sidebar: Schedules ────────────────────────────────────────────────
        bSched.addActionListener(e -> {
            UITheme.setSidebarActive(bSched,bAtt,bSched,bAsset,bVid,bProf);
            JButton post=UITheme.btn("\uD83D\uDCE4 Post Schedule", UITheme.BTN_TEAL);
            JButton view=UITheme.btn("\uD83D\uDCC5 My Schedules",  UITheme.BTN_BLUE);
            JButton del =UITheme.btn("\uD83D\uDDD1 Delete",        UITheme.BTN_RED);
            post.addActionListener(x->new UploadObjective(coachEmail,this));
            view.addActionListener(x->{ currentLoader=this::loadMySchedules; currentLoader.run(); });
            del .addActionListener(x->deleteSchedule());
            showSubBar(post,view,del);
        });

        // ── Sidebar: Assets ───────────────────────────────────────────────────
        bAsset.addActionListener(e -> {
            UITheme.setSidebarActive(bAsset,bAtt,bSched,bAsset,bVid,bProf);
            JButton view=UITheme.btn("\uD83D\uDCE6 View Assets", UITheme.BTN_GRAY);
            JButton use =UITheme.btn("\u2796 Use Asset",         UITheme.BTN_ORANGE);
            JButton ret =UITheme.btn("\u2795 Return Asset",      UITheme.BTN_GREEN);
            view.addActionListener(x->{ currentLoader=this::loadAssets; currentLoader.run(); });
            use .addActionListener(x->useAsset());
            ret .addActionListener(x->returnAsset());
            showSubBar(view,use,ret);
        });

        // ── Sidebar: Videos ───────────────────────────────────────────────────
        bVid.addActionListener(e -> {
            UITheme.setSidebarActive(bVid,bAtt,bSched,bAsset,bVid,bProf);
            JButton view=UITheme.btn("\uD83C\uDFA5 Videos",    UITheme.BTN_BLUE);
            JButton comm=UITheme.btn("\uD83D\uDCAC Comment",   UITheme.ACCENT);
            JButton open=UITheme.btn("\u25B6 Open Video",      UITheme.BTN_PURPLE);
            comm.setForeground(UITheme.BG_DARK);
            view.addActionListener(x->{ currentLoader=this::loadVideos; currentLoader.run(); });
            comm.addActionListener(x->addComment());
            open.addActionListener(x->openVideo());
            showSubBar(view,comm,open);
        });

        // ── Sidebar: Profile ──────────────────────────────────────────────────
        bProf.addActionListener(e -> {
            UITheme.setSidebarActive(bProf,bAtt,bSched,bAsset,bVid,bProf);
            subBar.setVisible(false);
            new ProfileScreen(coachEmail,"COACH");
        });

        bBack.addActionListener(e -> { stopRefresh(); dispose(); new RoleSelection(); });

        // Auto-refresh
        autoRefresh = new javax.swing.Timer(30_000, e -> { if(currentLoader!=null) currentLoader.run(); });
        autoRefresh.start();
        addWindowListener(new WindowAdapter(){ public void windowClosed(WindowEvent e){ stopRefresh(); } });

        setVisible(true);
    }

    private void showSubBar(JButton... btns) {
        subBar.removeAll();
        for(JButton b:btns){ b.setPreferredSize(new Dimension(148,34)); subBar.add(b); }
        subBar.setVisible(true); subBar.revalidate(); subBar.repaint();
    }

    private void stopRefresh(){ if(autoRefresh!=null) autoRefresh.stop(); }

    private String fetchAcademyCode(String email) {
        try {
            Connection con=DBConnection.getConnection();
            PreparedStatement ps=con.prepareStatement("SELECT academy_code FROM users WHERE email=?");
            ps.setString(1,email); ResultSet rs=ps.executeQuery();
            if(rs.next()) return rs.getString("academy_code");
        } catch(Exception e){ e.printStackTrace(); }
        return null;
    }

    // Loads attendance for this coach's academy only — filters by academy_code
    private void loadAttendanceRecords() {
        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(
                "SELECT a.player_email, u.name, a.date, a.status " +
                "FROM attendance a JOIN users u ON u.email=a.player_email " +
                "WHERE u.academy_code=? " +
                "ORDER BY a.date DESC, u.name"
            );
            ps.setString(1, coachAcademyCode);
            ResultSet rs = ps.executeQuery();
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
            if (count == 0)
                JOptionPane.showMessageDialog(this,
                    "\uD83D\uDCCB No records yet. Mark today's attendance first.");
        } catch (Exception e) { e.printStackTrace(); }
    }

    public void loadMySchedules() {
        try {
            Connection con=DBConnection.getConnection();
            PreparedStatement ps=con.prepareStatement(
                "SELECT id,sport_name,session_date,time_slot,venue,description " +
                "FROM objectives WHERE coach_email=? ORDER BY session_date DESC");
            ps.setString(1,coachEmail); ResultSet rs=ps.executeQuery();
            model.setRowCount(0); model.setColumnCount(0);
            model.addColumn("ID"); model.addColumn("Sport"); model.addColumn("Date");
            model.addColumn("Time"); model.addColumn("Venue"); model.addColumn("Description");
            java.util.List<Object[]> rows=new ArrayList<>();
            while(rs.next()) rows.add(new Object[]{
                rs.getInt("id"),rs.getString("sport_name"),rs.getString("session_date"),
                rs.getString("time_slot"),rs.getString("venue"),rs.getString("description")});

            clashRows=new HashSet<>();
            StringBuilder msg=new StringBuilder();
            PreparedStatement chk=con.prepareStatement(
                "SELECT coach_email FROM objectives WHERE session_date=?::date AND time_slot=? AND coach_email!=?");
            for(int i=0;i<rows.size();i++){
                String d=rows.get(i)[2]!=null?rows.get(i)[2].toString():"";
                String sl=rows.get(i)[3]!=null?rows.get(i)[3].toString():"";
                if(d.isEmpty()) continue;
                chk.setString(1,d); chk.setString(2,sl); chk.setString(3,coachEmail);
                ResultSet cr=chk.executeQuery();
                if(cr.next()){ clashRows.add(i);
                    msg.append("  \u2022 ").append(rows.get(i)[1]).append(" ").append(d).append(" ").append(sl)
                       .append(" \u2192 clashes with ").append(cr.getString("coach_email")).append("\n"); }
            }
            for(Object[] r:rows) model.addRow(r);
            UITheme.styleTableWithClash(table,clashRows);
            if(!clashRows.isEmpty()) UITheme.showClashAlert(this,
                "Your schedule clashes with another coach:\n\n"+msg+"\nPlease coordinate or reschedule.");
            else if(rows.isEmpty()) JOptionPane.showMessageDialog(this,
                "\uD83D\uDCCB No schedules yet. Use 'Post Schedule' to add one.");
        } catch(Exception e){ JOptionPane.showMessageDialog(this,"\u274C "+e.getMessage()); e.printStackTrace(); }
    }

    private void deleteSchedule(){
        int row=table.getSelectedRow(); if(row==-1){JOptionPane.showMessageDialog(this,"\u26A0 Select a row.");return;}
        if(model.getColumnCount()<1||!model.getColumnName(0).equals("ID")){
            JOptionPane.showMessageDialog(this,"\u26A0 Load 'My Schedules' first."); return;}
        int mr=table.convertRowIndexToModel(row);
        int id=Integer.parseInt(model.getValueAt(mr,0).toString());
        if(JOptionPane.showConfirmDialog(this,"\uD83D\uDDD1 Delete this schedule?","Confirm",
                JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION) return;
        try{ Connection con=DBConnection.getConnection();
            PreparedStatement ps=con.prepareStatement("DELETE FROM objectives WHERE id=? AND coach_email=?");
            ps.setInt(1,id); ps.setString(2,coachEmail); ps.executeUpdate();
            JOptionPane.showMessageDialog(this,"\u2705 Deleted."); loadMySchedules();
        } catch(Exception e){ e.printStackTrace(); }
    }

    private void loadAssets(){
        try{ Connection con=DBConnection.getConnection();
            ResultSet rs=con.prepareStatement(
                "SELECT id,name,quantity,original_quantity,location FROM assets").executeQuery();
            model.setRowCount(0); model.setColumnCount(0);
            model.addColumn("ID"); model.addColumn("Asset");
            model.addColumn("Available"); model.addColumn("Total"); model.addColumn("Location");
            while(rs.next()) model.addRow(new Object[]{rs.getInt("id"),rs.getString("name"),
                rs.getInt("quantity"),rs.getInt("original_quantity"),rs.getString("location")});
            UITheme.styleTable(table);
        } catch(Exception e){ e.printStackTrace(); }
    }

    private boolean isAssetView(){ return model.getColumnCount()>=3&&"Available".equals(model.getColumnName(2)); }

    private void useAsset(){
        int row=table.getSelectedRow();
        if(row==-1||!isAssetView()){ JOptionPane.showMessageDialog(this,"\u26A0 Load 'View Assets' first and select a row."); return; }
        int mr=table.convertRowIndexToModel(row);
        int id=Integer.parseInt(model.getValueAt(mr,0).toString());
        int avail=Integer.parseInt(model.getValueAt(mr,2).toString());
        String nm=model.getValueAt(mr,1).toString();
        if(avail<=0){ JOptionPane.showMessageDialog(this,"\u274C No stock for \""+nm+"\"."); return; }
        String inp=JOptionPane.showInputDialog(this,"\uD83D\uDCE6 Units of \""+nm+"\" to take?\nAvailable: "+avail);
        if(inp==null||inp.trim().isEmpty()) return;
        int qty; try{ qty=Integer.parseInt(inp.trim()); } catch(Exception ex){ JOptionPane.showMessageDialog(this,"\u274C Enter a number."); return; }
        if(qty<=0){ JOptionPane.showMessageDialog(this,"\u274C Must be > 0."); return; }
        if(qty>avail){ JOptionPane.showMessageDialog(this,"\u274C Only "+avail+" available."); return; }
        try{ Connection con=DBConnection.getConnection();
            PreparedStatement ps1=con.prepareStatement("UPDATE assets SET quantity=quantity-? WHERE id=?");
            ps1.setInt(1,qty); ps1.setInt(2,id); ps1.executeUpdate();
            PreparedStatement ps2=con.prepareStatement(
                "INSERT INTO asset_usage(asset_id,used_quantity,returned_quantity,status) VALUES(?,?,0,'IN_USE')");
            ps2.setInt(1,id); ps2.setInt(2,qty); ps2.executeUpdate();
            JOptionPane.showMessageDialog(this,"\u2705 "+qty+" unit(s) of \""+nm+"\" checked out.");
            loadAssets();
        } catch(Exception e){ e.printStackTrace(); }
    }

    private void returnAsset(){
        int row=table.getSelectedRow();
        if(row==-1||!isAssetView()){ JOptionPane.showMessageDialog(this,"\u26A0 Load 'View Assets' first and select a row."); return; }
        int mr=table.convertRowIndexToModel(row);
        int id=Integer.parseInt(model.getValueAt(mr,0).toString());
        int curr=Integer.parseInt(model.getValueAt(mr,2).toString());
        int orig=Integer.parseInt(model.getValueAt(mr,3).toString());
        String nm=model.getValueAt(mr,1).toString();
        int maxRet=orig-curr;
        if(maxRet<=0){ JOptionPane.showMessageDialog(this,"\u2705 All units of \""+nm+"\" already returned."); return; }
        String inp=JOptionPane.showInputDialog(this,"\uD83D\uDCE6 Units of \""+nm+"\" to return?\nMax: "+maxRet);
        if(inp==null||inp.trim().isEmpty()) return;
        int qty; try{ qty=Integer.parseInt(inp.trim()); } catch(Exception ex){ JOptionPane.showMessageDialog(this,"\u274C Enter a number."); return; }
        if(qty<=0){ JOptionPane.showMessageDialog(this,"\u274C Must be > 0."); return; }
        if(qty>maxRet){ JOptionPane.showMessageDialog(this,"\u274C Max returnable is "+maxRet+"."); return; }
        try{ Connection con=DBConnection.getConnection();
            PreparedStatement ps1=con.prepareStatement(
                "UPDATE assets SET quantity=LEAST(quantity+?,original_quantity) WHERE id=?");
            ps1.setInt(1,qty); ps1.setInt(2,id); ps1.executeUpdate();
            PreparedStatement ps2=con.prepareStatement(
                "UPDATE asset_usage SET returned_quantity=returned_quantity+? WHERE asset_id=? AND status='IN_USE'");
            ps2.setInt(1,qty); ps2.setInt(2,id); ps2.executeUpdate();
            JOptionPane.showMessageDialog(this,"\u2705 "+qty+" unit(s) of \""+nm+"\" returned.");
            loadAssets();
        } catch(Exception e){ e.printStackTrace(); }
    }

    private void loadVideos(){
        try{ Connection con=DBConnection.getConnection();
            ResultSet rs=con.prepareStatement(
                "SELECT id,player_email,video_path,comment FROM videos ORDER BY id DESC").executeQuery();
            model.setRowCount(0); model.setColumnCount(0);
            model.addColumn("ID"); model.addColumn("Player");
            model.addColumn("Video Path"); model.addColumn("Comment");
            while(rs.next()){ String c=rs.getString("comment");
                model.addRow(new Object[]{rs.getInt("id"),rs.getString("player_email"),
                    rs.getString("video_path"),(c!=null?c:"—")}); }
            UITheme.styleTable(table);
        } catch(Exception e){ e.printStackTrace(); }
    }

    private void addComment(){
        int row=table.getSelectedRow();
        if(row==-1||model.getColumnCount()!=4||!"Comment".equals(model.getColumnName(3))){
            JOptionPane.showMessageDialog(this,"\u26A0 Load Videos view first."); return; }
        int mr=table.convertRowIndexToModel(row);
        int id=Integer.parseInt(model.getValueAt(mr,0).toString());
        String c=JOptionPane.showInputDialog(this,"Feedback for: "+model.getValueAt(mr,1));
        if(c==null||c.trim().isEmpty()) return;
        try{ Connection con=DBConnection.getConnection();
            PreparedStatement ps=con.prepareStatement("UPDATE videos SET comment=? WHERE id=?");
            ps.setString(1,c.trim()); ps.setInt(2,id); ps.executeUpdate();
            JOptionPane.showMessageDialog(this,"\u2705 Comment saved!"); loadVideos();
        } catch(Exception e){ e.printStackTrace(); }
    }

    private void openVideo(){
        int row=table.getSelectedRow();
        if(row==-1||model.getColumnCount()!=4||!"Comment".equals(model.getColumnName(3))){
            JOptionPane.showMessageDialog(this,"\u26A0 Load Videos view first."); return; }
        int mr=table.convertRowIndexToModel(row);
        File f=new File(model.getValueAt(mr,2).toString());
        if(!f.exists()){ JOptionPane.showMessageDialog(this,"\u274C File not found."); return; }
        try{ Desktop.getDesktop().open(f); } catch(Exception e){ e.printStackTrace(); }
    }

    private void showRowDetail(){
        int row=table.getSelectedRow(); if(row==-1) return;
        int mr=table.convertRowIndexToModel(row);
        LinkedHashMap<String,String> fields=new LinkedHashMap<>();
        for(int c=0;c<model.getColumnCount();c++)
            fields.put(model.getColumnName(c),model.getValueAt(mr,c)!=null?model.getValueAt(mr,c).toString():"—");
        UITheme.showDetailPopup(this,"Details",fields);
    }
}
