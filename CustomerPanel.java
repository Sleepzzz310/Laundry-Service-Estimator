import javax.swing.*;
import java.awt.*;

public class CustomerPanel extends JPanel {

    private JTextField nameField;
    private JCheckBox memberCheckBox;

    public CustomerPanel() {

        setLayout(new GridLayout(2, 2, 5, 5));

        setBorder(
            BorderFactory.createTitledBorder(
                "Customer Information"
            )
        );

        JLabel nameLabel = new JLabel("Customer Name:");

        nameField = new JTextField(15);

        JLabel memberLabel = new JLabel("Membership:");

        memberCheckBox = new JCheckBox("Member");

        add(nameLabel);
        add(nameField);

        add(memberLabel);
        add(memberCheckBox);
    }

    public Customer getCustomer() {

        String name = nameField.getText();

        boolean member = memberCheckBox.isSelected();

        return new Customer(name, member);
    }

    public void reset() {

        nameField.setText("");

        memberCheckBox.setSelected(false);
    }
}