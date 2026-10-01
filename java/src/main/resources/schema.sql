CREATE TABLE menu (id INT PRIMARY KEY, name VARCHAR(100), category VARCHAR(50), price INT);
CREATE TABLE customers (id INT PRIMARY KEY, name VARCHAR(100));
CREATE TABLE orders (id INT AUTO_INCREMENT PRIMARY KEY, customer_id INT, total DOUBLE, status VARCHAR(20));
CREATE TABLE order_items (id INT AUTO_INCREMENT PRIMARY KEY, order_id INT, menu_id INT, qty INT);
CREATE TABLE reviews (id INT AUTO_INCREMENT PRIMARY KEY, menu_id INT, author VARCHAR(100), text VARCHAR(1000));
CREATE TABLE delivery_slots (id INT PRIMARY KEY, label VARCHAR(50), remaining INT);
