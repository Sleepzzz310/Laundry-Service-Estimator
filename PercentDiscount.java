public class PercentDiscount implements Discountable{
    private double percentage;

    public PercentDiscount(double percentage) {
        if (percentage < 0 || percentage > 100) {
            System.out.println("The percentage of discount should in range of 0 to 100");
            this.percentage = 0;
        } else {
            this.percentage = percentage;
        }
    }

    public double getDiscount(double amount) {
        return Math.max(0, amount) * percentage / 100;
    }

    public String getDescription() {
        return percentage + "% of discount";
    }

    public double getPercentage() {
        return percentage;
    }
}