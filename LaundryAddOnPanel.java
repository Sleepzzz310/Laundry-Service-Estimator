import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class LaundryAddOnPanel extends JPanel {
    private JCheckBox softenerCheckBox;
    private JCheckBox stainCheckBox;
    private JCheckBox ironingCheckBox;
    private JCheckBox scentCheckBox;

    public LaundryAddOnPanel() {
        setBorder(BorderFactory.createTitledBorder("Add-Ons"));
        setLayout(new GridLayout(4, 1));

        softenerCheckBox = new JCheckBox("Fabric Softener (RM 2.00)");
        stainCheckBox = new JCheckBox("Stain Treatment (RM 4.00)");
        ironingCheckBox = new JCheckBox("Steam Ironing (RM 6.00)");
        scentCheckBox = new JCheckBox("Scent Booster (RM 1.50)");

        add(softenerCheckBox);
        add(stainCheckBox);
        add(ironingCheckBox);
        add(scentCheckBox);
    }

    public double getAddOnCost() {
        double total = 0.0;
        if (softenerCheckBox.isSelected()) {
            total += 2.00;
        }
        if (stainCheckBox.isSelected()) {
            total += 4.00;
        }
        if (ironingCheckBox.isSelected()) {
            total += 6.00;
        }
        if (scentCheckBox.isSelected()) {
            total += 1.50;
        }
        return total;
    }

    public String getSelectedAddOnsSummary() {
        List<String> selected = new ArrayList<>();
        if (softenerCheckBox.isSelected()) {
            selected.add("Fabric Softener");
        }
        if (stainCheckBox.isSelected()) {
            selected.add("Stain Treatment");
        }
        if (ironingCheckBox.isSelected()) {
            selected.add("Steam Ironing");
        }
        if (scentCheckBox.isSelected()) {
            selected.add("Scent Booster");
        }
        return selected.isEmpty() ? "None" : String.join(", ", selected);
    }

    public void reset() {
        softenerCheckBox.setSelected(false);
        stainCheckBox.setSelected(false);
        ironingCheckBox.setSelected(false);
        scentCheckBox.setSelected(false);
    }
}