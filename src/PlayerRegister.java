import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class PlayerRegister extends JFrame {
    JTextField name=UITheme.field(), email=UITheme.field(), phone=UITheme.field(), code=UITheme.field();
    JPasswordField pass=UITheme.passField();

    public PlayerRegister() {
        super("Player Registration"); setSize(440,500); setLocationRelativeTo(null);
        setResizable(true); setMinimumSize(new Dimension(380,420));
        JPanel bg=new JPanel(new BorderLayout()); bg.setBackground(UITheme.BG_DARK);
        bg.add(UITheme.headerPanel("\u26BD","Player Registration","Join your sports academy"),BorderLayout.NORTH);
        bg.add(buildForm(),BorderLayout.CENTER);
        JPanel btns=new JPanel(new GridLayout(1,2,12,0));
        btns.setBackground(UITheme.BG_DARK); btns.setBorder(BorderFactory.createEmptyBorder(0,26,22,26));
        JButton back=UITheme.btn("\u2190 Back",UITheme.BTN_GRAY), reg=UITheme.btn("\u2705 Register",UITheme.BTN_GREEN);
        back.setPreferredSize(new Dimension(0,42)); reg.setPreferredSize(new Dimension(0,42));
        btns.add(back); btns.add(reg); bg.add(btns,BorderLayout.SOUTH);
        setContentPane(bg);
        reg.addActionListener(e->register());
        back.addActionListener(e->{dispose();new PlayerChoice();});
        setVisible(true);
    }

    JPanel buildForm() {
        JPanel form=UITheme.cardPanel(new GridBagLayout());
        GridBagConstraints g=new GridBagConstraints();
        g.fill=GridBagConstraints.HORIZONTAL; g.weightx=1; g.insets=new java.awt.Insets(4,0,4,0);
        String[][] rows={{"\uD83D\uDC64 Name",""},{"📧 Email",""},{"📱 Phone",""},
                         {"\uD83C\uDFDF Academy Code",""},{"🔒 Password",""}};
        JComponent[] fields={name,email,phone,code,pass};
        for(int i=0;i<rows.length;i++){
            JLabel l=new JLabel(rows[i][0]); l.setFont(UITheme.fSmall()); l.setForeground(UITheme.TEXT_DIM);
            g.gridy=i*2; form.add(l,g); g.gridy=i*2+1; form.add(fields[i],g);
        }
        JPanel wrap=new JPanel(new BorderLayout()); wrap.setBackground(UITheme.BG_DARK);
        wrap.setBorder(BorderFactory.createEmptyBorder(14,26,10,26)); wrap.add(form);
        return wrap;
    }

    void register() {
        String n=name.getText().trim(), e=email.getText().trim(), p=phone.getText().trim();
        String c=code.getText().trim(), pw=new String(pass.getPassword());
        if(!UITheme.Validator.name(n))    {err("Name must be at least 2 characters.");return;}
        if(!UITheme.Validator.email(e))   {err("Enter a valid email.");return;}
        if(!UITheme.Validator.phone(p))   {err("Enter a valid 10-digit mobile number.");return;}
        if(!UITheme.Validator.code(c))    {err("Academy code must be at least 4 characters.");return;}
        if(!UITheme.Validator.password(pw)){err("Password must be at least 6 characters.");return;}
        try {
            Connection con=DBConnection.getConnection();
            PreparedStatement chkAcad=con.prepareStatement("SELECT 1 FROM academy WHERE academy_code=?");
            chkAcad.setString(1,c);
            if(!chkAcad.executeQuery().next()){err("Invalid academy code.");return;}
            PreparedStatement chkEmail=con.prepareStatement("SELECT 1 FROM users WHERE email=?");
            chkEmail.setString(1,e);
            if(chkEmail.executeQuery().next()){err("Email already registered.");return;}
            PreparedStatement ps=con.prepareStatement(
                "INSERT INTO users(role,name,email,phone,password,academy_code) VALUES('PLAYER',?,?,?,?,?)");
            ps.setString(1,n);ps.setString(2,e);ps.setString(3,p);ps.setString(4,pw);ps.setString(5,c);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this,"\uD83C\uDF89 Registered successfully!");
        } catch(Exception ex){ex.printStackTrace();}
    }
    void err(String msg){JOptionPane.showMessageDialog(this,"\u274C "+msg);}
}
