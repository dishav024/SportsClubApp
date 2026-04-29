import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        UITheme.applyGlobalTheme();
        SwingUtilities.invokeLater(() -> new RoleSelection());
    }
}
