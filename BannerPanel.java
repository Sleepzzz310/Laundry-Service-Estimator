import javax.swing.*;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

public class BannerPanel extends JPanel {
    private static final String DEFAULT_TITLE = "Welcome to Laundry Service Estimator";
    private static final String DEFAULT_SUBTITLE = "Fresh, fast, and transparent pricing — choose your package, wash options, and extras below";

    private static final Color PRIMARY_BLUE = new Color(0x4A90E2);
    private static final Color SECONDARY_TEAL = new Color(0x38B2AC);
    private static final Color SUBTITLE_COLOR = new Color(255, 255, 255, 230);

    private final JLabel titleLabel;
    private final JLabel subtitleLabel;

    public BannerPanel() {
        setOpaque(false);
        setLayout(new GridBagLayout());
        setBorder(BorderFactory.createEmptyBorder(18, 24, 18, 24));

        JPanel inner = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 0));
        inner.setOpaque(false);

        LaundryIconBadge iconBadge = new LaundryIconBadge();

        JPanel textBlock = new JPanel();
        textBlock.setOpaque(false);
        textBlock.setLayout(new BoxLayout(textBlock, BoxLayout.Y_AXIS));

        titleLabel = new JLabel(DEFAULT_TITLE);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 21));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 12));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        subtitleLabel = new JLabel(DEFAULT_SUBTITLE);
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitleLabel.setForeground(SUBTITLE_COLOR);
        subtitleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 12));
        subtitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        textBlock.add(titleLabel);
        textBlock.add(Box.createVerticalStrut(3));
        textBlock.add(subtitleLabel);

        inner.add(iconBadge);
        inner.add(textBlock);

        add(inner);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        // Soft blue (#4A90E2) to teal (#38B2AC) gradient header
        GradientPaint gradient = new GradientPaint(0, 0, PRIMARY_BLUE, w, h, SECONDARY_TEAL);
        g2.setPaint(gradient);
        g2.fillRect(0, 0, w, h);

        // Subtle decorative soap bubbles for a fresh laundry aesthetic
        g2.setColor(new Color(255, 255, 255, 26));
        g2.fill(new Ellipse2D.Double(w - 95, -30, 120, 120));
        g2.fill(new Ellipse2D.Double(w - 175, h - 38, 60, 60));
        g2.fill(new Ellipse2D.Double(28, h - 34, 68, 68));
        g2.fill(new Ellipse2D.Double(110, -18, 42, 42));

        g2.dispose();
        super.paintComponent(g);
    }

    public void reset() {
        titleLabel.setText(DEFAULT_TITLE);
        subtitleLabel.setText(DEFAULT_SUBTITLE);
    }

    private static class LaundryIconBadge extends JComponent {
        LaundryIconBadge() {
            setPreferredSize(new Dimension(48, 48));
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Translucent frosted tile
            g2.setColor(new Color(255, 255, 255, 48));
            g2.fill(new RoundRectangle2D.Double(0, 0, 47, 47, 14, 14));
            g2.setColor(new Color(255, 255, 255, 95));
            g2.setStroke(new BasicStroke(1.2f));
            g2.draw(new RoundRectangle2D.Double(0.6, 0.6, 45.8, 45.8, 14, 14));

            // Washing machine vector icon
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(new RoundRectangle2D.Double(12, 9, 24, 29, 5, 5));
            g2.drawLine(12, 16, 36, 16);

            // Control dots
            g2.fillOval(16, 11, 3, 3);
            g2.fillOval(21, 11, 3, 3);

            // Drum circle
            g2.draw(new Ellipse2D.Double(17.5, 20.5, 13, 13));

            // Water wave inside drum
            Path2D wave = new Path2D.Double();
            wave.moveTo(19.5, 27.5);
            wave.curveTo(21.5, 25.0, 23.0, 29.5, 24.5, 27.2);
            wave.curveTo(26.0, 25.2, 27.5, 28.0, 28.5, 27.0);
            g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(wave);

            g2.dispose();
        }
    }
}
