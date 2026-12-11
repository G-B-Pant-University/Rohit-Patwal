
import java.util.Scanner;
import java.util.InputMismatchException;

public class Main {

    static Product[] catalogue;
    static int nextBillId;
    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {

        // Get the next Bill ID from the existing database.
        nextBillId = DBConnection.getNextBillId();

        if (nextBillId <= 0) {
            System.out.println("Could not generate Bill ID. Check database connection.");
            return;
        }

        System.out.println("Next Bill ID: " + nextBillId);

        catalogue = DBConnection.loadCatalogue();

        if (catalogue == null || catalogue.length == 0) {
            System.out.println("No products loaded. Check database connection and products table.");
            return;
        }

        while (true) {
            System.out.println("\n========= RETAIL BILLING SYSTEM ==========");
            System.out.println("1. Create New Bill");
            System.out.println("2. Exit");
            System.out.print("Enter your choice: ");

            int choice = readInt();

            if (choice == 1) {
                createBill();
            } else if (choice == 2) {
                System.out.println("Thank you! Exiting...");
                break;
            } else {
                System.out.println("Invalid choice!");
            }
        }

        sc.close();
    }

    static void createBill() {
        System.out.print("Enter Customer ID: ");
        int custId = readInt();

        System.out.print("Enter Customer Name: ");
        String name = sc.nextLine().trim();

        if (custId <= 0 || name.isEmpty()) {
            System.out.println("Invalid customer details.");
            return;
        }

        System.out.println("1. Regular");
        System.out.println("2. Premium");
        System.out.print("Enter category: ");
        int cat = readInt();

        Customer customer;

        if (cat == 1) {
            customer = new RegularCustomer(custId, name);
        } else if (cat == 2) {
            customer = new PremiumCustomer(custId, name);
        } else {
            System.out.println("Invalid customer category.");
            return;
        }

        Bill bill = new Bill(nextBillId++, customer);

        System.out.println("Bill created successfully!");
        System.out.println("Bill ID: " + bill.billId);

        billMenu(bill);
    }

    static void billMenu(Bill bill) {
        while (true) {
            System.out.println("\n========= BILL MANAGEMENT MENU ==========");
            System.out.println("1. View Available Products");
            System.out.println("2. Add Product to Bill");
            System.out.println("3. Remove Product from Bill");
            System.out.println("4. View Current Bill");
            System.out.println("5. Apply Promotional Coupon");
            System.out.println("6. Checkout and Make Payment");
            System.out.println("7. Cancel Bill");
            System.out.print("Enter your choice: ");

            int choice = readInt();

            switch (choice) {
                case 1:
                    viewProducts();
                    break;
                case 2:
                    addProduct(bill);
                    break;
                case 3:
                    removeProduct(bill);
                    break;
                case 4:
                    bill.preview();
                    break;
                case 5:
                    applyCoupon(bill);
                    break;
                case 6:
                    if (checkout(bill)) return;
                    break;
                case 7:
                    System.out.println("Bill cancelled. No stock changed.");
                    return;
                default:
                    System.out.println("Invalid choice!");
            }
        }
    }

    static void viewProducts() {
        System.out.println("\nID     Product         Price        Stock");
        System.out.println("----------------------------------------");

        for (Product p : catalogue) {
            if (p != null) {
                p.displayStock();
            }
        }
    }

    static void addProduct(Bill bill) {
        System.out.print("Enter Product ID: ");
        int pid = readInt();

        Product selected = null;

        for (Product p : catalogue) {
            if (p != null && p.id == pid) {
                selected = p;
                break;
            }
        }

        if (selected == null) {
            System.out.println("Invalid Product ID.");
            return;
        }

        System.out.print("Enter Quantity: ");
        int qty = readInt();

        bill.cart.addProduct(selected, qty, catalogue);
    }

    static void removeProduct(Bill bill) {
        System.out.print("Enter Product ID to remove: ");
        int pid = readInt();

        bill.cart.removeProduct(pid);
    }

    static void applyCoupon(Bill bill) {
        if (bill.couponApplied) {
            System.out.println("Coupon already applied once.");
        } else {
            bill.couponApplied = true;
            System.out.println("Promotional coupon (5%) applied successfully!");
        }
    }

    static boolean checkout(Bill bill) {
        if (bill.cart.isEmpty()) {
            System.out.println("Cannot checkout empty bill.");
            return false;
        }

        bill.preview();

        System.out.println("\n========== PAYMENT MENU ==========");
        System.out.println("1. UPI");
        System.out.println("2. Credit Card");
        System.out.println("3. Cash on Delivery");
        System.out.println("4. Return to Bill Menu");
        System.out.print("Enter your choice: ");

        int payChoice = readInt();

        if (payChoice == 4) {
            return false;
        }

        double subtotal = bill.cart.getSubtotal();
        Discount discount = new Discount();

        double customerDiscount =
                discount.apply(subtotal, bill.customer.discountRate());

        double remaining = subtotal - customerDiscount;

        double couponDiscount =
                bill.couponApplied ? discount.apply(remaining, 0.05) : 0;

        double discounted = remaining - couponDiscount;

        Payment payment;

        switch (payChoice) {
            case 1:
                payment = new UPIPayment(discounted);
                break;
            case 2:
                payment = new CardPayment(discounted);
                break;
            case 3:
                payment = new CashPayment(discounted);
                break;
            default:
                System.out.println("Invalid payment option.");
                return false;
        }

        double fee = payment.calculateFee();
        double finalAmount = discounted + fee;

        System.out.printf("\nDiscounted Amount: Rs. %.2f%n", discounted);
        System.out.printf("Payment Fee: Rs. %.2f%n", fee);
        System.out.printf("Final Payable Amount: Rs. %.2f%n", finalAmount);

        System.out.print("Confirm checkout (Y/N)? ");
        String confirmation = sc.nextLine().trim();

        if (confirmation.equalsIgnoreCase("Y")) {

            boolean saved =
                    DBConnection.saveBill(bill, payment, finalAmount);

            if (!saved) {
                System.out.println("Checkout was not completed. You can retry or cancel.");
                return false;
            }

            bill.finalizeBill(payment, catalogue);
            return true;

        } else if (confirmation.equalsIgnoreCase("N")) {
            System.out.println("Checkout cancelled.");
            return false;
        } else {
            System.out.println("Invalid confirmation.");
            return false;
        }
    }

    static int readInt() {
        while (true) {
            try {
                int value = sc.nextInt();
                sc.nextLine();
                return value;
            } catch (InputMismatchException e) {
                System.out.print("Invalid input. Enter a number: ");
                sc.nextLine();
            }
        }
    }
}
