public class Cart {
    Product[] products = new Product[3];
    int[] quantities = new int[3];
    int count = 0;

    public boolean addProduct(Product p, int qty, Product[] catalogue) {
        if (qty <= 0) {
            System.out.println("Quantity must be positive.");
            return false;
        }

        for (int i = 0; i < count; i++) {
            if (products[i].id == p.id) {
                if (quantities[i] + qty > p.stock) {
                    System.out.println("Not enough stock. Available: " + p.stock);
                    return false;
                }
                quantities[i] += qty;
                return true;
            }
        }

        if (count >= products.length) {
            System.out.println("Cart can have maximum 3 distinct products.");
            return false;
        }

        if (qty > p.stock) {
            System.out.println("Not enough stock. Available: " + p.stock);
            return false;
        }

        products[count] = p;
        quantities[count] = qty;
        count++;
        return true;
    }

    public boolean removeProduct(int productId) {
        for (int i = 0; i < count; i++) {
            if (products[i].id == productId) {
                for (int j = i; j < count - 1; j++) {
                    products[j] = products[j + 1];
                    quantities[j] = quantities[j + 1];
                }
                products[count - 1] = null;
                quantities[count - 1] = 0;
                count--;
                return true;
            }
        }
        System.out.println("Product not found in cart.");
        return false;
    }

    public double getSubtotal() {
        double sub = 0;
        for (int i = 0; i < count; i++) {
            sub += products[i].price * quantities[i];
        }
        return sub;
    }

    public boolean isEmpty() {
        return count == 0;
    }

    public void displayItems() {
        for (int i = 0; i < count; i++) {
            double line = products[i].price * quantities[i];
            System.out.printf("%-15s %d x %.2f = %.2f%n",
                    products[i].name, quantities[i], products[i].price, line);
        }
    }
}
