public class CashPayment extends Payment {
    public CashPayment(double amount) {
        super(amount);
    }

    @Override
    public double calculateFee() {
        return 50.0;
    }

    @Override
    public String getStatus() {
        return "Cash on Delivery (collection pending)";
    }

    @Override
    public void generateReceipt() {
        System.out.println("Payment: " + getStatus());
    }
}
