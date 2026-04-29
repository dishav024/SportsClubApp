import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.*;

// Central theme — all colours, fonts, and shared widgets live here.
// Anything UI-related that more than one screen needs goes in this class.
public class UITheme {

    // Colour palette
    public static final Color BG_DARK    = new Color(10,14,20),   BG_PANEL  = new Color(18,26,38);
    public static final Color BG_CARD    = new Color(26,36,52),   BG_FIELD  = new Color(16,22,32);
    public static final Color ACCENT     = new Color(251,191,36), ACCENT_DIM= new Color(180,130,20);
    public static final Color BTN_BLUE   = new Color(37,99,235),  BTN_GREEN = new Color(22,163,74);
    public static final Color BTN_RED    = new Color(220,38,38),  BTN_ORANGE= new Color(234,88,12);
    public static final Color BTN_GRAY   = new Color(55,65,81),   BTN_TEAL  = new Color(13,148,136);
    public static final Color BTN_PURPLE = new Color(124,58,237);
    public static final Color TEXT_PRIMARY=new Color(241,245,249),TEXT_DIM  = new Color(148,163,184);
    public static final Color BORDER_COLOR=new Color(40,52,72);
    public static final Color TABLE_HDR  = new Color(8,12,18),   ROW_ODD   = new Color(18,26,38);
    public static final Color ROW_EVEN   = new Color(14,20,30),  CLASH_ROW = new Color(120,40,10);

    // Fonts — call as method so each component gets a fresh instance
    private static final String F = "Segoe UI";
    public static Font fTitle()  { return new Font(F,Font.BOLD,22); }
    public static Font fBody()   { return new Font(F,Font.PLAIN,13); }
    public static Font fButton() { return new Font(F,Font.BOLD,12); }
    public static Font fSmall()  { return new Font(F,Font.PLAIN,11); }
    public static Font fMono()   { return new Font("Consolas",Font.PLAIN,12); }

    // Set dark defaults so Swing dialogs/tooltips also look right
    public static void applyGlobalTheme() {
        // Put actual Color objects, not strings — the loop above is just for illustration
        UIManager.put("Panel.background",BG_DARK);  UIManager.put("OptionPane.background",BG_PANEL);
        UIManager.put("OptionPane.messageForeground",TEXT_PRIMARY);
        UIManager.put("Label.foreground",TEXT_PRIMARY);
        UIManager.put("TextField.background",BG_FIELD);  UIManager.put("TextField.foreground",TEXT_PRIMARY);
        UIManager.put("TextField.caretForeground",ACCENT);
        UIManager.put("TextArea.background",BG_FIELD);   UIManager.put("TextArea.foreground",TEXT_PRIMARY);
        UIManager.put("PasswordField.background",BG_FIELD); UIManager.put("PasswordField.foreground",TEXT_PRIMARY);
        UIManager.put("PasswordField.caretForeground",ACCENT);
        UIManager.put("ComboBox.background",BG_FIELD);   UIManager.put("ComboBox.foreground",TEXT_PRIMARY);
        UIManager.put("ComboBox.selectionBackground",BTN_BLUE);
        UIManager.put("Table.background",ROW_ODD);       UIManager.put("Table.foreground",TEXT_PRIMARY);
        UIManager.put("Table.gridColor",BORDER_COLOR);   UIManager.put("Table.selectionBackground",BTN_BLUE);
        UIManager.put("TableHeader.background",TABLE_HDR);UIManager.put("TableHeader.foreground",ACCENT);
        UIManager.put("ToolTip.background",BG_CARD);     UIManager.put("ToolTip.foreground",TEXT_PRIMARY);
        UIManager.put("Dialog.background",BG_PANEL);     UIManager.put("FileChooser.background",BG_PANEL);
    }

