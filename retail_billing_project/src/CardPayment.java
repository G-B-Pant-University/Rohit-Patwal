public class CardPayment extends Payment {
    public CardPayment(double amount) {
        super(amount);
    }

    @Override
    public double calculateFee() {
        return amount * 0.02;
    }

    @Override
    public String getStatus() {
        return "Credit Card (simulated successful)";
    }

    @Override
    public void generateReceipt() {
        System.out.println("Payment: " + getStatus());
    }
}
