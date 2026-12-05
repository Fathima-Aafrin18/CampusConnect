CREATE TABLE claims (
    id BIGINT NOT NULL AUTO_INCREMENT,
    found_item_id BIGINT NOT NULL,
    claimant_user_id BIGINT NOT NULL,
    verification_description TEXT NOT NULL,
    proof_path VARCHAR(512) NULL,
    status VARCHAR(20) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    reviewed_at DATETIME(6) NULL,
    reviewer_user_id BIGINT NULL,
    admin_remarks VARCHAR(2000) NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_claim_found FOREIGN KEY (found_item_id) REFERENCES found_items (id),
    CONSTRAINT fk_claimant_user FOREIGN KEY (claimant_user_id) REFERENCES users (id),
    CONSTRAINT fk_claim_reviewer FOREIGN KEY (reviewer_user_id) REFERENCES users (id),
    INDEX idx_claim_status_created (status, created_at),
    INDEX idx_claim_found (found_item_id),
    INDEX idx_claimant (claimant_user_id)
) ENGINE=InnoDB;

CREATE TABLE recoveries (
    id BIGINT NOT NULL AUTO_INCREMENT,
    found_item_id BIGINT NOT NULL,
    claim_id BIGINT NOT NULL,
    status VARCHAR(24) NOT NULL,
    confirmed_by_user_id BIGINT NULL,
    remarks VARCHAR(2000) NULL,
    recovered_at DATETIME(6) NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_recovery_found UNIQUE (found_item_id),
    CONSTRAINT uk_recovery_claim UNIQUE (claim_id),
    CONSTRAINT fk_recovery_found FOREIGN KEY (found_item_id) REFERENCES found_items (id),
    CONSTRAINT fk_recovery_claim FOREIGN KEY (claim_id) REFERENCES claims (id),
    CONSTRAINT fk_recovery_admin FOREIGN KEY (confirmed_by_user_id) REFERENCES users (id),
    INDEX idx_recovery_status (status)
) ENGINE=InnoDB;
