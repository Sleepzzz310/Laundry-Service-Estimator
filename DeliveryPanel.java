import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;

public class DeliveryPanel extends JPanel {
    private static final double BASE_FEE = 5.00;
    private static final double BASE_DISTANCE_KM = 3.0;
    private static final double EXTRA_FEE_PER_KM = 1.00;

    private static final Color CARD_BG = new Color(0xFFFFFF);
    private static final Color TEXT_NAVY = new Color(0x243B53);
    private static final Color TEXT_MUTED = new Color(0x486581);
    private static final Color BG_LIGHT_BLUE = new Color(0xF0F7FC);
    private static final Color ACCENT_CYAN = new Color(0xD9F0FA);
    private static final Color INPUT_BORDER = new Color(0xC6E2F5);
    private static final Color DISABLED_BG = new Color(0xF1F5F9);
    private static final Color DISABLED_BORDER = new Color(0xE2E8F0);

    private final JCheckBox deliveryCheckBox;
    private final JLabel distanceLabel;
    private final JTextField distanceField;
    private final JLabel rateInfoLabel;

    public DeliveryPanel() {
        setBackground(CARD_BG);
        setOpaque(true);
        setLayout(new GridBagLayout());
        setBorder(BorderFactory.createEmptyBorder(10, 12, 12, 12));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.NORTHWEST;

        deliveryCheckBox = new JCheckBox("Include Pickup & Delivery");
        deliveryCheckBox.setFont(new Font("Segoe UI", Font.BOLD, 13));
        deliveryCheckBox.setForeground(TEXT_NAVY);
        deliveryCheckBox.setBackground(CARD_BG);
        deliveryCheckBox.setOpaque(false);
        deliveryCheckBox.setFocusPainted(false);
        deliveryCheckBox.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 10, 0);
        add(deliveryCheckBox, gbc);

        JPanel distanceBlock = new JPanel(new BorderLayout(0, 4));
        distanceBlock.setOpaque(false);

        distanceLabel = new JLabel("Distance (km)");
        distanceLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        distanceLabel.setForeground(TEXT_MUTED);

        distanceField = new JTextField(10);
        distanceField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        distanceField.setForeground(TEXT_NAVY);
        distanceField.setCaretColor(new Color(0x4A90E2));

        distanceBlock.add(distanceLabel, BorderLayout.NORTH);
        distanceBlock.add(distanceField, BorderLayout.CENTER);

        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 10, 0);
        add(distanceBlock, gbc);

        rateInfoLabel = new JLabel("RM 5.00 (<= 3 km), +RM 1.00/km");
        rateInfoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        rateInfoLabel.setForeground(TEXT_MUTED);
        rateInfoLabel.setOpaque(true);
        rateInfoLabel.setBackground(BG_LIGHT_BLUE);
        rateInfoLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ACCENT_CYAN, 1),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));

        gbc.gridy = 2;
        gbc.weighty = 1.0;
        gbc.insets = new Insets(0, 0, 0, 0);
        add(rateInfoLabel, gbc);

        updateDistanceFieldState(false);

        deliveryCheckBox.addItemListener(new ItemListener() {
            @Override
            public void itemStateChanged(ItemEvent e) {
                boolean selected = deliveryCheckBox.isSelected();
                updateDistanceFieldState(selected);
                if (!selected) {
                    distanceField.setText("");
                }
            }
        });
    }

    private void updateDistanceFieldState(boolean enabled) {
        distanceLabel.setEnabled(enabled);
        distanceField.setEnabled(enabled);
        distanceField.setBackground(enabled ? Color.WHITE : DISABLED_BG);
        Border border = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(enabled ? INPUT_BORDER : DISABLED_BORDER, 1),
                BorderFactory.createEmptyBorder(6, 9, 6, 9)
        );
        distanceField.setBorder(border);
    }

    public boolean isDeliverySelected() {
        return deliveryCheckBox.isSelected();
    }

    public boolean isDistanceEmpty() {
        return distanceField.getText().trim().isEmpty();
    }

    public double getDistance() {
        if (!deliveryCheckBox.isSelected()) {
            return 0.0;
        }
        return Double.parseDouble(distanceField.getText().trim());
    }

    public double getDeliveryFee() {
        if (!deliveryCheckBox.isSelected()) {
            return 0.00;
        }
        double distance = getDistance();
        if (distance <= BASE_DISTANCE_KM) {
            return BASE_FEE;
        }
        return BASE_FEE + (distance - BASE_DISTANCE_KM) * EXTRA_FEE_PER_KM;
    }

    public void reset() {
        deliveryCheckBox.setSelected(false);
        distanceField.setText("");
        updateDistanceFieldState(false);
    }
}