    // Gradient button — colour is the midpoint; lighter on top, darker on bottom
    public static JButton btn(String text, Color color) {
        JButton b = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                Color base = getModel().isPressed() ? color.darker().darker()
                           : getModel().isRollover()? color.brighter() : color;
                g2.setPaint(new GradientPaint(0,0,base.brighter(),0,getHeight(),base.darker()));
                g2.fillRoundRect(0,0,getWidth(),getHeight(),12,12);
                g2.setColor(new Color(255,255,255,30)); g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,12,12);
                g2.dispose(); super.paintComponent(g);
            }
        };
        b.setForeground(TEXT_PRIMARY); b.setFont(fButton()); b.setOpaque(false);
        b.setContentAreaFilled(false); b.setBorderPainted(false); b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(148,36));
        return b;
    }

    // Input helpers
    public static JTextField field() {
        JTextField tf = new JTextField();
        tf.setBackground(BG_FIELD); tf.setForeground(TEXT_PRIMARY);
        tf.setCaretColor(ACCENT); tf.setFont(fBody());
        tf.setBorder(BorderFactory.createCompoundBorder(
            new RoundBorder(BORDER_COLOR,1,8), BorderFactory.createEmptyBorder(7,11,7,11)));
        return tf;
    }
    public static JPasswordField passField() {
        JPasswordField pf = new JPasswordField();
        pf.setBackground(BG_FIELD); pf.setForeground(TEXT_PRIMARY);
        pf.setCaretColor(ACCENT); pf.setFont(fBody());
        pf.setBorder(BorderFactory.createCompoundBorder(
            new RoundBorder(BORDER_COLOR,1,8), BorderFactory.createEmptyBorder(7,11,7,11)));
        return pf;
    }
    public static JTextArea textArea() {
        JTextArea ta = new JTextArea();
        ta.setBackground(BG_FIELD); ta.setForeground(TEXT_PRIMARY); ta.setCaretColor(ACCENT);
        ta.setFont(fBody()); ta.setLineWrap(true); ta.setWrapStyleWord(true);
        ta.setBorder(BorderFactory.createEmptyBorder(8,11,8,11));
        return ta;
    }
    public static <T> JComboBox<T> comboBox() {
        JComboBox<T> cb = new JComboBox<>();
        cb.setBackground(BG_FIELD); cb.setForeground(TEXT_PRIMARY);
        cb.setFont(fBody()); cb.setBorder(new RoundBorder(BORDER_COLOR,1,8));
        cb.setRenderer(new DefaultListCellRenderer(){
            public Component getListCellRendererComponent(JList<?> l,Object v,int i,boolean sel,boolean foc){
                super.getListCellRendererComponent(l,v,i,sel,foc);
                setBackground(sel?BTN_BLUE:BG_FIELD); setForeground(TEXT_PRIMARY);
                setBorder(BorderFactory.createEmptyBorder(4,11,4,11)); return this;
            }
        });
        return cb;
    }
    public static JTextField searchBar() {
        JTextField tf = field();
        tf.putClientProperty("JTextField.placeholderText","\uD83D\uDD0D  Search…");
        return tf;
    }

    // Header strip at the top of every screen
    public static JPanel headerPanel(String icon, String title, String subtitle) {
        JPanel p = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0,0,new Color(8,12,18),getWidth(),0,new Color(20,30,45)));
                g2.fillRect(0,0,getWidth(),getHeight());
                g2.setColor(ACCENT); g2.fillRect(0,getHeight()-3,getWidth(),3); // gold underline
                g2.setColor(new Color(255,255,255,5));
                for(int i=-getHeight();i<getWidth()+getHeight();i+=18) g2.drawLine(i,0,i+getHeight(),getHeight());
                g2.setColor(new Color(251,191,36,12)); g2.fillOval(getWidth()-90,-20,130,130);
                g2.dispose();
            }
        };
        p.setLayout(new BorderLayout(10,0));
        p.setPreferredSize(new Dimension(0,72));
        p.setBorder(BorderFactory.createEmptyBorder(0,18,0,18));
        JLabel ic = new JLabel(icon); ic.setFont(new Font("Segoe UI Emoji",Font.PLAIN,30));
        ic.setPreferredSize(new Dimension(46,72));
        JPanel txt = new JPanel(new GridLayout(2,1)); txt.setOpaque(false);
        JLabel t=new JLabel(title); t.setFont(fTitle()); t.setForeground(TEXT_PRIMARY);
        JLabel s=new JLabel(subtitle); s.setFont(fSmall()); s.setForeground(ACCENT);
        txt.add(t); txt.add(s);
        p.add(ic,BorderLayout.WEST); p.add(txt,BorderLayout.CENTER);
        return p;
    }

    // Thin bar under the header showing academy name + code
    public static JPanel academyInfoBar(String name, String code) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT,20,6)){
            @Override protected void paintComponent(Graphics g){
                g.setColor(new Color(14,20,30)); g.fillRect(0,0,getWidth(),getHeight());
                g.setColor(BORDER_COLOR); ((Graphics2D)g).drawRect(0,0,getWidth()-1,getHeight()-1);
            }
        };
        p.setOpaque(false); p.setPreferredSize(new Dimension(0,34));
        JLabel nameLbl=new JLabel("\uD83C\uDFDB  "+(name!=null?name:"N/A"));
        nameLbl.setFont(fButton()); nameLbl.setForeground(TEXT_PRIMARY);
        JLabel dot=new JLabel("\u2022"); dot.setForeground(BORDER_COLOR); dot.setFont(fBody());
        // code shown in a small gold badge
        JPanel badge=new JPanel(new FlowLayout(FlowLayout.CENTER,6,0)){
            @Override protected void paintComponent(Graphics g){
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(251,191,36,30)); g2.fillRoundRect(0,0,getWidth(),getHeight(),8,8);
                g2.setColor(ACCENT); g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,8,8); g2.dispose(); super.paintComponent(g);
            }
        };
        badge.setOpaque(false);
        JLabel pre=new JLabel("Code:"); pre.setFont(fSmall()); pre.setForeground(TEXT_DIM);
        JLabel val=new JLabel(code!=null?code:"N/A"); val.setFont(fMono()); val.setForeground(ACCENT);
        badge.add(pre); badge.add(val);
        p.add(nameLbl); p.add(dot); p.add(badge);
        return p;
    }

    // DB helpers — fetch academy info without making every screen do its own query
    public static String[] fetchAcademyInfo(String code) {
        try {
            PreparedStatement ps=DBConnection.getConnection().prepareStatement(
                "SELECT academy_name,academy_code FROM academy WHERE academy_code=?");
            ps.setString(1,code); ResultSet rs=ps.executeQuery();
            if(rs.next()) return new String[]{rs.getString("academy_name"),rs.getString("academy_code")};
        } catch(Exception e){ e.printStackTrace(); }
        return new String[]{null,code};
    }
    public static String[] fetchAcademyInfoByOwner(String email) {
        try {
            PreparedStatement ps=DBConnection.getConnection().prepareStatement(
                "SELECT academy_name,academy_code FROM academy WHERE owner_email=?");
            ps.setString(1,email); ResultSet rs=ps.executeQuery();
            if(rs.next()) return new String[]{rs.getString("academy_name"),rs.getString("academy_code")};
        } catch(Exception e){ e.printStackTrace(); }
        return new String[]{null,null};
    }

    // Double-click popup — shows all row fields in a scrollable dialog
    public static void showDetailPopup(Component parent, String title, java.util.Map<String,String> fields) {
        JDialog dlg=new JDialog((Frame)SwingUtilities.getWindowAncestor(parent),title,true);
        dlg.setSize(520,420); dlg.setLocationRelativeTo(parent); dlg.setResizable(true);
        JPanel bg=new JPanel(new BorderLayout(0,0));
        bg.setBackground(BG_PANEL); bg.setBorder(BorderFactory.createEmptyBorder(20,24,20,24));
        JPanel fp=new JPanel(); fp.setLayout(new BoxLayout(fp,BoxLayout.Y_AXIS)); fp.setBackground(BG_PANEL);
        for(java.util.Map.Entry<String,String> e:fields.entrySet()){
            JLabel lbl=new JLabel(e.getKey()); lbl.setFont(fSmall()); lbl.setForeground(ACCENT);
            lbl.setBorder(BorderFactory.createEmptyBorder(10,0,2,0)); lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
            JTextArea val=new JTextArea(e.getValue()!=null?e.getValue():"—");
            val.setFont(fBody()); val.setForeground(TEXT_PRIMARY); val.setBackground(BG_FIELD);
            val.setEditable(false); val.setLineWrap(true); val.setWrapStyleWord(true);
            val.setBorder(BorderFactory.createCompoundBorder(new RoundBorder(BORDER_COLOR,1,6),
                BorderFactory.createEmptyBorder(6,10,6,10)));
            val.setAlignmentX(Component.LEFT_ALIGNMENT);
            val.setMaximumSize(new Dimension(Integer.MAX_VALUE,Integer.MAX_VALUE));
            fp.add(lbl); fp.add(val);
        }
        JScrollPane sc=new JScrollPane(fp); sc.setBorder(BorderFactory.createEmptyBorder());
        sc.setBackground(BG_PANEL); sc.getViewport().setBackground(BG_PANEL);
        JButton close=btn("Close",BTN_GRAY); close.addActionListener(e->dlg.dispose());
        JPanel foot=new JPanel(new FlowLayout(FlowLayout.RIGHT)); foot.setBackground(BG_PANEL); foot.add(close);
        bg.add(sc,BorderLayout.CENTER); bg.add(foot,BorderLayout.SOUTH);
        dlg.setContentPane(bg); dlg.setVisible(true);
    }

    // Shown when two coaches book the same slot
    public static void showClashAlert(Component parent, String message) {
        JDialog dlg=new JDialog((Frame)SwingUtilities.getWindowAncestor(parent),"\u26A0\uFE0F Schedule Clash",true);
        dlg.setSize(480,260); dlg.setLocationRelativeTo(parent);
        JPanel bg=new JPanel(new BorderLayout(0,12)); bg.setBackground(BG_PANEL);
        bg.setBorder(BorderFactory.createEmptyBorder(20,24,16,24));
        JLabel title=new JLabel("\u26A0\uFE0F  Schedule Clash Detected");
        title.setFont(new Font(F,Font.BOLD,16)); title.setForeground(new Color(251,150,36));
        JTextArea msg=new JTextArea(message); msg.setFont(fBody()); msg.setForeground(TEXT_PRIMARY);
        msg.setBackground(new Color(60,20,5)); msg.setEditable(false); msg.setLineWrap(true); msg.setWrapStyleWord(true);
        msg.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(200,80,10),1),
            BorderFactory.createEmptyBorder(10,12,10,12)));
        JButton ok=btn("OK, Got it",BTN_ORANGE); ok.addActionListener(e->dlg.dispose());
        JPanel foot=new JPanel(new FlowLayout(FlowLayout.RIGHT)); foot.setBackground(BG_PANEL); foot.add(ok);
        bg.add(title,BorderLayout.NORTH); bg.add(msg,BorderLayout.CENTER); bg.add(foot,BorderLayout.SOUTH);
        dlg.setContentPane(bg); dlg.setVisible(true);
    }

    // Card panel — dark rounded container used in forms
    public static JPanel cardPanel(LayoutManager layout) {
        JPanel p=new JPanel(layout); p.setBackground(BG_PANEL);
        p.setBorder(BorderFactory.createCompoundBorder(new RoundBorder(BORDER_COLOR,1,10),
            BorderFactory.createEmptyBorder(16,18,16,18)));
        return p;
    }

    // Table styling — call once after setting columns
    public static void styleTable(JTable t) {
        t.setBackground(ROW_ODD); t.setForeground(TEXT_PRIMARY); t.setGridColor(BORDER_COLOR);
        t.setRowHeight(32); t.setFont(fBody()); t.setSelectionBackground(BTN_BLUE);
        t.setSelectionForeground(TEXT_PRIMARY); t.setShowGrid(true);
        t.setIntercellSpacing(new Dimension(0,1)); t.setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);
        JTableHeader h=t.getTableHeader(); h.setBackground(TABLE_HDR); h.setForeground(ACCENT);
        h.setFont(fButton()); h.setReorderingAllowed(false);
        h.setBorder(BorderFactory.createMatteBorder(0,0,2,0,ACCENT));
        t.setDefaultRenderer(Object.class,statusRenderer(null));
    }

    // Same as styleTable but clash rows get a red-orange background
    public static void styleTableWithClash(JTable t, java.util.Set<Integer> clashRows) {
        styleTable(t); t.setDefaultRenderer(Object.class,statusRenderer(clashRows));
    }

    // Shared renderer — handles status colours and optional clash highlighting
    private static DefaultTableCellRenderer statusRenderer(java.util.Set<Integer> clashRows){
        return new DefaultTableCellRenderer(){
            public Component getTableCellRendererComponent(JTable tbl,Object val,boolean sel,boolean foc,int row,int col){
                super.getTableCellRendererComponent(tbl,val,sel,foc,row,col);
                boolean clash=clashRows!=null&&clashRows.contains(row);
                setBackground(sel?BTN_BLUE:(clash?CLASH_ROW:(row%2==0?ROW_ODD:ROW_EVEN)));
                setForeground(clash?new Color(255,180,80):TEXT_PRIMARY);
                setBorder(BorderFactory.createEmptyBorder(0,10,0,10));
                if(val!=null&&!clash){
                    String v=val.toString();
                    if("PRESENT".equals(v)||"APPROVED".equals(v)) setForeground(BTN_GREEN);
                    else if("ABSENT".equals(v)||"REJECTED".equals(v)) setForeground(BTN_RED);
                    else if("PENDING".equals(v)) setForeground(ACCENT);
                }
                return this;
            }
        };
    }

    public static void styleScroll(JScrollPane sp){
        sp.setBorder(new RoundBorder(BORDER_COLOR,1,8)); sp.getViewport().setBackground(BG_DARK);
        sp.setBackground(BG_DARK); sp.getVerticalScrollBar().setBackground(BG_PANEL);
        sp.getHorizontalScrollBar().setBackground(BG_PANEL);
    }

    public static JPanel toolbarPanel(){
        JPanel p=new JPanel(new FlowLayout(FlowLayout.LEFT,7,7)); p.setBackground(BG_CARD);
        p.setBorder(BorderFactory.createMatteBorder(0,0,1,0,BORDER_COLOR)); return p;
    }

    // Wire a search field to filter a table — call after every column change
    public static void wireSearch(JTextField tf, JTable table, DefaultTableModel model){
        javax.swing.table.TableRowSorter<DefaultTableModel> s=new javax.swing.table.TableRowSorter<>(model);
        table.setRowSorter(s);
        tf.getDocument().addDocumentListener(new javax.swing.event.DocumentListener(){
            void f(){ String t=tf.getText().trim();
                s.setRowFilter(t.isEmpty()?null:javax.swing.RowFilter.regexFilter("(?i)"+t)); }
            public void insertUpdate(javax.swing.event.DocumentEvent e){f();}
            public void removeUpdate(javax.swing.event.DocumentEvent e){f();}
            public void changedUpdate(javax.swing.event.DocumentEvent e){f();}
        });
    }

    // Search bar + hint label above any table
    public static JPanel tableTopBar(JTextField search, String hint){
        JPanel p=new JPanel(new BorderLayout(10,0)); p.setBackground(BG_CARD);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0,0,1,0,BORDER_COLOR),
            BorderFactory.createEmptyBorder(6,10,6,10)));
        JLabel h=new JLabel(hint); h.setFont(fSmall()); h.setForeground(TEXT_DIM);
        search.setPreferredSize(new Dimension(220,30));
        p.add(h,BorderLayout.WEST); p.add(search,BorderLayout.EAST);
        return p;
    }

    // Sidebar icon+label button — highlights when active
    public static JButton sidebarBtn(String icon, String label){
        JButton b=new JButton(){
            @Override protected void paintComponent(Graphics g){
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                boolean active=Boolean.TRUE.equals(getClientProperty("active"));
                boolean hov=getModel().isRollover();
                g2.setColor(active?new Color(37,99,235,200):hov?new Color(255,255,255,12):new Color(0,0,0,0));
                g2.fillRoundRect(4,2,getWidth()-8,getHeight()-4,10,10);
                if(active){ g2.setColor(ACCENT); g2.setStroke(new BasicStroke(3f)); g2.drawLine(0,6,0,getHeight()-6); }
                g2.dispose(); super.paintComponent(g);
            }
        };
        b.setLayout(new GridLayout(2,1,0,1)); b.setOpaque(false); b.setContentAreaFilled(false);
        b.setBorderPainted(false); b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(90,64));
        JLabel ic=new JLabel(icon,JLabel.CENTER); ic.setFont(new Font("Segoe UI Emoji",Font.PLAIN,22)); ic.setForeground(TEXT_PRIMARY);
        JLabel lb=new JLabel(label,JLabel.CENTER); lb.setFont(new Font(F,Font.PLAIN,10)); lb.setForeground(TEXT_DIM);
        b.add(ic); b.add(lb); return b;
    }

    public static void setSidebarActive(JButton active, JButton... all){
        for(JButton b:all) b.putClientProperty("active",b==active);
    }

    public static JPanel sidebarPanel(){
        JPanel p=new JPanel(){
            @Override protected void paintComponent(Graphics g){
                Graphics2D g2=(Graphics2D)g.create();
                g2.setPaint(new GradientPaint(0,0,new Color(8,12,18),0,getHeight(),new Color(14,20,30)));
                g2.fillRect(0,0,getWidth(),getHeight());
                g2.setColor(BORDER_COLOR); g2.fillRect(getWidth()-1,0,1,getHeight()); g2.dispose();
            }
        };
        p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS));
        p.setPreferredSize(new Dimension(90,0)); p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(8,0,8,0));
        return p;
    }

    // Input validation — used in all registration screens
    public static class Validator {
        private static final java.util.regex.Pattern
            EMAIL = java.util.regex.Pattern.compile("^[\\w.+\\-]+@[a-zA-Z0-9.\\-]+\\.[a-zA-Z]{2,}$"),
            PHONE = java.util.regex.Pattern.compile("^[6-9]\\d{9}$"); // Indian 10-digit

        public static boolean email(String v)   { return v!=null&&EMAIL.matcher(v.trim()).matches(); }
        public static boolean phone(String v)   { return v!=null&&PHONE.matcher(v.trim()).matches(); }
        public static boolean name(String v)    { return v!=null&&v.trim().length()>=2; }
        public static boolean password(String v){ return v!=null&&v.length()>=6; }
        public static boolean code(String v)    { return v!=null&&v.trim().length()>=4; }
    }

    // Rounded border — used all over the place
    public static class RoundBorder extends AbstractBorder {
        private final Color color; private final int thickness,arc;
        public RoundBorder(Color c,int t,int a){color=c;thickness=t;arc=a;}
        public void paintBorder(Component c,Graphics g,int x,int y,int w,int h){
            Graphics2D g2=(Graphics2D)g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color); g2.setStroke(new BasicStroke(thickness));
            g2.drawRoundRect(x,y,w-1,h-1,arc,arc); g2.dispose();
        }
        public Insets getBorderInsets(Component c){return new Insets(thickness+2,thickness+2,thickness+2,thickness+2);}
    }
}
