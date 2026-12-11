public class PremiumCustomer extends Customer {
    public PremiumCustomer(int customerId, String name) {
        super(customerId, name);
    }

    @Override
    public double discountRate() {
        return 0.15;
    }
}
