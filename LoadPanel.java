import javax.swing.*;
import java.awt.*;

public class LoadPanel extends JPanel {
    private JTextField loadsField;
    private JTextField weightField;

    public LoadPanel() {
        setBorder(BorderFactory.createTitledBorder("Load Details"));
        setLayout(new GridLayout(2, 2, 5, 5));

        add(new JLabel("Number of loads:"));
        loadsField = new JTextField();
        add(loadsField);

        add(new JLabel("Total weight (kg):"));
        weightField = new JTextField();
        add(weightField);
    }

    public int getLoads() {
        return Integer.parseInt(loadsField.getText().trim());
    }

    public double getWeight() {
        return Double.parseDouble(weightField.getText().trim());
    }

    public void reset() {
        loadsField.setText("");
        weightField.setText("");
    }
}
