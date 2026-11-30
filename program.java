import javax.swing.SwingUtilities;

/**
 * Runs Timer Game in a window.
 * @author Robert Michailov
 */
public class program {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(window::new);
    }
}
