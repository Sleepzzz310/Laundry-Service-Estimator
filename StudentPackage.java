public class StudentPackage extends LaundryPackage {
    public StudentPackage() {
        super("Student", 8.00, 6.00);
    }

    @Override
    public double calculateLoadCost(int loads) {
        return loads * pricePerLoad * 0.90;
    }
}
