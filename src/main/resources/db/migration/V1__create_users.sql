CREATE TABLE users (
                       id BIGINT NOT NULL AUTO_INCREMENT,

                       username VARCHAR(50) NOT NULL,
                       email VARCHAR(255) NOT NULL,
                       password_hash VARCHAR(255) NOT NULL,

                       display_name VARCHAR(100) NOT NULL,

                       role VARCHAR(30) NOT NULL DEFAULT 'USER',

                       enabled BOOLEAN NOT NULL DEFAULT TRUE,

                       created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                       updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
                           ON UPDATE CURRENT_TIMESTAMP,

                       CONSTRAINT pk_users
                           PRIMARY KEY (id),

                       CONSTRAINT uk_users_username
                           UNIQUE (username),

                       CONSTRAINT uk_users_email
                           UNIQUE (email)
);

CREATE INDEX idx_users_username
    ON users (username);

CREATE INDEX idx_users_email
    ON users (email);