import javax.swing.*;
import java.awt.*;

public class PackagePanel extends JPanel {
    private JRadioButton studentButton;
    private JRadioButton weeklyButton;
    private JRadioButton vipButton;

    public PackagePanel() {
        setBorder(BorderFactory.createTitledBorder("Choose Package"));
        setLayout(new GridLayout(3, 1));

        ButtonGroup group = new ButtonGroup();
        studentButton = new JRadioButton("Student - RM8/load (6kg/load)", true);
        weeklyButton = new JRadioButton("Weekly Bundle - RM10/load (8kg/load)");
        vipButton = new JRadioButton("VIP - RM12/load (10kg/load)");

        group.add(studentButton);
        group.add(weeklyButton);
        group.add(vipButton);

        add(studentButton);
        add(weeklyButton);
        add(vipButton);
    }

    public LaundryPackage getSelectedPackage() {
        if (weeklyButton.isSelected()) {
            return new WeeklyBundlePackage();
        }
        if (vipButton.isSelected()) {
            return new VipPackage();
        }
        return new StudentPackage();
    }

    public void reset() {
        studentButton.setSelected(true);
    }
}
