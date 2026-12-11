public class Product {
    int id;
    String name;
    double price;
    int stock;

    public Product(int id, String name, double price, int stock) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.stock = stock;
    }

    public void displayStock() {
        System.out.printf("%-6d %-15s %-12.2f %-6d%n",
                id, name, price, stock);
    }
}
