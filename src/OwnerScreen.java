import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.util.Random;

public class OwnerScreen extends JFrame {

    JTextField name, email, phone, academy;
    JPasswordField password;

    public OwnerScreen() {
        setTitle("Owner Registration");
        setSize(460, 560);
        setLocationRelativeTo(null);
        setResizable(true);
        setMinimumSize(new Dimension(400,400));

        JPanel bg = new JPanel(new BorderLayout());
        bg.setBackground(UITheme.BG_DARK);
        bg.add(UITheme.headerPanel("\uD83C\uDFDB","Register Academy","Create your sports academy account"), BorderLayout.NORTH);

        name=UITheme.field(); email=UITheme.field();
        phone=UITheme.field(); academy=UITheme.field();
        password=UITheme.passField();

        JLabel emailHint = hint("e.g. owner@gmail.com");
        JLabel phoneHint = hint("10-digit Indian mobile number");
        JLabel passHint  = hint("Minimum 6 characters");

        JPanel form = UITheme.cardPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill=GridBagConstraints.HORIZONTAL; gbc.weightx=1.0; gbc.insets=new Insets(2,0,2,0);

        Object[][] rows = {
            {"\uD83D\uDC64  Full Name",    name,     null},
            {"\uD83D\uDCE7  Email",        email,    emailHint},
            {"\uD83D\uDCF1  Phone",        phone,    phoneHint},
            {"\uD83C\uDFDF  Academy Name", academy,  null},
            {"\uD83D\uDD12  Password",     password, passHint}
        };
        int r=0;
        for (Object[] row : rows) {
            JLabel lbl=new JLabel((String)row[0]);
            lbl.setFont(UITheme.fSmall()); lbl.setForeground(UITheme.TEXT_DIM);
            lbl.setBorder(BorderFactory.createEmptyBorder(6,2,0,0));
            gbc.gridx=0; gbc.gridy=r++; form.add(lbl,gbc);
            gbc.gridy=r++;               form.add((JComponent)row[1],gbc);
            if (row[2]!=null) { gbc.gridy=r++; form.add((JLabel)row[2],gbc); }
        }

        JPanel wrap=new JPanel(new BorderLayout()); wrap.setBackground(UITheme.BG_DARK);
        wrap.setBorder(BorderFactory.createEmptyBorder(14,26,8,26)); wrap.add(form);

        JPanel btns=new JPanel(new GridLayout(1,2,12,0)); btns.setBackground(UITheme.BG_DARK);
        btns.setBorder(BorderFactory.createEmptyBorder(0,26,20,26));
        JButton back=UITheme.btn("\u2190 Back",UITheme.BTN_GRAY);
        JButton reg =UITheme.btn("\u2705 Register",UITheme.ACCENT);
        reg.setForeground(UITheme.BG_DARK);
        back.setPreferredSize(new Dimension(0,42)); reg.setPreferredSize(new Dimension(0,42));
        btns.add(back); btns.add(reg);

        bg.add(wrap,BorderLayout.CENTER); bg.add(btns,BorderLayout.SOUTH);
        setContentPane(bg);

        reg.addActionListener(e -> registerOwner());
        back.addActionListener(e -> { dispose(); new OwnerChoice(); });
        setVisible(true);
    }

    private JLabel hint(String text) {
        JLabel l=new JLabel("  "+text); l.setFont(UITheme.fSmall()); l.setForeground(new Color(100,120,140)); return l;
    }

    private void registerOwner() {
        String n=name.getText().trim(), e=email.getText().trim(),
               p=phone.getText().trim(), a=academy.getText().trim(),
               pw=new String(password.getPassword());

        // Validate name/email/phone/password (academy name acts as "code" slot)
        if (!UITheme.Validator.name(n))     { JOptionPane.showMessageDialog(this,"\u274C Full name must be at least 2 characters."); return; }
        if (!UITheme.Validator.email(e))    { JOptionPane.showMessageDialog(this,"\u274C Enter a valid email address."); return; }
        if (!UITheme.Validator.phone(p))    { JOptionPane.showMessageDialog(this,"\u274C Enter a valid 10-digit Indian mobile number."); return; }
        if (a.isEmpty())                    { JOptionPane.showMessageDialog(this,"\u274C Academy name cannot be empty."); return; }
        if (!UITheme.Validator.password(pw)){ JOptionPane.showMessageDialog(this,"\u274C Password must be at least 6 characters."); return; }

        try {
            Connection con=DBConnection.getConnection();
            PreparedStatement ps=con.prepareStatement("SELECT id FROM users WHERE email=?");
            ps.setString(1,e);
            if (ps.executeQuery().next()) { JOptionPane.showMessageDialog(this,"\u274C Email already registered."); return; }

            String code="ACAD"+(1000+new Random().nextInt(9000));
            PreparedStatement pa=con.prepareStatement(
                "INSERT INTO academy (academy_name,owner_email,academy_code) VALUES(?,?,?)");
            pa.setString(1,a); pa.setString(2,e); pa.setString(3,code); pa.executeUpdate();

            PreparedStatement pu=con.prepareStatement(
                "INSERT INTO users (role,name,email,phone,password,academy_code) VALUES(?,?,?,?,?,?)");
            pu.setString(1,"OWNER"); pu.setString(2,n); pu.setString(3,e);
            pu.setString(4,p); pu.setString(5,pw); pu.setString(6,code);
            pu.executeUpdate();

            JOptionPane.showMessageDialog(this,
                "\uD83C\uDF89 Registered!\n\nAcademy Code:  " + code +
                "\n\nShare this code with your players and coaches.");
        } catch (Exception ex) { ex.printStackTrace(); }
    }
}
