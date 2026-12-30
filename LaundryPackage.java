public abstract class LaundryPackage {
    protected String packageName;
    protected double pricePerLoad;
    protected double kgPerLoad;

    public LaundryPackage(String packageName, double pricePerLoad, double kgPerLoad) {
        this.packageName = packageName;
        this.pricePerLoad = pricePerLoad;
        this.kgPerLoad = kgPerLoad;
    }

    public String getPackageName() {
        return packageName;
    }

    public double getKgPerLoad() {
        return kgPerLoad;
    }

    public abstract double calculateLoadCost(int loads);

    public double getDeliveryFee(double distance) {
        if (distance <= 3) {
            return 5.00;
        }
        return 5.00 + (distance - 3) * 1.00;
    }

    public double getOverweightFee(int loads, double weight) {
        double allowedWeight = loads * kgPerLoad;
        if (weight > allowedWeight) {
            return (weight - allowedWeight) * 2.00;
        }
        return 0.00;
    }
}
