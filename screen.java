import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.GridBagLayout;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.concurrent.TimeUnit;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

public class screen extends JPanel {
    private static final Color BLUE = new Color(25, 42, 216);
    private static final Color INK = new Color(16, 21, 63);
    private static final Color PAPER = new Color(255, 250, 225);
    private static final Color YELLOW = new Color(255, 220, 70);
    private static final Font TYPE = new Font(Font.MONOSPACED, Font.BOLD, 16);

    private enum Round { SETUP, READY, RUNNING, RESULT }

    private final JButton back = new JButton("<- BACK");
    private final JTextField seconds = new JTextField("5", 10);
    private final JLabel validation = label(" ");
    private final JPanel setup = new JPanel(new GridBagLayout());
    private final JLabel board = new JLabel("", SwingConstants.CENTER);
    private Round round = Round.SETUP;
    private long targetSeconds;
    private long startedAt;

    public screen(int width, int height) {
        super(new BorderLayout(0, 12));
        setPreferredSize(new Dimension(width, height));
        setBackground(BLUE);
        setBorder(BorderFactory.createEmptyBorder(18, 20, 20, 20));

        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);
        JLabel title = label("TIMER GAME");
        title.setHorizontalAlignment(SwingConstants.LEFT);
        title.setForeground(PAPER);
        title.setFont(TYPE.deriveFont(24f));
        styleButton(back);
        back.setVisible(false);
        back.addActionListener(event -> showSetup());
        toolbar.add(title, BorderLayout.WEST);
        toolbar.add(back, BorderLayout.EAST);
        add(toolbar, BorderLayout.NORTH);

        JPanel form = new JPanel(new java.awt.GridLayout(0, 1, 0, 12));
        form.setBackground(PAPER);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(INK, 3),
                BorderFactory.createEmptyBorder(24, 32, 18, 32)));
        JLabel prompt = label("How many seconds?");
        prompt.setLabelFor(seconds);
        seconds.setFont(TYPE);
        seconds.setHorizontalAlignment(JTextField.CENTER);
        seconds.addActionListener(event -> armRound());
        JButton ready = new JButton("SET TARGET");
        styleButton(ready);
        ready.addActionListener(event -> armRound());
        validation.setForeground(new Color(153, 27, 28));
        form.add(prompt);
        form.add(seconds);
        form.add(ready);
        form.add(validation);
        setup.setOpaque(false);
        setup.add(form);

        board.setOpaque(true);
        board.setFont(TYPE.deriveFont(20f));
        board.setForeground(INK);
        board.setBorder(BorderFactory.createMatteBorder(3, 3, 7, 7, INK));
        board.setFocusable(true);
        board.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent event) {
                if (SwingUtilities.isLeftMouseButton(event)) {
                    advanceRound();
                }
            }
        });
        board.getInputMap(JComponent.WHEN_FOCUSED).put(
                KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0, true), "advance");
        board.getActionMap().put("advance", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent event) {
                advanceRound();
            }
        });

        add(setup, BorderLayout.CENTER);
    }

    private static JLabel label(String text) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setForeground(INK);
        label.setFont(TYPE);
        return label;
    }

    private static void styleButton(JButton button) {
        button.setFont(TYPE);
        button.setForeground(INK);
        button.setBackground(YELLOW);
        button.setContentAreaFilled(false);
        button.setOpaque(true);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(2, 2, 4, 4, INK),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)));
    }

    private void armRound() {
        try {
            targetSeconds = Integer.parseInt(seconds.getText().trim());
            if (targetSeconds <= 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException exception) {
            validation.setText("Enter a positive whole number.");
            seconds.requestFocusInWindow();
            seconds.selectAll();
            return;
        }

        round = Round.READY;
        showBoard(PAPER, "READY", "Target: " + targetSeconds + " s", "Click or press Space to start.");
        remove(setup);
        add(board, BorderLayout.CENTER);
        back.setVisible(true);
        revalidate();
        repaint();
        board.requestFocusInWindow();
    }

    private void showSetup() {
        round = Round.SETUP;
        startedAt = 0;
        validation.setText(" ");
        remove(board);
        add(setup, BorderLayout.CENTER);
        back.setVisible(false);
        revalidate();
        repaint();
        seconds.requestFocusInWindow();
        seconds.selectAll();
    }

    private void advanceRound() {
        long now = System.nanoTime();
        switch (round) {
            case READY:
            case RESULT:
                startedAt = now;
                round = Round.RUNNING;
                showBoard(YELLOW, "GO!", "Target: " + targetSeconds + " s", "Click or press Space to stop.");
                break;
            case RUNNING:
                long elapsed = TimeUnit.NANOSECONDS.toMillis(now - startedAt);
                long difference = elapsed - TimeUnit.SECONDS.toMillis(targetSeconds);
                String score = difference == 0 ? "Right on time!"
                        : Math.abs(difference) + " ms " + (difference < 0 ? "early" : "late");
                round = Round.RESULT;
                showBoard(PAPER, score, "Elapsed: " + elapsed + " ms &nbsp; / &nbsp; Target: "
                        + targetSeconds + " s", "Click or press Space to try again.");
                break;
            case SETUP:
                break;
        }
    }

    private void showBoard(Color color, String heading, String detail, String hint) {
        board.setBackground(color);
        board.setText("<html><div style='text-align:center'><span style='font-size:30pt'>"
                + heading + "</span><br><br>" + detail + "<br><br>" + hint + "</div></html>");
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        graphics.setColor(new Color(77, 92, 234));
        for (int row = 8; row < getHeight(); row += 16) {
            for (int column = 8; column < getWidth(); column += 16) {
                graphics.fillRect(column, row, 2, 2);
            }
        }
    }
}
