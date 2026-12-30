public class FixedDiscount implements Discountable{
    private double fixed;

    public FixedDiscount(double fixed){
        if (fixed < 0 ) {
            System.out.println("The fixed percentage of discount should be a positive value");
            this.fixed = 0;
        } else {
            this.fixed = fixed;
        }
    }

    public double getDiscount(double amount) {
        return Math.min(Math.max(0, amount), fixed);
    }

    public String getDescription() {
        return "RM " + fixed + " of discount";
    }

    public double getFixedAmount() {
        return fixed;
    }
}