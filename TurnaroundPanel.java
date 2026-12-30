import javax.swing.*;
import java.awt.*;

public class TurnaroundPanel extends JPanel {
    private JRadioButton standardButton;
    private JRadioButton expressButton;

    public TurnaroundPanel() {
        setBorder(BorderFactory.createTitledBorder("Turnaround"));
        setLayout(new GridLayout(2, 1));

        ButtonGroup group = new ButtonGroup();
        standardButton = new JRadioButton("Standard 24h (Free)", true);
        expressButton = new JRadioButton("Express Same-Day (RM 6.00)");

        group.add(standardButton);
        group.add(expressButton);

        add(standardButton);
        add(expressButton);
    }

    public String getTurnaroundType() {
        return expressButton.isSelected() ? "Express Same-Day" : "Standard 24h";
    }

    public double getTurnaroundCost() {
        return expressButton.isSelected() ? 6.00 : 0.00;
    }

    public void reset() {
        standardButton.setSelected(true);
    }
}