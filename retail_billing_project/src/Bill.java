public class Bill {
    int billId;
    Customer customer;
    Cart cart;
    boolean couponApplied = false;

    public Bill(int billId, Customer customer) {
        this.billId = billId;
        this.customer = customer;
        this.cart = new Cart();
    }

    private double[] computeDiscounts(double subtotal) {
        double customerDiscount = subtotal * customer.discountRate();
        double remaining = subtotal - customerDiscount;
        double couponDiscount = couponApplied ? remaining * 0.05 : 0;
        return new double[]{customerDiscount, couponDiscount};
    }

    public void preview() {
        System.out.println("\n========== CURRENT BILL ==========");
        System.out.println("Bill ID: " + billId);
        System.out.println("Customer: " + customer.name +
                (customer instanceof PremiumCustomer ? " (Premium)" : " (Regular)"));

        if (cart.isEmpty()) {
            System.out.println("Cart is empty.");
            return;
        }

        cart.displayItems();
        double subtotal = cart.getSubtotal();
        System.out.printf("Subtotal                  %.2f%n", subtotal);

        double[] discounts = computeDiscounts(subtotal);
        System.out.printf("Customer discount (%.0f%%)  %.2f%n",
                customer.discountRate() * 100, discounts[0]);

        if (couponApplied) {
            System.out.printf("Coupon discount (5%%)      %.2f%n", discounts[1]);
        }

        double discounted = subtotal - discounts[0] - discounts[1];
        System.out.printf("Discounted amount         %.2f%n", discounted);
        System.out.println("==================================");
    }

    // Call this only after DBConnection.saveBill(...) succeeds.
    // Stock is deducted from the database transaction and then in memory.
    public void finalizeBill(Payment payment, Product[] catalogue) {
        System.out.println("\n========== FINAL INVOICE ==========");
        System.out.println("Bill ID: " + billId + "    Customer: " + customer.name +
                (customer instanceof PremiumCustomer ? " (Premium)" : " (Regular)"));

        cart.displayItems();

        double subtotal = cart.getSubtotal();
        System.out.printf("Subtotal                  %.2f%n", subtotal);

        double[] discounts = computeDiscounts(subtotal);
        System.out.printf("Customer discount (%.0f%%)  %.2f%n",
                customer.discountRate() * 100, discounts[0]);

        if (couponApplied) {
            System.out.printf("Coupon discount (5%%)      %.2f%n", discounts[1]);
        }

        double discounted = subtotal - discounts[0] - discounts[1];
        System.out.printf("Discounted amount         %.2f%n", discounted);

        double fee = payment.calculateFee();
        if (fee > 0) {
            if (payment instanceof CardPayment) {
                System.out.printf("Card fee (2%%)             %.2f%n", fee);
            } else {
                System.out.printf("COD fee                   %.2f%n", fee);
            }
        }

        System.out.printf("Final payable             %.2f%n", discounted + fee);
        payment.generateReceipt();

        System.out.print("Remaining stock: ");
        for (int i = 0; i < catalogue.length; i++) {
            if (catalogue[i] != null) {
                System.out.print(catalogue[i].name + " " + catalogue[i].stock);
                if (i < catalogue.length - 1) System.out.print(", ");
            }
        }
        System.out.println();
        System.out.println("Bill saved and closed. Returning to main menu...");
    }
}
