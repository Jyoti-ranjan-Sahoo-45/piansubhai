CREATE TABLE IF NOT EXISTS states (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS districts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    state_id BIGINT NOT NULL,
    name VARCHAR(100) NOT NULL,
    FOREIGN KEY (state_id) REFERENCES states(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS cities (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    district_id BIGINT NOT NULL,
    name VARCHAR(100) NOT NULL,
    FOREIGN KEY (district_id) REFERENCES districts(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS waste_categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    mobile VARCHAR(20) NOT NULL UNIQUE,
    email VARCHAR(191) NOT NULL UNIQUE,
    company VARCHAR(255),
    state_id BIGINT,
    district_id BIGINT,
    city_id BIGINT,
    pincode VARCHAR(10) NOT NULL,
    password VARCHAR(255) NOT NULL,
    active BIT(1) NOT NULL DEFAULT 1,
    created_at DATETIME,
    FOREIGN KEY (state_id) REFERENCES states(id),
    FOREIGN KEY (district_id) REFERENCES districts(id),
    FOREIGN KEY (city_id) REFERENCES cities(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS vendors (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    contact VARCHAR(20) NOT NULL UNIQUE,
    company VARCHAR(255),
    email VARCHAR(191) NOT NULL UNIQUE,
    state_id BIGINT,
    district_id BIGINT,
    city_id BIGINT,
    pincode VARCHAR(10) NOT NULL,
    password VARCHAR(255) NOT NULL,
    active BIT(1) NOT NULL DEFAULT 1,
    subscription_status VARCHAR(20),
    subscription_expiry DATETIME,
    rating DOUBLE DEFAULT 0,
    completed_pickups INT DEFAULT 0,
    avg_response_time DOUBLE DEFAULT 0,
    created_at DATETIME,
    service_area VARCHAR(255),
    FOREIGN KEY (state_id) REFERENCES states(id),
    FOREIGN KEY (district_id) REFERENCES districts(id),
    FOREIGN KEY (city_id) REFERENCES cities(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS vendor_preferred_categories (
    vendor_id BIGINT NOT NULL,
    category_id BIGINT NOT NULL,
    PRIMARY KEY (vendor_id, category_id),
    FOREIGN KEY (vendor_id) REFERENCES vendors(id),
    FOREIGN KEY (category_id) REFERENCES waste_categories(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS pickup_requests (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    request_id VARCHAR(50) NOT NULL UNIQUE,
    user_id BIGINT NOT NULL,
    vendor_id BIGINT,
    category_id BIGINT,
    custom_category VARCHAR(255),
    sub_category VARCHAR(255),
    quantity DOUBLE NOT NULL,
    unit VARCHAR(20) NOT NULL,
    pickup_location VARCHAR(500) NOT NULL,
    pickup_date DATE NOT NULL,
    pickup_time TIME NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    vendor_cost DECIMAL(10,2),
    additional_charges DECIMAL(10,2),
    platform_fee DECIMAL(10,2),
    total_amount DECIMAL(10,2),
    payment_status VARCHAR(20) DEFAULT 'PENDING',
    disposal_method VARCHAR(255),
    disposal_facility VARCHAR(255),
    disposal_date DATE,
    disposal_evidence_path VARCHAR(500),
    reject_reason VARCHAR(255),
    vendor_remarks VARCHAR(500),
    hazardous BIT(1) DEFAULT 0,
    contact_person VARCHAR(255),
    alternate_contact VARCHAR(20),
    special_instructions VARCHAR(500),
    remarks TEXT,
    created_at DATETIME,
    updated_at DATETIME,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (vendor_id) REFERENCES vendors(id),
    FOREIGN KEY (category_id) REFERENCES waste_categories(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS request_images (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    request_id BIGINT NOT NULL,
    image_path VARCHAR(500) NOT NULL,
    type VARCHAR(30) NOT NULL,
    FOREIGN KEY (request_id) REFERENCES pickup_requests(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS request_status_history (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    request_id BIGINT NOT NULL,
    from_status VARCHAR(30),
    to_status VARCHAR(30) NOT NULL,
    changed_by VARCHAR(255),
    changed_by_role VARCHAR(20),
    remarks TEXT,
    created_at DATETIME NOT NULL,
    FOREIGN KEY (request_id) REFERENCES pickup_requests(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS payments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    request_id BIGINT NOT NULL,
    vendor_amount DECIMAL(10,2) NOT NULL,
    platform_fee DECIMAL(10,2) NOT NULL,
    total_amount DECIMAL(10,2) NOT NULL,
    screenshot_path VARCHAR(500),
    transaction_ref VARCHAR(255),
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING_VERIFICATION',
    verified_by BIGINT,
    verified_at DATETIME,
    admin_remarks VARCHAR(500),
    created_at DATETIME NOT NULL,
    FOREIGN KEY (request_id) REFERENCES pickup_requests(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS notifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    recipient_id BIGINT NOT NULL,
    recipient_role VARCHAR(20) NOT NULL,
    title VARCHAR(255) NOT NULL,
    message TEXT,
    type VARCHAR(50),
    is_read BIT(1) NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS disposal_reports (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    request_id BIGINT NOT NULL,
    report_number VARCHAR(100) NOT NULL UNIQUE,
    report_url VARCHAR(500) NOT NULL,
    role VARCHAR(20) NOT NULL,
    created_at DATETIME NOT NULL,
    FOREIGN KEY (request_id) REFERENCES pickup_requests(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS vendor_subscriptions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    vendor_id BIGINT NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    plan_name VARCHAR(50),
    billing_cycle VARCHAR(20),
    transaction_ref VARCHAR(255),
    payment_screenshot VARCHAR(500),
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    activated_by BIGINT,
    valid_from DATETIME,
    valid_until DATETIME,
    created_at DATETIME NOT NULL,
    FOREIGN KEY (vendor_id) REFERENCES vendors(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS audit_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    time DATETIME NOT NULL,
    actor VARCHAR(255) NOT NULL,
    action VARCHAR(255) NOT NULL,
    entity VARCHAR(255),
    created_at DATETIME NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

