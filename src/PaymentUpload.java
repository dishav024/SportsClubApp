import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.nio.file.*;
import java.sql.*;

public class PaymentUpload extends JFrame {

    JTextField transactionId;
    JLabel fileLabel;
    String filePath = "";
    String playerEmail;

    public PaymentUpload(String email) {
        this.playerEmail = email;
        setTitle("Upload Payment");
        setSize(460, 360);
        setLocationRelativeTo(null);
        setResizable(true);
        setMinimumSize(new Dimension(400, 350));

        JPanel bg = new JPanel(new BorderLayout());
        bg.setBackground(UITheme.BG_DARK);

        bg.add(UITheme.headerPanel("\uD83D\uDCB3", "Upload Payment", "Submit your transaction screenshot"), BorderLayout.NORTH);

        transactionId = UITheme.field();
        fileLabel = new JLabel("No file selected");
        fileLabel.setFont(UITheme.fSmall()); fileLabel.setForeground(UITheme.TEXT_DIM);

        JButton chooseFile = UITheme.btn("\uD83D\uDCC1 Choose Screenshot", UITheme.BTN_TEAL);
        chooseFile.setPreferredSize(new Dimension(0, 38));

        JPanel form = UITheme.cardPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        gbc.insets = new Insets(5, 0, 5, 0);

        JLabel l1 = new JLabel("\uD83D\uDD22  Transaction ID");
        l1.setFont(UITheme.fSmall()); l1.setForeground(UITheme.TEXT_DIM);
        JLabel l2 = new JLabel("\uD83D\uDDBC  Payment Screenshot (PNG/JPG)");
        l2.setFont(UITheme.fSmall()); l2.setForeground(UITheme.TEXT_DIM);

        gbc.gridx=0; gbc.gridy=0; form.add(l1, gbc);
        gbc.gridy=1; form.add(transactionId, gbc);
        gbc.gridy=2; form.add(l2, gbc);
        gbc.gridy=3; form.add(chooseFile, gbc);
        gbc.gridy=4; form.add(fileLabel, gbc);

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setBackground(UITheme.BG_DARK);
        wrap.setBorder(BorderFactory.createEmptyBorder(16,26,10,26));
        wrap.add(form, BorderLayout.CENTER);

        JPanel btns = new JPanel(new GridLayout(1,2,12,0));
        btns.setBackground(UITheme.BG_DARK);
        btns.setBorder(BorderFactory.createEmptyBorder(0,26,22,26));

        JButton back   = UITheme.btn("\u2190 Back",          UITheme.BTN_GRAY);
        JButton submit = UITheme.btn("\uD83D\uDCE4 Submit",  UITheme.BTN_GREEN);
        back.setPreferredSize(new Dimension(0,42));
        submit.setPreferredSize(new Dimension(0,42));
        btns.add(back); btns.add(submit);

        bg.add(wrap, BorderLayout.CENTER);
        bg.add(btns, BorderLayout.SOUTH);
        setContentPane(bg);

        chooseFile.addActionListener(e -> selectFile());
        submit.addActionListener(e     -> savePayment());
        back.addActionListener(e       -> { dispose(); new DashboardPlayer(playerEmail); });

        setVisible(true);
    }

    private void selectFile() {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            String n = file.getName().toLowerCase();
            if (!(n.endsWith(".png") || n.endsWith(".jpg") || n.endsWith(".jpeg"))) {
                JOptionPane.showMessageDialog(this, "\u274C Only image files allowed! (PNG/JPG)"); return;
            }
            filePath = file.getAbsolutePath();
            fileLabel.setText("\u2705 " + file.getName());
            fileLabel.setForeground(UITheme.BTN_GREEN);
        }
    }

    private void savePayment() {
        try {
            if (filePath.isEmpty()) { JOptionPane.showMessageDialog(this, "\u26A0 Please select a screenshot!"); return; }
            if (transactionId.getText().trim().isEmpty()) { JOptionPane.showMessageDialog(this, "\u26A0 Enter a Transaction ID!"); return; }

            String uploadDir = System.getProperty("user.dir") + "/uploads/payments/";
            new File(uploadDir).mkdirs();
            String newFileName = System.currentTimeMillis() + "_" + new File(filePath).getName();
            String newPath = uploadDir + newFileName;
            Files.copy(Paths.get(filePath), Paths.get(newPath), StandardCopyOption.REPLACE_EXISTING);

            Connection con = DBConnection.getConnection();
            PreparedStatement check = con.prepareStatement("SELECT * FROM payments WHERE transaction_id=?");
            check.setString(1, transactionId.getText().trim());
            if (check.executeQuery().next()) { JOptionPane.showMessageDialog(this, "\u274C Transaction ID already exists!"); return; }

            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO payments (player_email, transaction_id, screenshot_path, status) VALUES (?, ?, ?, 'PENDING')");
            ps.setString(1, playerEmail);
            ps.setString(2, transactionId.getText().trim());
            ps.setString(3, newPath);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "\uD83C\uDF89 Payment Submitted! Awaiting admin approval.");
        } catch (Exception e) { e.printStackTrace(); }
    }
}
