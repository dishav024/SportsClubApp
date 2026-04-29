import javax.swing.*;
import java.awt.*;

public class RoleSelection extends JFrame {

    public RoleSelection() {
        setTitle("Sports Club Management System");
        setSize(520, 500);
        setMinimumSize(new Dimension(420, 420));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(true);

        JPanel bg = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0,0, new Color(10,14,20), 0, getHeight(), new Color(17,24,39));
                g2.setPaint(gp); g2.fillRect(0,0,getWidth(),getHeight());
                g2.setColor(new Color(251,191,36, 15));
                g2.fillOval(-60,-60,260,260);
                g2.fillOval(getWidth()-120, getHeight()-120, 220, 220);
                g2.setColor(new Color(37,99,235, 10));
                g2.fillOval(getWidth()-180,-80,260,260);
                g2.dispose();
            }
        };
        bg.setOpaque(false);

        // Brand
        JPanel brand = new JPanel(new GridLayout(3,1,0,4));
        brand.setOpaque(false);
        brand.setBorder(BorderFactory.createEmptyBorder(40,30,24,30));
        JLabel trophy = new JLabel("\uD83C\uDFC6", JLabel.CENTER);
        trophy.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 52));
        JLabel title = new JLabel("SPORTS CLUB", JLabel.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(UITheme.TEXT_PRIMARY);
        JLabel sub = new JLabel("Management System", JLabel.CENTER);
        sub.setFont(UITheme.fSmall()); sub.setForeground(UITheme.ACCENT);
        brand.add(trophy); brand.add(title); brand.add(sub);

        // Divider
        JPanel divLine = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(UITheme.BORDER_COLOR); g.fillRect(40,0,getWidth()-80,1);
            }
        };
        divLine.setOpaque(false); divLine.setPreferredSize(new Dimension(0,8));

        JLabel prompt = new JLabel("Select your role to continue", JLabel.CENTER);
        prompt.setForeground(UITheme.TEXT_DIM); prompt.setFont(UITheme.fSmall());
        prompt.setBorder(BorderFactory.createEmptyBorder(8,0,16,0));

        // Role cards
        JPanel cards = new JPanel(new GridLayout(1,3,16,0));
        cards.setOpaque(false);
        cards.setBorder(BorderFactory.createEmptyBorder(0,36,36,36));

        JButton owner  = roleCard("\uD83C\uDFDB", "Owner",  UITheme.ACCENT);
        JButton player = roleCard("\u26BD", "Player", UITheme.BTN_BLUE);
        JButton coach  = roleCard("\uD83C\uDF3F", "Coach",  UITheme.BTN_GREEN);
        cards.add(owner); cards.add(player); cards.add(coach);

        JLabel footer = new JLabel("\u00A9 Sports Club System  \u2022  All Rights Reserved", JLabel.CENTER);
        footer.setFont(UITheme.fSmall()); footer.setForeground(new Color(50,65,85));
        footer.setBorder(BorderFactory.createEmptyBorder(0,0,14,0));

        JPanel mid = new JPanel(new BorderLayout());
        mid.setOpaque(false);
        mid.add(divLine, BorderLayout.NORTH);
        mid.add(prompt,  BorderLayout.CENTER);
        mid.add(cards,   BorderLayout.SOUTH);

        bg.add(brand,  BorderLayout.NORTH);
        bg.add(mid,    BorderLayout.CENTER);
        bg.add(footer, BorderLayout.SOUTH);

        setContentPane(bg);

        owner.addActionListener(e  -> { dispose(); new OwnerChoice(); });
        player.addActionListener(e -> { dispose(); new PlayerChoice(); });
        coach.addActionListener(e  -> { dispose(); new CoachChoice(); });

        setVisible(true);
    }

    private JButton roleCard(String icon, String label, Color accent) {
        final boolean[] hov = {false};
        JButton b = new JButton() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color bg = hov[0] ? new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 45)
                                  : new Color(22,30,41);
                g2.setColor(bg); g2.fillRoundRect(0,0,getWidth(),getHeight(),16,16);
                g2.setColor(hov[0] ? accent : UITheme.BORDER_COLOR);
                g2.setStroke(new BasicStroke(hov[0] ? 2f : 1f));
                g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,16,16);
                if (hov[0]) { g2.setColor(accent); g2.fillRoundRect(0,0,getWidth(),5,4,4); }
                g2.dispose(); super.paintComponent(g);
            }
        };
        b.setLayout(new GridLayout(3,1,0,6));
        b.setBorderPainted(false); b.setContentAreaFilled(false);
        b.setFocusPainted(false); b.setOpaque(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(130,140));
        b.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) { hov[0]=true;  b.repaint(); }
            public void mouseExited (java.awt.event.MouseEvent e) { hov[0]=false; b.repaint(); }
        });
        JLabel ic = new JLabel(icon,JLabel.CENTER);
        ic.setFont(new Font("Segoe UI Emoji",Font.PLAIN,34));
        JLabel nm = new JLabel(label,JLabel.CENTER);
        nm.setFont(new Font("Segoe UI",Font.BOLD,14)); nm.setForeground(UITheme.TEXT_PRIMARY);
        JLabel tap = new JLabel("Tap to enter",JLabel.CENTER);
        tap.setFont(UITheme.fSmall()); tap.setForeground(UITheme.TEXT_DIM);
        b.add(ic); b.add(nm); b.add(tap);
        return b;
    }
}
