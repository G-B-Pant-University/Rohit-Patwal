public class RegularCustomer extends Customer {
    public RegularCustomer(int customerId, String name) {
        super(customerId, name);
    }

    @Override
    public double discountRate() {
        return 0.05;
    }
}
