import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class AddSport extends JFrame {

    JTextField sportName, academyCode;

    public AddSport() {
        setTitle("Add Sport");
        setSize(400, 290);
        setLocationRelativeTo(null);
        setResizable(true);
        setMinimumSize(new Dimension(360, 300));

        JPanel bg = new JPanel(new BorderLayout());
        bg.setBackground(UITheme.BG_DARK);

        bg.add(UITheme.headerPanel("\u26BD", "Add Sport", "Register a new sport to the academy"), BorderLayout.NORTH);

        sportName   = UITheme.field();
        academyCode = UITheme.field();

        JPanel form = UITheme.cardPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        gbc.insets = new Insets(5, 0, 5, 0);

        JLabel l1 = new JLabel("\uD83C\uDFC5  Sport Name");
        l1.setFont(UITheme.fSmall()); l1.setForeground(UITheme.TEXT_DIM);
        JLabel l2 = new JLabel("\uD83C\uDFDF  Academy Code");
        l2.setFont(UITheme.fSmall()); l2.setForeground(UITheme.TEXT_DIM);

        gbc.gridx=0; gbc.gridy=0; form.add(l1, gbc);
        gbc.gridy=1; form.add(sportName, gbc);
        gbc.gridy=2; form.add(l2, gbc);
        gbc.gridy=3; form.add(academyCode, gbc);

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setBackground(UITheme.BG_DARK);
        wrap.setBorder(BorderFactory.createEmptyBorder(16,26,10,26));
        wrap.add(form, BorderLayout.CENTER);

        JPanel btns = new JPanel(new GridLayout(1,2,12,0));
        btns.setBackground(UITheme.BG_DARK);
        btns.setBorder(BorderFactory.createEmptyBorder(0,26,22,26));

        JButton back = UITheme.btn("\u2190 Back",       UITheme.BTN_GRAY);
        JButton add  = UITheme.btn("\u2795 Add Sport",  UITheme.ACCENT);
        add.setForeground(UITheme.BG_DARK);
        back.setPreferredSize(new Dimension(0,42));
        add.setPreferredSize(new Dimension(0,42));
        btns.add(back); btns.add(add);

        bg.add(wrap, BorderLayout.CENTER);
        bg.add(btns, BorderLayout.SOUTH);
        setContentPane(bg);

        add.addActionListener(e  -> saveSport());
        back.addActionListener(e -> dispose());

        setVisible(true);
    }

    private void saveSport() {
        try {
            if (sportName.getText().trim().isEmpty() || academyCode.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "\u26A0 Please fill all fields!"); return;
            }
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO sports (name, academy_code) VALUES (?, ?)");
            ps.setString(1, sportName.getText().trim());
            ps.setString(2, academyCode.getText().trim());
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "\u2705 Sport \"" + sportName.getText().trim() + "\" added!");
            sportName.setText(""); academyCode.setText("");
        } catch (Exception e) { e.printStackTrace(); }
    }
}
