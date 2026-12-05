CREATE TABLE lost_items (
    id BIGINT NOT NULL AUTO_INCREMENT,
    item_name VARCHAR(120) NOT NULL,
    category VARCHAR(60) NOT NULL,
    description TEXT NOT NULL,
    event_date DATE NOT NULL,
    location VARCHAR(255) NOT NULL,
    identifying_details TEXT NULL,
    photo_path VARCHAR(512) NULL,
    report_status VARCHAR(16) NOT NULL,
    owner_user_id BIGINT NOT NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_lost_item_owner FOREIGN KEY (owner_user_id) REFERENCES users (id),
    INDEX idx_lost_status_date (report_status, event_date),
    INDEX idx_lost_category (category),
    INDEX idx_lost_owner (owner_user_id)
) ENGINE=InnoDB;

CREATE TABLE found_items (
    id BIGINT NOT NULL AUTO_INCREMENT,
    item_name VARCHAR(120) NOT NULL,
    category VARCHAR(60) NOT NULL,
    description TEXT NOT NULL,
    event_date DATE NOT NULL,
    location VARCHAR(255) NOT NULL,
    identifying_details TEXT NULL,
    photo_path VARCHAR(512) NULL,
    report_status VARCHAR(16) NOT NULL,
    owner_user_id BIGINT NOT NULL,
    created_at DATETIME(6) NOT NULL,
    updated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_found_item_owner FOREIGN KEY (owner_user_id) REFERENCES users (id),
    INDEX idx_found_status_date (report_status, event_date),
    INDEX idx_found_category (category),
    INDEX idx_found_owner (owner_user_id)
) ENGINE=InnoDB;
