import javax.swing.*;
import java.awt.*;

public class PromoPanel extends JPanel {

    private JTextField promoField;

    public PromoPanel() {

        setLayout(new GridLayout(1, 2, 5, 5));

        setBorder(
            BorderFactory.createTitledBorder(
                "Promotion Code"
            )
        );

        JLabel promoLabel = new JLabel("Promo Code:");

        promoField = new JTextField(10);

        add(promoLabel);
        add(promoField);
    }

    public String getPromoCode() {

        return promoField.getText().trim().toUpperCase();
    }

    public Discountable getPromoDiscount() {

        String code = getPromoCode();

        switch (code) {

            case "WASH10":
                return new PercentDiscount(10);

            case "FIRST5":
                return new FixedDiscount(5);

            case "":
                return new NoDiscount();

            default:
                throw new IllegalArgumentException(
                    "Invalid promo code: " + code
                );
        }
    }

    public void reset() {

        promoField.setText("");
    }
}