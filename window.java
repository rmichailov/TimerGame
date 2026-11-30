import javax.swing.JFrame;

/** The desktop window for Timer Game. */
public class window extends JFrame {
    public window() {
        super("Timer Game");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        add(new screen(900, 620));
        pack();
        setMinimumSize(new java.awt.Dimension(530, 350));
        setLocationRelativeTo(null);
        setVisible(true);
    }
}
