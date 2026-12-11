public class UPIPayment extends Payment {
    public UPIPayment(double amount) {
        super(amount);
    }

    @Override
    public double calculateFee() {
        return 0;
    }

    @Override
    public String getStatus() {
        return "UPI (simulated successful)";
    }

    @Override
    public void generateReceipt() {
        System.out.println("Payment: " + getStatus());
    }
}
