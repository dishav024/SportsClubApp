import javax.swing.*;
import java.awt.*;

public class CoachScreen extends JFrame {
    public CoachScreen() {
        setTitle("Coach Panel");
        setSize(400, 300);
        setLocationRelativeTo(null);
        JPanel bg = new JPanel(new BorderLayout());
        bg.setBackground(UITheme.BG_DARK);
        JLabel lbl = new JLabel("Coach Screen", JLabel.CENTER);
        lbl.setForeground(UITheme.TEXT_PRIMARY);
        lbl.setFont(UITheme.fTitle());
        bg.add(lbl, BorderLayout.CENTER);
        setContentPane(bg);
        setVisible(true);
    }
}
