import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.WindowEvent;

public class FocusTimer extends JFrame {
    private final JLabel minutesLabel;
    private final JLabel secondsLabel;
    private final JButton controlButton;
    private final JButton settingsButton;

    private Timer swingTimer;
    private int configuredMinutes = 45; // default 45 minutes
    private int remainingSeconds = configuredMinutes * 60;
    private boolean running = false;

    public FocusTimer() {
        super("Focus");

        // Pure black background with light text — minimal two-color scheme
        Color bgColor = Color.BLACK;
        Color digitColor = new Color(220, 220, 220);    // big digits
        Color primaryText = new Color(200, 200, 200);   // small labels

        // Top bar: title left, settings (⚙) right
        JLabel titleLabel = new JLabel("Focus");
        titleLabel.setForeground(primaryText);
        titleLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));

        settingsButton = createFlatButton("\u2699", primaryText); // gear icon
        settingsButton.setFont(new Font("SansSerif", Font.PLAIN, 18)); // make settings icon larger

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(bgColor);
        topBar.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        topBar.add(titleLabel, BorderLayout.WEST);
        topBar.add(settingsButton, BorderLayout.EAST);

        // Center timer
        minutesLabel = new JLabel(String.format("%02d", configuredMinutes), SwingConstants.RIGHT);
        secondsLabel = new JLabel("00", SwingConstants.LEFT);

        // Digit font reduced by another ~30% for an even more compact look
        Font digitFont = new Font("SansSerif", Font.BOLD, 62);
        minutesLabel.setFont(digitFont);
        secondsLabel.setFont(digitFont);
        minutesLabel.setForeground(digitColor);
        secondsLabel.setForeground(digitColor);

        // Delimiter between minutes and seconds
        JLabel colonLabel = new JLabel(":", SwingConstants.CENTER);
        colonLabel.setFont(digitFont);
        colonLabel.setForeground(digitColor);

        // Panel for the time using FlowLayout so components sit close to each other
        JPanel digitsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        digitsPanel.setBackground(bgColor);
        digitsPanel.setBorder(BorderFactory.createEmptyBorder(25, 10, 25, 10));
        digitsPanel.add(minutesLabel);
        digitsPanel.add(colonLabel);
        digitsPanel.add(secondsLabel);

        // Bottom control button
        controlButton = new JButton("Start Focus");
        controlButton.setFocusPainted(false);
        controlButton.setBackground(bgColor);
        controlButton.setForeground(primaryText);
        controlButton.setBorder(BorderFactory.createLineBorder(primaryText, 1));
        controlButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        controlButton.setOpaque(true);
        controlButton.setBorderPainted(false);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 10));
        bottomPanel.setBackground(bgColor);
        bottomPanel.add(controlButton);

        getContentPane().setBackground(bgColor);
        setLayout(new BorderLayout());
        add(topBar, BorderLayout.NORTH);
        add(digitsPanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        setupTimer();
        setupActions();
        updateDisplay();

        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        // Reduce overall window size by ~5%
        setSize(352, 238);
        setResizable(false); // lock maximize / resizing
        setAlwaysOnTop(true); // keep window always on top

        // Place window near top-right corner of primary screen
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int marginRight = 20;
        int marginTop = 40; // leave space for macOS menu bar
        int x = screenSize.width - getWidth() - marginRight;
        int y = marginTop;
        setLocation(x, y);
    }

    private JButton createFlatButton(String text, Color fg) {
        JButton button = new JButton(text);
        button.setFocusPainted(false);
        button.setContentAreaFilled(false);
        button.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));
        button.setForeground(fg);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorderPainted(false);
        return button;
    }

    private void setupTimer() {
        swingTimer = new Timer(1000, (ActionEvent e) -> {
            if (remainingSeconds > 0) {
                remainingSeconds--;
                updateDisplay();
            } else {
                swingTimer.stop();
                running = false;
                controlButton.setText("Start Focus");
                controlButton.setBackground(new Color(46, 204, 113));
                Toolkit.getDefaultToolkit().beep();
                JOptionPane.showMessageDialog(
                        FocusTimer.this,
                        "Time's up!",
                        "Focus Timer",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }
        });
    }

    private void setupActions() {
        controlButton.addActionListener(e -> {
            if (running) {
                stopTimer();
            } else {
                startTimer();
            }
        });

        settingsButton.addActionListener(e -> {
            if (running) {
                JOptionPane.showMessageDialog(
                        this,
                        "Stop the timer before changing the focus duration.",
                        "Timer Running",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            String input = JOptionPane.showInputDialog(
                    this,
                    "Focus duration in minutes (1–300):",
                    configuredMinutes
            );
            if (input == null) {
                return; // cancelled
            }

            int minutes;
            try {
                minutes = Integer.parseInt(input.trim());
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(
                        this,
                        "Please enter a valid number of minutes.",
                        "Invalid Input",
                        JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            if (minutes <= 0) {
                JOptionPane.showMessageDialog(
                        this,
                        "Minutes must be greater than zero.",
                        "Invalid Input",
                        JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            if (minutes > 300) { // 5 hours maximum
                JOptionPane.showMessageDialog(
                        this,
                        "Maximum allowed time is 300 minutes (5 hours).",
                        "Too Large",
                        JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            configuredMinutes = minutes;
            remainingSeconds = configuredMinutes * 60;
            updateDisplay();
        });
    }

    private void startTimer() {
        remainingSeconds = configuredMinutes * 60;
        updateDisplay();
        running = true;
        controlButton.setText("Stop");
        // keep background black, only text/border color changes
        controlButton.setBackground(Color.BLACK);
        swingTimer.start();
    }

    private void stopTimer() {
        if (swingTimer.isRunning()) {
            swingTimer.stop();
        }
        running = false;
        remainingSeconds = configuredMinutes * 60;
        updateDisplay();
        controlButton.setText("Start Focus");
        controlButton.setBackground(Color.BLACK);
    }

    @Override
    protected void processWindowEvent(WindowEvent e) {
        // Prevent minimizing by immediately restoring the window
        if (e.getID() == WindowEvent.WINDOW_ICONIFIED) {
            setState(Frame.NORMAL);
            return;
        }
        super.processWindowEvent(e);
    }

    private void updateDisplay() {
        int minutes = remainingSeconds / 60;
        int seconds = remainingSeconds % 60;
        minutesLabel.setText(String.format("%02d", minutes));
        secondsLabel.setText(String.format("%02d", seconds));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }
            new FocusTimer().setVisible(true);
        });
    }
}

