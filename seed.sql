-- ULBS Food Court Self-Pickup - Sample Seed Data for MySQL
-- Run this script after deploying the application once so JPA creates the tables.

USE foodcourt;

-- 1. Categories (3)
INSERT INTO categories (id, name) VALUES
(1, 'Burgers'),
(2, 'Sides'),
(3, 'Drinks');

-- 2. Menu Items (6 items, including one with stock = 0 to test out-of-stock handling)
INSERT INTO menu_items (name, description, price, stock, image_url, category_id) VALUES
('Classic Beef Burger', 'Juicy beef patty with cheddar cheese, lettuce, tomato, and house sauce.', 24.50, 15, 'https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=400', 1),
('Crispy Chicken Burger', 'Crispy chicken breast fillet with coleslaw and garlic mayo.', 22.00, 12, 'https://images.unsplash.com/photo-1606755962773-d324e0a13086?w=400', 1),
('French Fries', 'Golden crispy potato fries lightly salted.', 9.50, 30, 'https://images.unsplash.com/photo-1573080496219-bb080dd4f877?w=400', 2),
('Onion Rings', 'Crunchy battered onion rings served with BBQ dip.', 11.00, 0, 'https://images.unsplash.com/photo-1639024471283-03518883512d?w=400', 2),
('Fresh Lemonade', 'Homemade sparkling lemonade with fresh mint leaves.', 10.00, 25, 'https://images.unsplash.com/photo-1621263764928-df1444c5e859?w=400', 3),
('Still Water 500ml', 'Chilled natural mineral still water.', 6.00, 40, 'https://images.unsplash.com/photo-1564419320461-6870880221ad?w=400', 3);

-- 3. Academic Members (2)
INSERT INTO academic_members (badge_code, full_name, member_type) VALUES
('STUD001', 'Andrei Popescu', 'STUDENT'),
('PROF001', 'Prof. Elena Ionescu', 'PROFESSOR');

-- 4. Staff Users (2) - Passwords hashed with SHA-256 hex
-- admin   / admin   (MANAGER)
-- kitchen / kitchen (KITCHEN)
INSERT INTO staff_users (username, password, role) VALUES
('admin', '8c6976e5b5410415bde908bd4dee15dfb167a9c873fc4bb8a81f6f2ab448a918', 'MANAGER'),
('kitchen', '3171d89ad00530ffa19a244f040e9401a657903cbbbca724996b90a56df2c189', 'KITCHEN');
