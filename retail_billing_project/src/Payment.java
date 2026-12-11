public abstract class Payment implements Receipt {
    double amount;

    public Payment(double amount) {
        this.amount = amount;
    }

    public abstract double calculateFee();
    public abstract String getStatus();
}
