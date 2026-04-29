import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.sql.*;

public class UploadVideo extends JFrame {

    String filePath = "";
    String playerEmail;
    JLabel fileLabel;

    public UploadVideo(String email) {
        this.playerEmail = email;
        setTitle("Upload Training Video");
        setSize(400, 290);
        setLocationRelativeTo(null);
        setResizable(true);
        setMinimumSize(new Dimension(400, 350));

        JPanel bg = new JPanel(new BorderLayout());
        bg.setBackground(UITheme.BG_DARK);

        bg.add(UITheme.headerPanel("\uD83C\uDFA5", "Upload Video", "Share your training video for coach review"), BorderLayout.NORTH);

        fileLabel = new JLabel("No video selected", JLabel.CENTER);
        fileLabel.setFont(UITheme.fSmall()); fileLabel.setForeground(UITheme.TEXT_DIM);

        JPanel center = new JPanel(new GridLayout(4, 1, 0, 14));
        center.setBackground(UITheme.BG_DARK);
        center.setBorder(BorderFactory.createEmptyBorder(24, 50, 16, 50));

        JLabel hint = new JLabel("\uD83D\uDCCC Select a video file to upload", JLabel.CENTER);
        hint.setFont(UITheme.fSmall()); hint.setForeground(UITheme.TEXT_DIM);

        JButton choose = UITheme.btn("\uD83D\uDCC1 Choose Video", UITheme.BTN_TEAL);
        JButton upload = UITheme.btn("\uD83D\uDCE4 Upload",       UITheme.BTN_GREEN);
        JButton back   = UITheme.btn("\u2190 Back",               UITheme.BTN_GRAY);
        choose.setPreferredSize(new Dimension(0, 40));
        upload.setPreferredSize(new Dimension(0, 40));
        back.setPreferredSize(new Dimension(0, 40));

        center.add(hint);
        center.add(choose);
        center.add(fileLabel);
        center.add(upload);

        bg.add(center, BorderLayout.CENTER);

        JPanel btmPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btmPanel.setBackground(UITheme.BG_DARK);
        btmPanel.add(back);
        bg.add(btmPanel, BorderLayout.SOUTH);

        setContentPane(bg);

        choose.addActionListener(e -> selectFile());
        upload.addActionListener(e -> saveVideo());
        back.addActionListener(e   -> { dispose(); new DashboardPlayer(playerEmail); });

        setVisible(true);
    }

    private void selectFile() {
        JFileChooser chooser = new JFileChooser();
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File f = chooser.getSelectedFile();
            filePath = f.getAbsolutePath();
            fileLabel.setText("\u2705 " + f.getName());
            fileLabel.setForeground(UITheme.BTN_GREEN);
        }
    }

    private void saveVideo() {
        try {
            if (filePath.isEmpty()) {
                JOptionPane.showMessageDialog(this, "\u26A0 Please select a video file first!");
                return;
            }
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO videos (player_email, video_path) VALUES (?, ?)");
            ps.setString(1, playerEmail);
            ps.setString(2, filePath);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "\uD83C\uDF89 Video uploaded successfully!");
            filePath = "";
            fileLabel.setText("No video selected");
            fileLabel.setForeground(UITheme.TEXT_DIM);
        } catch (Exception e) { e.printStackTrace(); }
    }
}
