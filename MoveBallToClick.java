import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

public class MoveBallToClick extends JPanel {

    private static final int BALL_RADIUS = 16;
    private static final int TARGET_RADIUS = 5;
    private static final double STEP_SIZE = 4.0;
    private static final int TIMER_DELAY_MS = 15;

    private double ballX;
    private double ballY;
    private boolean initialized = false;

    private Double targetX = null;
    private Double targetY = null;

    private final Timer timer;

    public MoveBallToClick() {
        setPreferredSize(new Dimension(700, 500));
        setBackground(Color.WHITE);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (!initialized) {
                    ballX = getWidth() / 2.0;
                    ballY = getHeight() / 2.0;
                    initialized = true;
                }

                targetX = (double) e.getX();
                targetY = (double) e.getY();

                if (!timer.isRunning()) {
                    timer.start();
                }

                repaint();
            }
        });

        timer = new Timer(TIMER_DELAY_MS, e -> stepTowardTarget());
    }

    private void stepTowardTarget() {
        if (targetX == null || targetY == null) {
            timer.stop();
            return;
        }

        double dx = targetX - ballX;
        double dy = targetY - ballY;

        if (Math.abs(dx) <= STEP_SIZE) {
            ballX = targetX;
        } else {
            ballX += Math.signum(dx) * STEP_SIZE;
        }

        if (Math.abs(dy) <= STEP_SIZE) {
            ballY = targetY;
        } else {
            ballY += Math.signum(dy) * STEP_SIZE;
        }

        repaint();

        if (ballX == targetX && ballY == targetY) {
            timer.stop();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (!initialized) {
            ballX = getWidth() / 2.0;
            ballY = getHeight() / 2.0;
            initialized = true;
        }

        if (targetX != null && targetY != null) {
            g.setColor(Color.RED);
            int tx = (int) Math.round(targetX - TARGET_RADIUS);
            int ty = (int) Math.round(targetY - TARGET_RADIUS);
            g.fillOval(tx, ty, TARGET_RADIUS * 2, TARGET_RADIUS * 2);
        }

        g.setColor(Color.BLUE);
        int bx = (int) Math.round(ballX - BALL_RADIUS);
        int by = (int) Math.round(ballY - BALL_RADIUS);
        g.fillOval(bx, by, BALL_RADIUS * 2, BALL_RADIUS * 2);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Move a Ball to the Clicked Point");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.add(new MoveBallToClick());
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}