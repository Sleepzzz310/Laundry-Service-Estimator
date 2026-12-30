public class WeeklyBundlePackage extends LaundryPackage {
    public WeeklyBundlePackage() {
        super("Weekly Bundle", 10.00, 8.00);
    }

    @Override
    public double calculateLoadCost(int loads) {
        int paidLoads = loads - (loads / 4);
        return paidLoads * pricePerLoad;
    }
}
