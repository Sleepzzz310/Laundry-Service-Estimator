public class VipPackage extends LaundryPackage {
    public VipPackage() {
        super("VIP", 12.00, 10.00);
    }

    @Override
    public double calculateLoadCost(int loads) {
        return loads * pricePerLoad;
    }

    @Override
    public double getDeliveryFee(double distance) {
        return 0.00;
    }

    @Override
    public double getOverweightFee(int loads, double weight) {
        return 0.00;
    }
}
