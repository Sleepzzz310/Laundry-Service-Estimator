import javax.swing.*;
import java.awt.*;

public class WashServicePanel extends JPanel {
    private JRadioButton washFoldButton;
    private JRadioButton delicateButton;
    private JRadioButton heavyBeddingButton;

    public WashServicePanel() {
        setBorder(BorderFactory.createTitledBorder("Wash Service"));
        setLayout(new GridLayout(3, 1));

        ButtonGroup group = new ButtonGroup();
        washFoldButton = new JRadioButton("Wash & Fold (RM 2.00)", true);
        delicateButton = new JRadioButton("Delicate Wash (RM 5.00)");
        heavyBeddingButton = new JRadioButton("Heavy Bedding (RM 8.00)");

        group.add(washFoldButton);
        group.add(delicateButton);
        group.add(heavyBeddingButton);

        add(washFoldButton);
        add(delicateButton);
        add(heavyBeddingButton);
    }

    public String getServiceName() {
        if (delicateButton.isSelected()) {
            return "Delicate Wash";
        }
        if (heavyBeddingButton.isSelected()) {
            return "Heavy Bedding";
        }
        return "Wash & Fold";
    }

    public double getServiceCost() {
        if (delicateButton.isSelected()) {
            return 5.00;
        }
        if (heavyBeddingButton.isSelected()) {
            return 8.00;
        }
        return 2.00;
    }

    public void reset() {
        washFoldButton.setSelected(true);
    }
}