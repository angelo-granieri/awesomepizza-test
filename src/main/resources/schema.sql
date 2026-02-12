-- Create customers table
CREATE TABLE IF NOT EXISTS customers (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    email VARCHAR(255) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    address VARCHAR(255),
    phone_number VARCHAR(255)
);

-- Create pizza_orders table
CREATE TABLE IF NOT EXISTS pizza_orders (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    status VARCHAR(50) NOT NULL,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    customer_id INTEGER,
    CONSTRAINT fk_customer FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE CASCADE
);

-- Create pizzas table (Menu)
CREATE TABLE IF NOT EXISTS pizzas (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name VARCHAR(255) NOT NULL UNIQUE,
    dough VARCHAR(255) NOT NULL
);

-- Create pizza_ingredients table (Menu ingredients)
CREATE TABLE IF NOT EXISTS pizza_ingredients (
    pizza_id INTEGER NOT NULL,
    ingredient VARCHAR(255),
    CONSTRAINT fk_pizza_menu FOREIGN KEY (pizza_id) REFERENCES pizzas(id) ON DELETE CASCADE
);

-- Create order_pizzas table (Order Items)
CREATE TABLE IF NOT EXISTS order_pizzas (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name VARCHAR(255) NOT NULL,
    dough VARCHAR(255) NOT NULL,
    order_id INTEGER,
    CONSTRAINT fk_order_item FOREIGN KEY (order_id) REFERENCES pizza_orders(id) ON DELETE CASCADE
);

-- Create order_pizza_ingredients table (Order Item ingredients)
CREATE TABLE IF NOT EXISTS order_pizza_ingredients (
    order_pizza_id INTEGER NOT NULL,
    ingredient VARCHAR(255),
    CONSTRAINT fk_order_pizza_item FOREIGN KEY (order_pizza_id) REFERENCES order_pizzas(id) ON DELETE CASCADE
);
