import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.*;
import java.sql.*;
import javax.imageio.ImageIO;

/**
 * Profile screen — works for all roles (OWNER, COACH, PLAYER).
 * Lets users update name, phone, password and upload a profile photo.
 * Requires column: ALTER TABLE users ADD COLUMN IF NOT EXISTS photo_path VARCHAR(300);
 */
public class ProfileScreen extends JFrame {

    private final String userEmail;
    private final String userRole;
    private String newPhotoPath = null;

    private JTextField nameField, phoneField;
    private JPasswordField passField, confirmField;
    private JLabel photoLabel;
    private JLabel academyLbl;

    // 120×120 circular avatar display
    private BufferedImage avatarImage = null;

    public ProfileScreen(String email, String role) {
        this.userEmail = email;
        this.userRole  = role;

        setTitle("My Profile");
        setSize(500, 600);
        setLocationRelativeTo(null);
        setResizable(true);
        setMinimumSize(new Dimension(440, 500));

        JPanel bg = new JPanel(new BorderLayout());
        bg.setBackground(UITheme.BG_DARK);

        String icon = role.equals("OWNER")  ? "\uD83C\uDFDB"
                    : role.equals("COACH")  ? "\uD83C\uDF3F"
                    : "\u26BD";
        bg.add(UITheme.headerPanel(icon, "My Profile", "Update your details and profile photo"),
               BorderLayout.NORTH);

        // ── Avatar circle ──────────────────────────────────────────────────────
        photoLabel = new JLabel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int sz = Math.min(getWidth(), getHeight());
                // Clip to circle
                g2.setClip(new java.awt.geom.Ellipse2D.Float(0,0,sz,sz));
                if (avatarImage != null) {
                    g2.drawImage(avatarImage, 0, 0, sz, sz, null);
                } else {
                    g2.setColor(UITheme.BG_CARD);
                    g2.fillOval(0,0,sz,sz);
                    g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 40));
                    g2.setColor(UITheme.TEXT_DIM);
                    FontMetrics fm = g2.getFontMetrics();
                    g2.drawString(icon, (sz-fm.stringWidth(icon))/2, sz/2+fm.getAscent()/2-4);
                }
                // Gold ring
                g2.setClip(null);
                g2.setColor(UITheme.ACCENT);
                g2.setStroke(new BasicStroke(2.5f));
                g2.drawOval(1,1,sz-3,sz-3);
                g2.dispose();
            }
        };
        photoLabel.setPreferredSize(new Dimension(110,110));
        photoLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        photoLabel.setToolTipText("Click to change photo");

        JButton changePhoto = UITheme.btn("\uD83D\uDDBC Change Photo", UITheme.BTN_TEAL);
        changePhoto.setPreferredSize(new Dimension(150,34));

        JPanel avatarPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 10));
        avatarPanel.setBackground(UITheme.BG_DARK);
        avatarPanel.add(photoLabel); avatarPanel.add(changePhoto);

        academyLbl = new JLabel("Academy: …", JLabel.CENTER);
        academyLbl.setFont(UITheme.fSmall()); academyLbl.setForeground(UITheme.ACCENT);

        // ── Form ──────────────────────────────────────────────────────────────
        nameField    = UITheme.field();
        phoneField   = UITheme.field();
        passField    = UITheme.passField();
        confirmField = UITheme.passField();

        JPanel form = UITheme.cardPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill=GridBagConstraints.HORIZONTAL; gbc.weightx=1.0; gbc.insets=new Insets(4,0,4,0);

        Object[][] rows = {
            {"\uD83D\uDC64  Full Name",        nameField},
            {"\uD83D\uDCF1  Phone",             phoneField},
            {"\uD83D\uDD12  New Password",       passField},
            {"\uD83D\uDD04  Confirm Password",   confirmField}
        };
        int r=0;
        for (Object[] row : rows) {
            JLabel lbl=new JLabel((String)row[0]);
            lbl.setFont(UITheme.fSmall()); lbl.setForeground(UITheme.TEXT_DIM);
            lbl.setBorder(BorderFactory.createEmptyBorder(6,2,0,0));
            gbc.gridx=0; gbc.gridy=r++; form.add(lbl,gbc);
            gbc.gridy=r++;               form.add((JComponent)row[1],gbc);
        }
        JLabel passNote = new JLabel("  Leave password blank to keep current password");
        passNote.setFont(UITheme.fSmall()); passNote.setForeground(new Color(100,120,140));
        gbc.gridy=r++; form.add(passNote, gbc);

        JPanel formWrap = new JPanel(new BorderLayout());
        formWrap.setBackground(UITheme.BG_DARK);
        formWrap.setBorder(BorderFactory.createEmptyBorder(0,22,8,22));

        JPanel topSection = new JPanel(new BorderLayout());
        topSection.setBackground(UITheme.BG_DARK);
        topSection.add(avatarPanel, BorderLayout.NORTH);
        topSection.add(academyLbl, BorderLayout.CENTER);
        formWrap.add(topSection, BorderLayout.NORTH);
        formWrap.add(form, BorderLayout.CENTER);
        bg.add(formWrap, BorderLayout.CENTER);

        // ── Buttons ───────────────────────────────────────────────────────────
        JPanel btns = new JPanel(new GridLayout(1,2,12,0));
        btns.setBackground(UITheme.BG_DARK);
        btns.setBorder(BorderFactory.createEmptyBorder(0,26,20,26));
        JButton save  = UITheme.btn("\uD83D\uDCBE Save Changes", UITheme.BTN_GREEN);
        JButton close = UITheme.btn("\u2190 Close",              UITheme.BTN_GRAY);
        save.setPreferredSize(new Dimension(0,42)); close.setPreferredSize(new Dimension(0,42));
        btns.add(close); btns.add(save);
        bg.add(btns, BorderLayout.SOUTH);

        setContentPane(bg);

        changePhoto.addActionListener(e -> selectPhoto());
        photoLabel.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) { selectPhoto(); }
        });
        save.addActionListener(e  -> saveProfile());
        close.addActionListener(e -> dispose());

        loadProfile();
        setVisible(true);
    }

    private void loadProfile() {
        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(
                "SELECT u.name, u.phone, u.academy_code, u.photo_path, a.academy_name " +
                "FROM users u LEFT JOIN academy a ON a.academy_code=u.academy_code " +
                "WHERE u.email=?");
            ps.setString(1, userEmail);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                nameField.setText(rs.getString("name"));
                phoneField.setText(rs.getString("phone"));
                String code = rs.getString("academy_code");
                String aName = rs.getString("academy_name");
                academyLbl.setText("Academy: " + (aName!=null?aName:"") +
                    (code!=null?"  |  Code: "+code:""));
                String photo = rs.getString("photo_path");
                if (photo!=null && new java.io.File(photo).exists()) {
                    avatarImage = ImageIO.read(new java.io.File(photo));
                    photoLabel.repaint();
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void selectPhoto() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
            "Images (PNG, JPG)", "png","jpg","jpeg"));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File f = chooser.getSelectedFile();
            try {
                String dir = System.getProperty("user.dir") + "/uploads/photos/";
                new File(dir).mkdirs();
                String dest = dir + System.currentTimeMillis() + "_" + f.getName();
                Files.copy(f.toPath(), Paths.get(dest), StandardCopyOption.REPLACE_EXISTING);
                newPhotoPath = dest;
                avatarImage  = ImageIO.read(new File(dest));
                photoLabel.repaint();
            } catch (Exception ex) { ex.printStackTrace(); }
        }
    }

    private void saveProfile() {
        String n  = nameField.getText().trim();
        String p  = phoneField.getText().trim();
        String pw = new String(passField.getPassword());
        String cf = new String(confirmField.getPassword());

        if (!UITheme.Validator.name(n))  { JOptionPane.showMessageDialog(this,"\u274C Name must be at least 2 characters."); return; }
        if (!UITheme.Validator.phone(p)) { JOptionPane.showMessageDialog(this,"\u274C Enter a valid 10-digit phone number."); return; }
        if (!pw.isEmpty()) {
            if (!UITheme.Validator.password(pw)) { JOptionPane.showMessageDialog(this,"\u274C Password must be at least 6 characters."); return; }
            if (!pw.equals(cf))                  { JOptionPane.showMessageDialog(this,"\u274C Passwords do not match."); return; }
        }

        try {
            Connection con = DBConnection.getConnection();
            StringBuilder sql = new StringBuilder("UPDATE users SET name=?, phone=?");
            if (!pw.isEmpty())        sql.append(", password=?");
            if (newPhotoPath!=null)   sql.append(", photo_path=?");
            sql.append(" WHERE email=?");

            PreparedStatement ps = con.prepareStatement(sql.toString());
            int idx=1;
            ps.setString(idx++, n);
            ps.setString(idx++, p);
            if (!pw.isEmpty())       ps.setString(idx++, pw);
            if (newPhotoPath!=null)  ps.setString(idx++, newPhotoPath);
            ps.setString(idx, userEmail);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "\u2705 Profile updated successfully!");
        } catch (Exception e) { e.printStackTrace(); }
    }
}
