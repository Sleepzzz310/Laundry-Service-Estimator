import java.util.Locale;

public class LaundryOrder {
    private static final double TAX_RATE = 0.06;

    private final Customer customer;
    private final LaundryPackage laundryPackage;
    private final int loads;
    private final double weight;
    private final String washServiceName;
    private final double washServiceCost;
    private final String addOnsSummary;
    private final double addOnCost;
    private final String turnaroundType;
    private final double turnaroundCost;
    private final boolean hasDelivery;
    private final double deliveryDistance;
    private final String promoCode;
    private final Discountable promoDiscount;

    public LaundryOrder(
            Customer customer,
            LaundryPackage laundryPackage,
            int loads,
            double weight,
            String washServiceName,
            double washServiceCost,
            String addOnsSummary,
            double addOnCost,
            String turnaroundType,
            double turnaroundCost,
            boolean hasDelivery,
            double deliveryDistance,
            String promoCode,
            Discountable promoDiscount
    ) {
        this.customer = customer;
        this.laundryPackage = laundryPackage;
        this.loads = loads;
        this.weight = weight;
        this.washServiceName = washServiceName;
        this.washServiceCost = washServiceCost;
        this.addOnsSummary = addOnsSummary;
        this.addOnCost = addOnCost;
        this.turnaroundType = turnaroundType;
        this.turnaroundCost = turnaroundCost;
        this.hasDelivery = hasDelivery;
        this.deliveryDistance = deliveryDistance;
        this.promoCode = (promoCode == null) ? "" : promoCode.trim().toUpperCase(Locale.ROOT);
        this.promoDiscount = (promoDiscount == null) ? new NoDiscount() : promoDiscount;
    }

    private double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    public double calculateLoadCost() {
        return round2(laundryPackage.calculateLoadCost(loads));
    }

    public double calculateDeliveryFee() {
        if (!hasDelivery) {
            return 0.00;
        }
        return round2(laundryPackage.getDeliveryFee(deliveryDistance));
    }

    public double calculateOverweightFee() {
        return round2(laundryPackage.getOverweightFee(loads, weight));
    }

    public double calculateTotalBeforeDiscounts() {
        return round2(
                calculateLoadCost()
                        + washServiceCost
                        + addOnCost
                        + turnaroundCost
                        + calculateDeliveryFee()
                        + calculateOverweightFee()
        );
    }

    public double calculateMemberDiscount() {
        double totalBefore = calculateTotalBeforeDiscounts();
        Discountable memberDisc = customer.getMemberDiscount();
        return round2(memberDisc.getDiscount(totalBefore));
    }

    public double calculatePromoDiscount() {
        double afterMember = round2(calculateTotalBeforeDiscounts() - calculateMemberDiscount());
        return round2(promoDiscount.getDiscount(afterMember));
    }

    public double calculateSubtotal() {
        double totalBefore = calculateTotalBeforeDiscounts();
        double totalDiscounts = calculateMemberDiscount() + calculatePromoDiscount();
        return round2(Math.max(0.0, totalBefore - totalDiscounts));
    }

    public double calculateTax() {
        return round2(calculateSubtotal() * TAX_RATE);
    }

    public double calculateFinalTotal() {
        return round2(calculateSubtotal() + calculateTax());
    }

    public String formatReceipt() {
        double allowedWeight = loads * laundryPackage.getKgPerLoad();
        double extraWeight = Math.max(0.0, weight - allowedWeight);

        StringBuilder sb = new StringBuilder();
        sb.append("=== LAUNDRY SERVICE ESTIMATE ===\n");
        sb.append("Customer : ").append(customer.getName())
          .append(customer.isMember() ? " (Member)" : " (Non-Member)").append("\n");
        sb.append("Package  : ").append(laundryPackage.getPackageName())
          .append(" (").append(loads).append(" load(s), ").append(weight).append(" kg)\n");
        sb.append("Service  : ").append(washServiceName).append("\n");
        sb.append("Add-ons  : ").append(addOnsSummary).append("\n");
        sb.append("Turnaround: ").append(turnaroundType).append("\n");
        sb.append("--------------------------------\n");
        sb.append(String.format(Locale.ROOT, "Loads Cost        : RM %6.2f%n", calculateLoadCost()));
        sb.append(String.format(Locale.ROOT, "Wash Service      : RM %6.2f%n", round2(washServiceCost)));
        sb.append(String.format(Locale.ROOT, "Add-Ons           : RM %6.2f%n", round2(addOnCost)));
        sb.append(String.format(Locale.ROOT, "Turnaround        : RM %6.2f%n", round2(turnaroundCost)));
        sb.append(String.format(Locale.ROOT, "Pickup & Delivery : RM %6.2f%n", calculateDeliveryFee()));
        sb.append(String.format(Locale.ROOT, "Overweight (%.1fkg) : RM %6.2f%n", extraWeight, calculateOverweightFee()));
        sb.append("--------------------------------\n");
        sb.append(String.format(Locale.ROOT, "Before Discounts  : RM %6.2f%n", calculateTotalBeforeDiscounts()));
        sb.append(String.format(Locale.ROOT, "Member Discount   : -RM %5.2f%n", calculateMemberDiscount()));

        String promoLabel = promoCode.isEmpty() ? "Promo Discount" : "Promo (" + promoCode + ")";
        sb.append(String.format(Locale.ROOT, "%-17s : -RM %5.2f%n", promoLabel, calculatePromoDiscount()));
        sb.append("--------------------------------\n");
        sb.append(String.format(Locale.ROOT, "Subtotal          : RM %6.2f%n", calculateSubtotal()));
        sb.append(String.format(Locale.ROOT, "Tax (6%%)          : RM %6.2f%n", calculateTax()));
        sb.append(String.format(Locale.ROOT, "TOTAL ESTIMATE    : RM %6.2f%n", calculateFinalTotal()));
        return sb.toString();
    }
}