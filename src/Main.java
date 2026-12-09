import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import view.GameFrame;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Tampilan default Swing tetap dapat digunakan.
            }
            new GameFrame().setVisible(true);
        });
    }
}
