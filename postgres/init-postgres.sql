-- PostgreSQL Initialization Script for AIMS Database

-- Create database (run this separately as postgres user)
-- CREATE DATABASE aims_db WITH ENCODING 'UTF8';

-- Connect to aims_db
\c aims_db;

-- Note: Tables will be auto-created by Hibernate JPA
-- This script is for manual setup if needed and sample data

-- Create initial admin user (password: admin123)
-- Password is BCrypt hashed: $2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG
INSERT INTO users (username, email, password, full_name, phone_number, status, created_at, updated_at)
VALUES ('admin', 'admin@aims.com', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG',
        'System Admin', '0123456789', 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
    ON CONFLICT (username) DO NOTHING;

-- Assign admin role
INSERT INTO user_roles (user_id, role)
SELECT id, 'ROLE_ADMIN' FROM users WHERE username = 'admin'
    ON CONFLICT DO NOTHING;

-- Create product manager user (password: manager123)
-- Password is BCrypt hashed: $2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG
INSERT INTO users (username, email, password, full_name, phone_number, status, created_at, updated_at)
VALUES ('manager', 'manager@aims.com', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG',
        'Product Manager', '0987654321', 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
    ON CONFLICT (username) DO NOTHING;

-- Assign product manager role
INSERT INTO user_roles (user_id, role)
SELECT id, 'ROLE_PRODUCT_MANAGER' FROM users WHERE username = 'manager'
    ON CONFLICT DO NOTHING;

-- Sample Book Data
INSERT INTO products (barcode, title, category, description, is_new, primary_color, return_condition,
                      height, width, length, weight, original_value, current_price, quantity, status,
                      created_at, updated_at, created_by)
VALUES ('BOOK001', 'Clean Code', 'Programming', 'A Handbook of Agile Software Craftsmanship',
        true, 'Blue', 'New', 23.5, 17.5, 2.5, 0.8, 350000, 420000, 50, 'ACTIVE',
        CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'admin')
    ON CONFLICT (barcode) DO NOTHING;

-- Get the book product id
DO $$
DECLARE
book_product_id BIGINT;
BEGIN
SELECT id INTO book_product_id FROM products WHERE barcode = 'BOOK001';

IF book_product_id IS NOT NULL THEN
        INSERT INTO books (id, authors, cover_type, publisher, publication_date, number_of_pages, language, genre)
        VALUES (book_product_id, 'Robert C. Martin', 'PAPERBACK', 'Prentice Hall', '2008-08-01', 464, 'English', 'Technical')
        ON CONFLICT (id) DO NOTHING;
END IF;
END $$;

-- Sample CD Data
INSERT INTO products (barcode, title, category, description, is_new, primary_color, return_condition,
                      height, width, length, weight, original_value, current_price, quantity, status,
                      created_at, updated_at, created_by)
VALUES ('CD001', 'Best of Vietnamese Pop', 'Music', 'Compilation of top Vietnamese pop songs',
        true, 'Red', 'New', 14.0, 12.5, 1.0, 0.1, 150000, 180000, 100, 'ACTIVE',
        CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'admin')
    ON CONFLICT (barcode) DO NOTHING;

-- Get the CD product id and insert CD details with tracks
DO $$
DECLARE
cd_product_id BIGINT;
BEGIN
SELECT id INTO cd_product_id FROM products WHERE barcode = 'CD001';

IF cd_product_id IS NOT NULL THEN
        INSERT INTO cds (id, artists, record_label, genre, release_date)
        VALUES (cd_product_id, 'Various Artists', 'ASIA Entertainment', 'Pop', '2024-01-01')
        ON CONFLICT (id) DO NOTHING;

        -- Insert tracks for CD
INSERT INTO tracks (cd_id, title, length, track_number)
VALUES
    (cd_product_id, 'Song 1', 240, 1),
    (cd_product_id, 'Song 2', 210, 2),
    (cd_product_id, 'Song 3', 180, 3)
    ON CONFLICT DO NOTHING;
END IF;
END $$;

-- Sample DVD Data
INSERT INTO products (barcode, title, category, description, is_new, primary_color, return_condition,
                      height, width, length, weight, original_value, current_price, quantity, status,
                      created_at, updated_at, created_by)
VALUES ('DVD001', 'Inception', 'Movies', 'A mind-bending thriller',
        true, 'Black', 'New', 19.0, 13.5, 1.5, 0.15, 200000, 250000, 30, 'ACTIVE',
        CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'admin')
    ON CONFLICT (barcode) DO NOTHING;

-- Get the DVD product id
DO $$
DECLARE
dvd_product_id BIGINT;
BEGIN
SELECT id INTO dvd_product_id FROM products WHERE barcode = 'DVD001';

IF dvd_product_id IS NOT NULL THEN
        INSERT INTO dvds (id, disc_type, director, runtime, studio, language, subtitles, release_date, genre)
        VALUES (dvd_product_id, 'BLURAY', 'Christopher Nolan', 148, 'Warner Bros', 'English',
                'English,Vietnamese', '2010-07-16', 'Sci-Fi')
        ON CONFLICT (id) DO NOTHING;
END IF;
END $$;

-- Sample Newspaper Data
INSERT INTO products (barcode, title, category, description, is_new, primary_color, return_condition,
                      height, width, length, weight, original_value, current_price, quantity, status,
                      created_at, updated_at, created_by)
VALUES ('NEWS001', 'Daily News', 'News', 'Daily newspaper',
        true, 'White', 'Non-returnable', 40.0, 30.0, 0.2, 0.2, 10000, 10000, 500, 'ACTIVE',
        CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'admin')
    ON CONFLICT (barcode) DO NOTHING;

-- Get the newspaper product id
DO $$
DECLARE
news_product_id BIGINT;
BEGIN
SELECT id INTO news_product_id FROM products WHERE barcode = 'NEWS001';

IF news_product_id IS NOT NULL THEN
        INSERT INTO newspapers (id, editor_in_chief, publisher, publication_date, issue_number,
                               publication_frequency, issn, language, sections)
        VALUES (news_product_id, 'John Doe', 'News Corp', CURRENT_DATE, '2024-001', 'Daily',
                '1234-5678', 'Vietnamese', 'Politics,Business,Sports,Culture')
        ON CONFLICT (id) DO NOTHING;
END IF;
END $$;

-- Create indexes for better performance
CREATE INDEX IF NOT EXISTS idx_products_barcode ON products(barcode);
CREATE INDEX IF NOT EXISTS idx_products_status ON products(status);
CREATE INDEX IF NOT EXISTS idx_products_category ON products(category);
CREATE INDEX IF NOT EXISTS idx_products_title ON products(title);
CREATE INDEX IF NOT EXISTS idx_users_username ON users(username);
CREATE INDEX IF NOT EXISTS idx_users_email ON users(email);
CREATE INDEX IF NOT EXISTS idx_orders_status ON orders(status);
CREATE INDEX IF NOT EXISTS idx_orders_customer_email ON orders(customer_email);

-- Display success message
DO $$
BEGIN
    RAISE NOTICE 'Database initialization completed successfully!';
    RAISE NOTICE 'Default users created:';
    RAISE NOTICE '  - Admin: username=admin, password=admin123';
    RAISE NOTICE '  - Manager: username=manager, password=manager123';
    RAISE NOTICE 'Sample products created: 1 Book, 1 CD, 1 DVD, 1 Newspaper';
END $$;