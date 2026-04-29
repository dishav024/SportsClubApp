import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class SetFeeScreen extends JFrame {

    JTextField academyCode, amount;

    public SetFeeScreen() {
        setTitle("Set Academy Fee");
        setSize(400, 300);
        setLocationRelativeTo(null);
        setResizable(true);
        setMinimumSize(new Dimension(360, 300));

        JPanel bg = new JPanel(new BorderLayout());
        bg.setBackground(UITheme.BG_DARK);

        bg.add(UITheme.headerPanel("\uD83D\uDCB0", "Set Fee", "Define monthly fee for an academy"), BorderLayout.NORTH);

        academyCode = UITheme.field();
        amount      = UITheme.field();

        JPanel form = UITheme.cardPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        gbc.insets = new Insets(5, 0, 5, 0);

        JLabel l1 = new JLabel("\uD83C\uDFDF  Academy Code");
        l1.setFont(UITheme.fSmall()); l1.setForeground(UITheme.TEXT_DIM);
        JLabel l2 = new JLabel("\uD83D\uDCB5  Monthly Amount (\u20B9)");
        l2.setFont(UITheme.fSmall()); l2.setForeground(UITheme.TEXT_DIM);

        gbc.gridx=0; gbc.gridy=0; form.add(l1, gbc);
        gbc.gridy=1; form.add(academyCode, gbc);
        gbc.gridy=2; form.add(l2, gbc);
        gbc.gridy=3; form.add(amount, gbc);

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setBackground(UITheme.BG_DARK);
        wrap.setBorder(BorderFactory.createEmptyBorder(16,26,10,26));
        wrap.add(form, BorderLayout.CENTER);

        JPanel btns = new JPanel(new GridLayout(1,2,12,0));
        btns.setBackground(UITheme.BG_DARK);
        btns.setBorder(BorderFactory.createEmptyBorder(0,26,22,26));

        JButton back = UITheme.btn("\u2190 Back", UITheme.BTN_GRAY);
        JButton save = UITheme.btn("\uD83D\uDCBE Save Fee", UITheme.BTN_GREEN);
        back.setPreferredSize(new Dimension(0,42));
        save.setPreferredSize(new Dimension(0,42));
        btns.add(back); btns.add(save);

        bg.add(wrap, BorderLayout.CENTER);
        bg.add(btns, BorderLayout.SOUTH);
        setContentPane(bg);

        save.addActionListener(e -> saveFee());
        back.addActionListener(e -> dispose());

        setVisible(true);
    }

    private void saveFee() {
        try {
            if (academyCode.getText().trim().isEmpty() || amount.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "\u26A0 Please fill all fields!"); return;
            }
            int amt = Integer.parseInt(amount.getText().trim());
            Connection con = DBConnection.getConnection();
            // Upsert — fixes duplicate-row bug
            String query = "INSERT INTO fees (academy_code, amount) VALUES (?, ?) " +
                           "ON CONFLICT (academy_code) DO UPDATE SET amount = EXCLUDED.amount";
            PreparedStatement ps = con.prepareStatement(query);
            ps.setString(1, academyCode.getText().trim());
            ps.setInt(2, amt);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "\u2705 Fee set to \u20B9" + amt + " for " + academyCode.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "\u274C Amount must be a number!");
        } catch (Exception e) { e.printStackTrace(); }
    }
}
