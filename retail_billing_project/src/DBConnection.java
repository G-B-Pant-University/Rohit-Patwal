
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class DBConnection {

    // Docker ke andar DB_HOST=db hoga.
    // Local execution ke liye default localhost rahega.
    private static final String HOST =
            System.getenv().getOrDefault("DB_HOST", "localhost");

    private static final String PORT =
            System.getenv().getOrDefault("DB_PORT", "3306");

    private static final String DATABASE =
            System.getenv().getOrDefault("DB_NAME", "retail_billing");

    private static final String URL =
            "jdbc:mysql://" + HOST + ":" + PORT + "/" + DATABASE;

    private static final String USER =
            System.getenv().getOrDefault("DB_USER", "root");

    private static final String PASSWORD =
            System.getenv().getOrDefault("DB_PASSWORD", "");

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    // Generate the next Bill ID using the existing database records.
    public static int getNextBillId() {

        String sql =
                "SELECT COALESCE(MAX(bill_id), 1000) + 1 AS next_id FROM bills";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getInt("next_id");
            }

        } catch (SQLException e) {
            System.out.println("Error generating next Bill ID:");
            e.printStackTrace();
        }

        return -1;
    }

    public static Product[] loadCatalogue() {
        ArrayList<Product> products = new ArrayList<>();

        String sql =
                "SELECT product_id, name, price, stock FROM products";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                products.add(new Product(
                        rs.getInt("product_id"),
                        rs.getString("name"),
                        rs.getDouble("price"),
                        rs.getInt("stock")
                ));
            }

        } catch (SQLException e) {
            System.out.println("Error loading products!");
            e.printStackTrace();
            return new Product[0];
        }

        return products.toArray(new Product[0]);
    }

    public static boolean saveBill(
            Bill bill, Payment payment, double finalAmount) {

        String customerSql =
                "INSERT INTO customers (customer_id, name, category) VALUES (?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE name = VALUES(name), category = VALUES(category)";

        String stockSql =
                "UPDATE products SET stock = stock - ? " +
                "WHERE product_id = ? AND stock >= ?";

        String billSql =
                "INSERT INTO bills (bill_id, customer_id, subtotal, customer_discount, " +
                "coupon_discount, discounted_amount, coupon_applied, status) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, 'CLOSED')";

        String itemSql =
                "INSERT INTO bill_items (bill_id, product_id, quantity, unit_price, line_total) " +
                "VALUES (?, ?, ?, ?, ?)";

        String paymentSql =
                "INSERT INTO payments (bill_id, method, fee, final_payable, cashback, status) " +
                "VALUES (?, ?, ?, ?, 0, ?)";

        try (Connection con = getConnection()) {
            con.setAutoCommit(false);

            try {
                // 1. Save or update customer.
                String category =
                        bill.customer instanceof PremiumCustomer
                        ? "Premium" : "Regular";

                try (PreparedStatement ps =
                             con.prepareStatement(customerSql)) {

                    ps.setInt(1, bill.customer.customerId);
                    ps.setString(2, bill.customer.name);
                    ps.setString(3, category);
                    ps.executeUpdate();
                }

                // 2. Deduct stock inside the transaction.
                try (PreparedStatement ps =
                             con.prepareStatement(stockSql)) {

                    for (int i = 0; i < bill.cart.count; i++) {
                        Product p = bill.cart.products[i];
                        int qty = bill.cart.quantities[i];

                        ps.setInt(1, qty);
                        ps.setInt(2, p.id);
                        ps.setInt(3, qty);

                        if (ps.executeUpdate() != 1) {
                            throw new SQLException(
                                    "Insufficient stock or product not found: " + p.name);
                        }
                    }
                }

                // 3. Calculate discounts.
                double subtotal = bill.cart.getSubtotal();

                double customerDiscount =
                        subtotal * bill.customer.discountRate();

                double remaining = subtotal - customerDiscount;

                double couponDiscount =
                        bill.couponApplied ? remaining * 0.05 : 0;

                double discountedAmount =
                        remaining - couponDiscount;

                // 4. Save bill.
                try (PreparedStatement ps =
                             con.prepareStatement(billSql)) {

                    ps.setInt(1, bill.billId);
                    ps.setInt(2, bill.customer.customerId);
                    ps.setDouble(3, subtotal);
                    ps.setDouble(4, customerDiscount);
                    ps.setDouble(5, couponDiscount);
                    ps.setDouble(6, discountedAmount);
                    ps.setBoolean(7, bill.couponApplied);

                    ps.executeUpdate();
                }

                // 5. Save bill items.
                try (PreparedStatement ps =
                             con.prepareStatement(itemSql)) {

                    for (int i = 0; i < bill.cart.count; i++) {
                        Product p = bill.cart.products[i];
                        int qty = bill.cart.quantities[i];

                        ps.setInt(1, bill.billId);
                        ps.setInt(2, p.id);
                        ps.setInt(3, qty);
                        ps.setDouble(4, p.price);
                        ps.setDouble(5, p.price * qty);

                        ps.executeUpdate();
                    }
                }

                // 6. Save payment.
                String method;

                if (payment instanceof UPIPayment) {
                    method = "UPI";
                } else if (payment instanceof CardPayment) {
                    method = "Credit Card";
                } else {
                    method = "Cash on Delivery";
                }

                try (PreparedStatement ps =
                             con.prepareStatement(paymentSql)) {

                    ps.setInt(1, bill.billId);
                    ps.setString(2, method);
                    ps.setDouble(3, payment.calculateFee());
                    ps.setDouble(4, finalAmount);
                    ps.setString(5, payment.getStatus());

                    ps.executeUpdate();
                }

                // Commit all database changes together.
                con.commit();

                // Update in-memory stock only after commit.
                for (int i = 0; i < bill.cart.count; i++) {
                    bill.cart.products[i].stock -=
                            bill.cart.quantities[i];
                }

                System.out.println(
                        "Database checkout committed successfully!");

                return true;

            } catch (SQLException e) {

                try {
                    con.rollback();
                    System.out.println(
                            "Checkout failed. Database changes rolled back.");
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }

                System.out.println("Error saving bill:");
                e.printStackTrace();

                return false;
            }

        } catch (SQLException e) {
            System.out.println("Could not connect to the database:");
            e.printStackTrace();

            return false;
        }
    }
}



// cd C:\Users\Mohit\Downloads\retail_billing_project
// docker compose up -d db
// docker compose ps
// docker compose run --build --rm app