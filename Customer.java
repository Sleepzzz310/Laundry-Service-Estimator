public class Customer {

    private String name;
    private boolean member;

    public Customer(String name, boolean member) {
        setName(name);
        this.member = member;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            this.name = "Guest";
        } else {
            this.name = name.trim();
        }
    }

    public boolean isMember() {
        return member;
    }

    public void setMember(boolean member) {
        this.member = member;
    }

    public Discountable getMemberDiscount() {
        if (member) {
            return new PercentDiscount(5);
        }

        return new NoDiscount();
    }
}