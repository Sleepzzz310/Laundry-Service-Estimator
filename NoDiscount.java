public class NoDiscount implements Discountable{
    public double getDiscount(double amount) {
        return 0.0;
    }

    public String getDescription() {
        return "No discount for you";
    }
}