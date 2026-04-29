import javax.swing.*;
import java.awt.*;

public class PlayerChoice extends JFrame {
    public PlayerChoice() {
        super("Player Portal");
        setSize(380,300); setLocationRelativeTo(null); setResizable(true);
        setMinimumSize(new Dimension(320,260));
        JPanel bg=new JPanel(new BorderLayout()); bg.setBackground(UITheme.BG_DARK);
        bg.add(UITheme.headerPanel("\u26BD","Player Portal","Register or log in to your account"),BorderLayout.NORTH);
        JPanel btns=new JPanel(new GridLayout(2,1,0,14));
        btns.setBackground(UITheme.BG_DARK); btns.setBorder(BorderFactory.createEmptyBorder(28,50,36,50));
        JButton reg=UITheme.btn("\u2795  Register",UITheme.BTN_GREEN);
        JButton log=UITheme.btn("\uD83D\uDD10  Login",UITheme.BTN_BLUE);
        reg.setPreferredSize(new Dimension(0,46)); log.setPreferredSize(new Dimension(0,46));
        btns.add(reg); btns.add(log); bg.add(btns,BorderLayout.CENTER);
        setContentPane(bg);
        reg.addActionListener(e->{dispose();new PlayerRegister();});
        log.addActionListener(e->{dispose();new Login("PLAYER");});
        setVisible(true);
    }
}
