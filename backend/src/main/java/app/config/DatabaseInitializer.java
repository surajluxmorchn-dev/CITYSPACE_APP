package app.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class DatabaseInitializer implements ApplicationRunner {

    private final JdbcTemplate jdbcTemplate;

    public DatabaseInitializer(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(ApplicationArguments args) {
        // DINING PROFILE TABLE
        try {
            jdbcTemplate.execute(
                "CREATE TABLE IF NOT EXISTS vendor_dining_details (" +
                "id BIGINT AUTO_INCREMENT PRIMARY KEY, " +
                "vendor_id VARCHAR(50) NOT NULL UNIQUE, " +
                "restaurant_name VARCHAR(150), " +
                "restaurant_type VARCHAR(100), " +
                "air_conditioning VARCHAR(50), " +
                "table_booking_charges DECIMAL(12,2), " +
                "business_description TEXT, " +
                "cuisine_types JSON, " +
                "food_preference VARCHAR(100), " +
                "dining_services JSON, " +
                "restaurant_address VARCHAR(500), " +
                "city VARCHAR(100), " +
                "area VARCHAR(150), " +
                "state VARCHAR(100), " +
                "pin_code VARCHAR(20), " +
                "latitude DECIMAL(10,7), " +
                "longitude DECIMAL(10,7), " +
                "table_configuration JSON, " +
                "opening_days_hours JSON, " +
                "restaurant_logo LONGTEXT, " +
                "created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, " +
                "updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP)"
            );
        } catch (Exception ex) {
            System.err.println("Note on dining details table initialization: " + ex.getMessage());
        }

        // VENDORS TABLE CHECK / INITIALIZATION
        try {
            jdbcTemplate.execute(
                "CREATE TABLE IF NOT EXISTS vendors (" +
                "vendor_id VARCHAR(50) PRIMARY KEY, " +
                "first_name VARCHAR(100), " +
                "last_name VARCHAR(100), " +
                "vendor_name VARCHAR(150), " +
                "vendor_email VARCHAR(150), " +
                "status VARCHAR(50) DEFAULT 'ACTIVE', " +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                "updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP, " +
                "updated_by VARCHAR(50) DEFAULT 'SYSTEM')"
            );
            jdbcTemplate.execute(
                "INSERT IGNORE INTO vendors (vendor_id, vendor_name, vendor_email) " +
                "VALUES ('CSVEN001', 'Default Vendor', 'vendor@cityspace.com')"
            );
        } catch (Exception ex) {
            System.err.println("Note on vendors table initialization: " + ex.getMessage());
        }

        // PLAY VENUE PHOTO TABLE
        try {
            jdbcTemplate.execute(
                "CREATE TABLE IF NOT EXISTS play_venue_photos (" +
                "id BIGINT AUTO_INCREMENT PRIMARY KEY, " +
                "vendor_id VARCHAR(50) NOT NULL, " +
                "image_name VARCHAR(255) NOT NULL, " +
                "image_path VARCHAR(1000) NOT NULL, " +
                "uploaded_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, " +
                "INDEX idx_play_venue_photos_vendor_uploaded (vendor_id, uploaded_at))"
            );
        } catch (Exception ex) {
            System.err.println("Note on play venue photos table initialization: " + ex.getMessage());
        }

        // PLAY VENDOR PROFILE TABLE (also stores operating hours)
        try {
            jdbcTemplate.execute(
                "CREATE TABLE IF NOT EXISTS vendor_play_details (" +
                "id BIGINT AUTO_INCREMENT PRIMARY KEY, " +
                "vendor_id VARCHAR(50) NOT NULL UNIQUE, " +
                "play_name VARCHAR(150), " +
                "play_category VARCHAR(100), " +
                "minimum_age INT, " +
                "maximum_age INT, " +
                "capacity INT, " +
                "indoor_outdoor_type VARCHAR(50), " +
                "play_description TEXT, " +
                "adult_supervision_required VARCHAR(50), " +
                "first_aid_available VARCHAR(50), " +
                "trained_staff_available VARCHAR(50), " +
                "safety_instructions_provided VARCHAR(50), " +
                "safety_equipment JSON, " +
                "parking_available VARCHAR(50), " +
                "restrooms_available VARCHAR(50), " +
                "food_beverages_available VARCHAR(50), " +
                "seating_waiting_area VARCHAR(50), " +
                "birthday_party_bookings VARCHAR(50), " +
                "locker_facility VARCHAR(50), " +
                "accessibility_information TEXT, " +
                "street_address VARCHAR(500), " +
                "city VARCHAR(100), " +
                "area VARCHAR(150), " +
                "state VARCHAR(100), " +
                "pin_code VARCHAR(20), " +
                "meeting_point VARCHAR(500), " +
                "latitude DECIMAL(10,7), " +
                "longitude DECIMAL(10,7), " +
                "weekly_availability JSON, " +
                "created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, " +
                "updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP)"
            );
        } catch (Exception ex) {
            System.err.println("Note on play vendor details table initialization: " + ex.getMessage());
        }

        // PLAY COURTS, SLOTS, POLICIES & BOOKINGS TABLES
        String[] playTableDdls = {
            "CREATE TABLE IF NOT EXISTS play_courts (" +
            "id BIGINT AUTO_INCREMENT PRIMARY KEY, " +
            "vendor_id VARCHAR(50) NOT NULL, " +
            "court_name VARCHAR(150) NOT NULL, " +
            "price_per_hour DECIMAL(12,2) DEFAULT 0.00, " +
            "peak_price DECIMAL(12,2) DEFAULT 0.00, " +
            "weekend_price DECIMAL(12,2) DEFAULT 0.00, " +
            "created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, " +
            "updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP, " +
            "INDEX idx_play_courts_vendor (vendor_id))",

            "CREATE TABLE IF NOT EXISTS play_time_slots (" +
            "id BIGINT AUTO_INCREMENT PRIMARY KEY, " +
            "vendor_id VARCHAR(50) NOT NULL, " +
            "court_id BIGINT NOT NULL, " +
            "slot_date DATE NOT NULL, " +
            "start_time TIME NOT NULL, " +
            "end_time TIME NOT NULL, " +
            "price DECIMAL(12,2) DEFAULT 0.00, " +
            "availability VARCHAR(50) DEFAULT 'Available', " +
            "created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, " +
            "updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP, " +
            "INDEX idx_play_slots_vendor_court (vendor_id, court_id))",

            "CREATE TABLE IF NOT EXISTS play_policies_faqs (" +
            "vendor_id VARCHAR(50) PRIMARY KEY, " +
            "cancellation_policy TEXT, " +
            "reschedule_policy TEXT, " +
            "faqs JSON, " +
            "created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, " +
            "updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP)",

            "CREATE TABLE IF NOT EXISTS play_bookings (" +
            "booking_id VARCHAR(64) PRIMARY KEY, " +
            "vendor_id VARCHAR(50) NOT NULL, " +
            "user_id VARCHAR(255), " +
            "customer_name VARCHAR(150), " +
            "mobile_number VARCHAR(20), " +
            "email VARCHAR(255), " +
            "state VARCHAR(100), " +
            "booking_details VARCHAR(500), " +
            "booking_date DATETIME, " +
            "amount DECIMAL(12,2) DEFAULT 0.00, " +
            "status VARCHAR(50) DEFAULT 'Confirmed', " +
            "created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, " +
            "INDEX idx_play_bookings_vendor_date (vendor_id, booking_date))"
        };
        for (String ddl : playTableDdls) {
            try {
                jdbcTemplate.execute(ddl);
            } catch (Exception ex) {
                System.err.println("Note on play table initialization: " + ex.getMessage());
            }
        }
        addColumnIfMissing("play_bookings", "user_id", "VARCHAR(255)");
        addColumnIfMissing("play_bookings", "mobile_number", "VARCHAR(20)");
        addColumnIfMissing("play_bookings", "email", "VARCHAR(255)");
        addColumnIfMissing("play_bookings", "state", "VARCHAR(100)");

        jdbcTemplate.execute(
            "CREATE TABLE IF NOT EXISTS payment (" +
            "payment_id VARCHAR(64) PRIMARY KEY, " +
            "booking_id VARCHAR(64) NOT NULL, " +
            "user_id VARCHAR(255), " +
            "razorpay_order_id VARCHAR(100), " +
            "razorpay_payment_id VARCHAR(100), " +
            "booking_amount DECIMAL(12,2) DEFAULT 0.00, " +
            "gst_percentage DECIMAL(7,4) DEFAULT 0.00, " +
            "gst_amount DECIMAL(12,2) DEFAULT 0.00, " +
            "convenience_fee DECIMAL(12,2) DEFAULT 0.00, " +
            "total_amount DECIMAL(12,2) DEFAULT 0.00, " +
            "amount DECIMAL(12,2) DEFAULT 0.00, " +
            "currency VARCHAR(10) DEFAULT 'INR', " +
            "payment_method VARCHAR(50), " +
            "payment_type VARCHAR(50), " +
            "payment_status VARCHAR(50) DEFAULT 'PENDING', " +
            "transaction_id VARCHAR(255), " +
            "payment_date DATETIME, " +
            "created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, " +
            "updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP, " +
            "INDEX idx_payment_booking_created (booking_id, created_at), " +
            "INDEX idx_payment_razorpay_order (razorpay_order_id))"
        );
        addColumnIfMissing("payment", "user_id", "VARCHAR(255)");
        addColumnIfMissing("payment", "razorpay_order_id", "VARCHAR(100)");
        addColumnIfMissing("payment", "razorpay_payment_id", "VARCHAR(100)");
        addColumnIfMissing("payment", "amount", "DECIMAL(12,2) DEFAULT 0.00");
        addColumnIfMissing("payment", "currency", "VARCHAR(10) DEFAULT 'INR'");
        addColumnIfMissing("payment", "payment_type", "VARCHAR(50)");
        addColumnIfMissing("payment", "created_at", "TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP");
        addColumnIfMissing("payment", "updated_at", "TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP");

        // STORE MODULE TABLES
        String[] storeTableDdls = {
            "CREATE TABLE IF NOT EXISTS vendor_store_details (" +
            "id BIGINT AUTO_INCREMENT PRIMARY KEY, " +
            "vendor_id VARCHAR(50) NOT NULL UNIQUE, " +
            "category_id VARCHAR(50), " +
            "first_name VARCHAR(100), " +
            "last_name VARCHAR(100), " +
            "phone_number VARCHAR(20), " +
            "email VARCHAR(255), " +
            "store_name VARCHAR(200), " +
            "business_type VARCHAR(500), " +
            "store_description TEXT, " +
            "store_category VARCHAR(150), " +
            "main_category VARCHAR(150), " +
            "subcategories JSON, " +
            "order_processing_time VARCHAR(100), " +
            "return_policy VARCHAR(255), " +
            "return_window VARCHAR(100), " +
            "cancellation_policy TEXT, " +
            "gift_wrapping VARCHAR(100), " +
            "street_address VARCHAR(500), " +
            "address_type VARCHAR(100), " +
            "city VARCHAR(100), " +
            "area VARCHAR(150), " +
            "state VARCHAR(100), " +
            "postal_code VARCHAR(20), " +
            "latitude DECIMAL(10,7), " +
            "longitude DECIMAL(10,7), " +
            "working_days_hours JSON, " +
            "store_logo LONGTEXT, " +
            "created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, " +
            "updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP)",

            "CREATE TABLE IF NOT EXISTS products (" +
            "product_id VARCHAR(64) PRIMARY KEY, " +
            "vendor_id VARCHAR(50) NOT NULL, " +
            "product_name VARCHAR(255), " +
            "brand VARCHAR(150), " +
            "sku VARCHAR(100), " +
            "price DECIMAL(12,2), " +
            "original_price DECIMAL(12,2), " +
            "stock_quantity INT DEFAULT 0, " +
            "reorder_level INT DEFAULT 0, " +
            "stock_status VARCHAR(50), " +
            "subcategory VARCHAR(150), " +
            "product_location VARCHAR(255), " +
            "description TEXT, " +
            "tags VARCHAR(500), " +
            "product_image LONGTEXT, " +
            "created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP)",

            "CREATE TABLE IF NOT EXISTS product_categories (" +
            "category_id VARCHAR(64) PRIMARY KEY, " +
            "vendor_id VARCHAR(50) NOT NULL, " +
            "category_name VARCHAR(150), " +
            "description TEXT, " +
            "location VARCHAR(255), " +
            "status VARCHAR(50), " +
            "image LONGTEXT, " +
            "created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP)",

            "UPDATE store_details SET status = 'INACTIVE' WHERE store_id REGEXP '^STORE_.*_[0-9]+$'",

            "UPDATE event SET event_status = 'INACTIVE' WHERE category_name = 'Stores' AND id REGEXP '^STORE_.*_[0-9]+$'",

            "UPDATE store_details sd SET sd.catalogue = '[]' WHERE sd.store_id LIKE 'STORE_%' AND NOT EXISTS (SELECT 1 FROM store_photos sp WHERE sp.vendor_id = sd.vendor_id AND UPPER(COALESCE(sp.photo_type, '')) = 'CATALOGUE')",

            "ALTER TABLE event MODIFY COLUMN event_images LONGTEXT",

            "ALTER TABLE store_product MODIFY COLUMN product_image LONGTEXT",

            "ALTER TABLE store_category MODIFY COLUMN image LONGTEXT",

            "ALTER TABLE activities MODIFY COLUMN image LONGTEXT",
            "ALTER TABLE activities MODIFY COLUMN description TEXT NULL",
            "ALTER TABLE activities MODIFY COLUMN tags VARCHAR(1000) NULL",
            "ALTER TABLE activities MODIFY COLUMN venue VARCHAR(255) NULL",
            "ALTER TABLE activities MODIFY COLUMN location VARCHAR(255) NULL",
            "ALTER TABLE activities MODIFY COLUMN price DECIMAL(10,2) NULL DEFAULT 0.00",
            "ALTER TABLE activities MODIFY COLUMN date DATE NULL",
            "ALTER TABLE activities MODIFY COLUMN day VARCHAR(50) NULL",
            "ALTER TABLE activities MODIFY COLUMN duration VARCHAR(100) NULL",
            "ALTER TABLE activities MODIFY COLUMN min_participants INT NULL",
            "ALTER TABLE activities MODIFY COLUMN max_participants INT NULL",
            "ALTER TABLE activities MODIFY COLUMN meeting_point VARCHAR(500) NULL",
            "ALTER TABLE activities MODIFY COLUMN location_type VARCHAR(100) NULL",
            "ALTER TABLE activities MODIFY COLUMN rating DECIMAL(3,2) NULL DEFAULT 0.00",
            "ALTER TABLE activities MODIFY COLUMN review_count INT NULL DEFAULT 0",
            "ALTER TABLE activities MODIFY COLUMN distance DECIMAL(10,2) NULL",
            "ALTER TABLE activities MODIFY COLUMN days INT NULL",
            "ALTER TABLE activities MODIFY COLUMN badge VARCHAR(100) NULL",
            "ALTER TABLE activities MODIFY COLUMN badge_color VARCHAR(50) NULL",

            "CREATE TABLE IF NOT EXISTS store_orders (" +
            "order_id VARCHAR(64) PRIMARY KEY, " +
            "vendor_id VARCHAR(50) NOT NULL, " +
            "customer_name VARCHAR(150), " +
            "item_count INT DEFAULT 0, " +
            "order_date DATE, " +
            "amount DECIMAL(12,2), " +
            "status VARCHAR(50), " +
            "created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP)",

            "CREATE TABLE IF NOT EXISTS dining_categories (" +
            "category_id VARCHAR(64) PRIMARY KEY, " +
            "vendor_id VARCHAR(50) NOT NULL, " +
            "name VARCHAR(150) NOT NULL, " +
            "description TEXT, " +
            "location VARCHAR(255), " +
            "image LONGTEXT, " +
            "status VARCHAR(50) DEFAULT 'ACTIVE', " +
            "created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, " +
            "updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP)",

            "CREATE TABLE IF NOT EXISTS event_categories (" +
            "category_id VARCHAR(64) PRIMARY KEY, " +
            "vendor_id VARCHAR(50) NOT NULL, " +
            "name VARCHAR(150) NOT NULL, " +
            "description TEXT, " +
            "location VARCHAR(255), " +
            "image LONGTEXT, " +
            "status VARCHAR(50) DEFAULT 'ACTIVE', " +
            "created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, " +
            "updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP)",

            "ALTER TABLE category MODIFY COLUMN category_image LONGTEXT",

            "ALTER TABLE event_artists MODIFY COLUMN event_id VARCHAR(64) NULL",

            "CREATE TABLE IF NOT EXISTS store_hours (" +
            "id BIGINT AUTO_INCREMENT PRIMARY KEY, " +
            "vendor_id VARCHAR(50) NOT NULL, " +
            "day_of_week VARCHAR(20) NOT NULL, " +
            "opening_time TIME, " +
            "closing_time TIME, " +
            "is_closed BOOLEAN NOT NULL DEFAULT FALSE, " +
            "updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP, " +
            "UNIQUE KEY uk_store_hours_vendor_day (vendor_id, day_of_week))",

            "CREATE TABLE IF NOT EXISTS store_photos (" +
            "photo_id VARCHAR(64) PRIMARY KEY, " +
            "vendor_id VARCHAR(50) NOT NULL, " +
            "photo_url LONGTEXT, " +
            "photo_type VARCHAR(50), " +
            "display_order INT DEFAULT 0, " +
            "status VARCHAR(50), " +
            "original_filename VARCHAR(255), " +
            "public_id VARCHAR(500), " +
            "file_format VARCHAR(50), " +
            "file_size_bytes BIGINT, " +
            "image_width INT, " +
            "image_height INT, " +
            "created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP)",

            "CREATE TABLE IF NOT EXISTS store_policies (" +
            "policy_id VARCHAR(64) PRIMARY KEY, " +
            "vendor_id VARCHAR(50) NOT NULL, " +
            "policy_type VARCHAR(100), " +
            "policy_title VARCHAR(200), " +
            "policy_description TEXT, " +
            "status VARCHAR(50), " +
            "created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, " +
            "updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP)",

            "CREATE TABLE IF NOT EXISTS store_offers (" +
            "offer_id VARCHAR(64) PRIMARY KEY, " +
            "vendor_id VARCHAR(50) NOT NULL, " +
            "offer_name VARCHAR(255), " +
            "description TEXT, " +
            "discount_type VARCHAR(50), " +
            "discount_value DECIMAL(12,2), " +
            "coupon_code VARCHAR(100), " +
            "minimum_order_amount DECIMAL(12,2), " +
            "start_date DATETIME, " +
            "end_date DATETIME, " +
            "status VARCHAR(50), " +
            "id VARCHAR(64), " +
            "start_time TIME, " +
            "end_time TIME, " +
            "valid_all_day BOOLEAN, " +
            "slots_left INT, " +
            "booking_required BOOLEAN, " +
            "created_by VARCHAR(100), " +
            "updated_at DATETIME, " +
            "updated_by VARCHAR(100), " +
            "created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP)"
        };

        for (String ddl : storeTableDdls) {
            try {
                jdbcTemplate.execute(ddl);
            } catch (Exception ex) {
                System.err.println("Note on store table initialization: " + ex.getMessage());
            }
        }

        jdbcTemplate.execute(
                "ALTER TABLE vendor_store_details MODIFY COLUMN business_type VARCHAR(500) NULL");
        jdbcTemplate.execute(
                "ALTER TABLE store_details MODIFY COLUMN store_description TEXT NULL");
        jdbcTemplate.execute(
                "ALTER TABLE store_details MODIFY COLUMN about_store TEXT NULL");
        jdbcTemplate.execute(
                "ALTER TABLE store_details MODIFY COLUMN short_description VARCHAR(500) NULL");
        jdbcTemplate.execute(
                "ALTER TABLE store_details MODIFY COLUMN street_address VARCHAR(500) NULL");
        addColumnIfMissing("vendor_dining_details", "restaurant_logo", "LONGTEXT");
        addColumnIfMissing("store_photos", "original_filename", "VARCHAR(255)");
        addColumnIfMissing("store_photos", "public_id", "VARCHAR(500)");
        addColumnIfMissing("store_photos", "file_format", "VARCHAR(50)");
        addColumnIfMissing("store_photos", "file_size_bytes", "BIGINT");
        addColumnIfMissing("store_photos", "image_width", "INT");
        addColumnIfMissing("store_photos", "image_height", "INT");
        addColumnIfMissing("product_categories", "image", "LONGTEXT");
        addColumnIfMissing("product_categories", "location", "VARCHAR(255)");
        addColumnIfMissing("store_category", "image", "LONGTEXT");
        addColumnIfMissing("store_category", "location", "VARCHAR(255)");
        addColumnIfMissing("products", "product_location", "VARCHAR(255)");
        addColumnIfMissing("category", "location", "VARCHAR(255)");
        addColumnIfMissing("category", "display_order", "INT DEFAULT 1");
        addColumnIfMissing("event_artists", "vendor_id", "VARCHAR(50)");
        addColumnIfMissing("activities", "vendor_id", "VARCHAR(50)");
        addColumnIfMissing("activities", "min_participants", "INT");
        addColumnIfMissing("activities", "max_participants", "INT");
        addColumnIfMissing("activities", "meeting_point", "VARCHAR(500)");
        addColumnIfMissing("activities", "location_type", "VARCHAR(100)");
        addColumnIfMissing("vendor_play_details", "phone", "VARCHAR(30)");
        addColumnIfMissing("vendor_play_details", "amenities_list", "JSON");
        addColumnIfMissing("vendor_play_details", "suitable_ages", "VARCHAR(100)");
        addColumnIfMissing("time_slot", "slot_date", "VARCHAR(20)");
        dropCheckConstraints("activities");

        try {
            jdbcTemplate.execute(
                "UPDATE category SET display_order = 1 WHERE display_order IS NULL"
            );
            jdbcTemplate.execute(
                "UPDATE category c " +
                "INNER JOIN dining_categories dc ON c.category_id = dc.category_id " +
                "SET c.vendor_id = dc.vendor_id " +
                "WHERE (c.vendor_id IS NULL OR c.vendor_id = '') AND dc.vendor_id IS NOT NULL AND dc.vendor_id <> ''"
            );
            jdbcTemplate.execute(
                "INSERT INTO category (category_id, vendor_id, parent_category, category_name, description, location, category_image, display_order, status) " +
                "SELECT dc.category_id, dc.vendor_id, 'Dining', dc.name, dc.description, dc.location, dc.image, 1, COALESCE(NULLIF(dc.status, ''), 'ACTIVE') " +
                "FROM dining_categories dc " +
                "WHERE NOT EXISTS (SELECT 1 FROM category c WHERE c.category_id = dc.category_id)"
            );
            jdbcTemplate.execute(
                "INSERT INTO dining_categories (category_id, vendor_id, name, description, location, image, status) " +
                "SELECT c.category_id, c.vendor_id, c.category_name, c.description, c.location, c.category_image, COALESCE(NULLIF(c.status, ''), 'ACTIVE') " +
                "FROM category c " +
                "WHERE c.parent_category = 'Dining' AND c.vendor_id IS NOT NULL AND c.vendor_id <> '' " +
                "AND NOT EXISTS (SELECT 1 FROM dining_categories dc WHERE dc.category_id = c.category_id)"
            );
        } catch (Exception ex) {
            System.err.println("Note on dining_categories backfill: " + ex.getMessage());
        }

        try {
            jdbcTemplate.execute(
                "INSERT INTO store_category (category_id, category_name, category_description, location, image, rating, review_count, status, created_at, created_by) " +
                "SELECT p.category_id, p.category_name, p.description, p.location, p.image, 0.0, 0, " +
                "COALESCE(NULLIF(UPPER(p.status), ''), 'ACTIVE'), COALESCE(p.created_at, NOW()), COALESCE(NULLIF(p.vendor_id, ''), 'VENDOR') " +
                "FROM product_categories p " +
                "ON DUPLICATE KEY UPDATE " +
                "category_name = VALUES(category_name), category_description = VALUES(category_description), " +
                "location = VALUES(location), image = VALUES(image), status = VALUES(status), updated_at = NOW()"
            );
            jdbcTemplate.execute(
                "UPDATE store_category sc SET sc.status = 'INACTIVE' " +
                "WHERE NOT EXISTS (SELECT 1 FROM product_categories pc WHERE pc.category_id = sc.category_id)"
            );
        } catch (Exception ex) {
            System.err.println("Note on store_category backfill: " + ex.getMessage());
        }

        try {
            jdbcTemplate.execute(
                "INSERT INTO store_product (product_id, vendor_id, subcategory_id, product_name, short_description, product_description, sku, brand, product_location, product_tags, product_price, original_price, stock_status, available_quantity, product_image, rating, review_count, status, created_at, created_by) " +
                "SELECT p.product_id, p.vendor_id, COALESCE(NULLIF(p.subcategory, ''), 'GENERAL'), p.product_name, p.description, p.description, p.sku, p.brand, p.product_location, p.tags, COALESCE(p.price, 0.00), p.original_price, p.stock_status, COALESCE(p.stock_quantity, 0), p.product_image, 0.0, 0, 'ACTIVE', COALESCE(p.created_at, NOW()), COALESCE(NULLIF(p.vendor_id, ''), 'VENDOR') " +
                "FROM products p " +
                "ON DUPLICATE KEY UPDATE " +
                "vendor_id = VALUES(vendor_id), subcategory_id = VALUES(subcategory_id), product_name = VALUES(product_name), " +
                "short_description = VALUES(short_description), product_description = VALUES(product_description), " +
                "sku = VALUES(sku), brand = VALUES(brand), product_location = VALUES(product_location), product_tags = VALUES(product_tags), " +
                "product_price = VALUES(product_price), original_price = VALUES(original_price), stock_status = VALUES(stock_status), " +
                "available_quantity = VALUES(available_quantity), product_image = VALUES(product_image), status = 'ACTIVE', updated_at = NOW()"
            );
            jdbcTemplate.execute(
                "UPDATE store_product sp SET sp.status = 'INACTIVE' " +
                "WHERE NOT EXISTS (SELECT 1 FROM products p WHERE p.product_id = sp.product_id)"
            );
        } catch (Exception ex) {
            System.err.println("Note on store_product backfill: " + ex.getMessage());
        }
    }

    private void addColumnIfMissing(
            String tableName, String columnName, String columnDefinition) {
        Integer tableCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.tables "
                        + "WHERE table_schema = DATABASE() AND table_name = ?",
                Integer.class,
                tableName);

        if (tableCount == null || tableCount == 0) {
            System.err.println("Skipping column initialization because table "
                    + tableName + " does not exist");
            return;
        }

        Integer columnCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.columns "
                        + "WHERE table_schema = DATABASE() "
                        + "AND table_name = ? AND column_name = ?",
                Integer.class,
                tableName,
                columnName);

        if (columnCount == null || columnCount == 0) {
            jdbcTemplate.execute(
                    "ALTER TABLE `" + tableName + "` ADD COLUMN `"
                            + columnName + "` " + columnDefinition);
        }
    }

    private void dropCheckConstraints(String tableName) {
        try {
            java.util.List<String> checkNames = jdbcTemplate.queryForList(
                    "SELECT constraint_name FROM information_schema.table_constraints "
                            + "WHERE table_schema = DATABASE() AND table_name = ? AND constraint_type = 'CHECK'",
                    String.class,
                    tableName);
            for (String checkName : checkNames) {
                if (checkName != null && !checkName.isBlank()) {
                    try {
                        jdbcTemplate.execute(
                                "ALTER TABLE `" + tableName + "` DROP CHECK `" + checkName + "`");
                    } catch (Exception ex) {
                        System.err.println("Note dropping check constraint " + checkName + ": " + ex.getMessage());
                    }
                }
            }
        } catch (Exception ex) {
            System.err.println("Note querying check constraints on " + tableName + ": " + ex.getMessage());
        }
    }
}
