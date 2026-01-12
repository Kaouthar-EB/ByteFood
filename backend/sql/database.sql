-- Create Database
CREATE DATABASE IF NOT EXISTS restaurant_db;
USE restaurant_db;

-- Users Table
CREATE TABLE users (
    user_id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    phone VARCHAR(20),
    address TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Menu Items Table
CREATE TABLE menu_items (
    item_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    price DECIMAL(10, 2) NOT NULL,
    category VARCHAR(50) NOT NULL,
    image_url VARCHAR(255),
    is_available BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Orders Table
CREATE TABLE orders (
    order_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    total_amount DECIMAL(10, 2) NOT NULL,
    status ENUM('pending', 'confirmed', 'preparing', 'ready', 'delivered', 'cancelled') DEFAULT 'pending',
    delivery_address TEXT NOT NULL,
    phone VARCHAR(20) NOT NULL,
    notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id)
);

-- Order Items Table
CREATE TABLE order_items (
    order_item_id INT PRIMARY KEY AUTO_INCREMENT,
    order_id INT NOT NULL,
    item_id INT NOT NULL,
    quantity INT NOT NULL,
    price DECIMAL(10, 2) NOT NULL,
    FOREIGN KEY (order_id) REFERENCES orders(order_id),
    FOREIGN KEY (item_id) REFERENCES menu_items(item_id)
);

-- Cart Table
CREATE TABLE cart (
    cart_id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    item_id INT NOT NULL,
    quantity INT NOT NULL DEFAULT 1,
    added_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(user_id),
    FOREIGN KEY (item_id) REFERENCES menu_items(item_id),
    UNIQUE KEY unique_user_item (user_id, item_id)
);

-- Insert Sample Menu Items
INSERT INTO menu_items (name, description, price, category, image_url) VALUES
('Margherita Pizza', 'Classic pizza with tomato sauce, mozzarella, and basil', 12.99, 'Pizza', 'https://images.unsplash.com/photo-1604068549290-dea0e4a305ca'),
('Pepperoni Pizza', 'Pizza with tomato sauce, mozzarella, and pepperoni', 14.99, 'Pizza', 'https://images.unsplash.com/photo-1628840042765-356cda07504e'),
('Caesar Salad', 'Fresh romaine lettuce with Caesar dressing and croutons', 8.99, 'Salad', 'https://images.unsplash.com/photo-1546793665-c74683f339c1'),
('Spaghetti Carbonara', 'Classic Italian pasta with bacon, eggs, and parmesan', 13.99, 'Pasta', 'https://images.unsplash.com/photo-1612874742237-6526221588e3'),
('Chicken Burger', 'Grilled chicken burger with lettuce, tomato, and mayo', 11.99, 'Burger', 'https://images.unsplash.com/photo-1568901346375-23c9450c58cd'),
('French Fries', 'Crispy golden french fries', 4.99, 'Sides', 'https://images.unsplash.com/photo-1573080496219-bb080dd4f877'),
('Coca Cola', 'Refreshing cold drink', 2.99, 'Drinks', 'https://images.unsplash.com/photo-1554866585-cd94860890b7'),
('Tiramisu', 'Classic Italian dessert', 6.99, 'Dessert', 'https://images.unsplash.com/photo-1571877227200-a0d98ea607e9');
