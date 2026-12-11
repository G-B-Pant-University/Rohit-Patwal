CREATE DATABASE IF NOT EXISTS retail_billing;
USE retail_billing;

CREATE TABLE IF NOT EXISTS products (
    product_id INT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    price DECIMAL(10,2) NOT NULL CHECK (price >= 0),
    stock INT NOT NULL CHECK (stock >= 0)
);

CREATE TABLE IF NOT EXISTS customers (
    customer_id INT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    category ENUM('Regular','Premium') NOT NULL
);

CREATE TABLE IF NOT EXISTS bills (
    bill_id INT PRIMARY KEY,
    customer_id INT NOT NULL,
    subtotal DECIMAL(10,2) NOT NULL,
    customer_discount DECIMAL(10,2) NOT NULL,
    coupon_discount DECIMAL(10,2) NOT NULL,
    discounted_amount DECIMAL(10,2) NOT NULL,
    coupon_applied BOOLEAN NOT NULL DEFAULT FALSE,
    status ENUM('CLOSED') NOT NULL DEFAULT 'CLOSED',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (customer_id) REFERENCES customers(customer_id)
);

CREATE TABLE IF NOT EXISTS bill_items (
    bill_id INT NOT NULL,
    product_id INT NOT NULL,
    quantity INT NOT NULL CHECK (quantity > 0),
    unit_price DECIMAL(10,2) NOT NULL,
    line_total DECIMAL(10,2) NOT NULL,
    PRIMARY KEY (bill_id, product_id),
    FOREIGN KEY (bill_id) REFERENCES bills(bill_id),
    FOREIGN KEY (product_id) REFERENCES products(product_id)
);

CREATE TABLE IF NOT EXISTS payments (
    payment_id INT AUTO_INCREMENT PRIMARY KEY,
    bill_id INT NOT NULL UNIQUE,
    method VARCHAR(30) NOT NULL,
    fee DECIMAL(10,2) NOT NULL,
    final_payable DECIMAL(10,2) NOT NULL,
    cashback DECIMAL(10,2) NOT NULL DEFAULT 0,
    status VARCHAR(40) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (bill_id) REFERENCES bills(bill_id)
);

INSERT INTO products (product_id, name, price, stock) VALUES
(101, 'Keyboard', 1200.00, 5),
(102, 'Mouse', 600.00, 10),
(103, 'Headphones', 2000.00, 4)
ON DUPLICATE KEY UPDATE
    name = VALUES(name),
    price = VALUES(price);
