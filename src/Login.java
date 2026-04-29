import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class Login extends JFrame {

    JTextField email;
    JPasswordField password;
    String role;

    public Login(String role) {
        this.role = role;
        String icon = role.equals("OWNER") ? "\uD83C\uDFDB"
                    : role.equals("PLAYER")? "\u26BD" : "\uD83C\uDF3F";

        setTitle(cap(role) + " Login");
        setSize(420, 400);
        setLocationRelativeTo(null);
        setResizable(true);
        setMinimumSize(new Dimension(360, 300));  // ✅

        JPanel bg = new JPanel(new BorderLayout());
        bg.setBackground(UITheme.BG_DARK);
        bg.add(UITheme.headerPanel(icon, cap(role) + " Login", "Enter your credentials to continue"),
               BorderLayout.NORTH);

        email    = UITheme.field();
        password = UITheme.passField();

        JPanel form = UITheme.cardPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        gbc.insets = new Insets(5,0,5,0); gbc.gridx = 0;

        gbc.gridy=0; form.add(lbl("\uD83D\uDCE7  Email Address"), gbc);
        gbc.gridy=1; form.add(email, gbc);
        gbc.gridy=2; form.add(lbl("\uD83D\uDD12  Password"), gbc);
        gbc.gridy=3; form.add(password, gbc);

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setBackground(UITheme.BG_DARK);
        wrap.setBorder(BorderFactory.createEmptyBorder(20,30,10,30));
        wrap.add(form, BorderLayout.CENTER);

        JButton back  = UITheme.btn("\u2190  Back",   UITheme.BTN_GRAY);
        JButton login = UITheme.btn("\uD83D\uDD10  Login", UITheme.BTN_BLUE);
        back.setPreferredSize(new Dimension(0,42)); login.setPreferredSize(new Dimension(0,42));

        JPanel btns = new JPanel(new GridLayout(1,2,12,0));
        btns.setBackground(UITheme.BG_DARK);
        btns.setBorder(BorderFactory.createEmptyBorder(0,30,24,30));
        btns.add(back); btns.add(login);

        bg.add(wrap, BorderLayout.CENTER);
        bg.add(btns, BorderLayout.SOUTH);
        setContentPane(bg);

        login.addActionListener(e -> loginUser());
        back.addActionListener(e  -> {
            dispose();
            if (role.equals("OWNER"))       new OwnerChoice();
            else if (role.equals("PLAYER")) new PlayerChoice();
            else                            new CoachChoice();
        });
        getRootPane().setDefaultButton(login);
        setVisible(true);
    }

    private JLabel lbl(String t) {
        JLabel l = new JLabel(t); l.setFont(UITheme.fSmall());
        l.setForeground(UITheme.TEXT_DIM);
        l.setBorder(BorderFactory.createEmptyBorder(4,2,0,0)); return l;
    }
    private String cap(String s) {
        return s.charAt(0) + s.substring(1).toLowerCase();
    }

    private void loginUser() {
        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(
                "SELECT * FROM users WHERE email=? AND password=? AND role=?");
            ps.setString(1, email.getText());
            ps.setString(2, new String(password.getPassword()));
            ps.setString(3, role);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                String emailFromDB = rs.getString("email");
                JOptionPane.showMessageDialog(this,
                    "\u2705 Welcome, " + rs.getString("name") + "!");
                dispose();
                if (role.equals("OWNER"))       new DashboardAdmin(emailFromDB);
                else if (role.equals("PLAYER")) new DashboardPlayer(emailFromDB);
                else                            new DashboardCoach(emailFromDB);
            } else {
                JOptionPane.showMessageDialog(this,
                    "\u274C Invalid credentials. Please try again.",
                    "Login Failed", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) { e.printStackTrace(); }
    }
}
