CREATE TABLE item_matches (
    id BIGINT NOT NULL AUTO_INCREMENT,
    lost_item_id BIGINT NOT NULL,
    found_item_id BIGINT NOT NULL,
    score INT NOT NULL,
    matching_reasons VARCHAR(1000) NOT NULL,
    rules_version VARCHAR(30) NOT NULL,
    calculated_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_match_pair UNIQUE (lost_item_id, found_item_id),
    CONSTRAINT fk_match_lost FOREIGN KEY (lost_item_id) REFERENCES lost_items (id),
    CONSTRAINT fk_match_found FOREIGN KEY (found_item_id) REFERENCES found_items (id),
    INDEX idx_match_score (score)
) ENGINE=InnoDB;
