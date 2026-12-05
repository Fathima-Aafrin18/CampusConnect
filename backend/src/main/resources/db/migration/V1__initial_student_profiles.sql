CREATE TABLE students (
    id BIGINT NOT NULL AUTO_INCREMENT,
    department VARCHAR(255) NULL,
    email VARCHAR(255) NULL,
    name VARCHAR(255) NULL,
    register_number VARCHAR(20) NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB;
