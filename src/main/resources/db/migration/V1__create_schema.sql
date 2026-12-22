CREATE TABLE users (
    id             INT          NOT NULL AUTO_INCREMENT,
    name           VARCHAR(100) NOT NULL,
    empid          VARCHAR(50)  NOT NULL,
    role           VARCHAR(50)  NOT NULL,
    manager_access INT          NOT NULL DEFAULT 0,
    location       VARCHAR(100),
    module         VARCHAR(100),
    email          VARCHAR(255) NOT NULL,
    password       VARCHAR(255) NOT NULL,
    created_at     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uq_users_empid (empid),
    UNIQUE KEY uq_users_email (email)
);

CREATE TABLE leaves (
    id         BIGINT      NOT NULL AUTO_INCREMENT,
    user_id    INT         NOT NULL,
    leave_date DATE        NOT NULL,
    type       VARCHAR(10) NOT NULL,
    created_at TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uq_leaves_user_date (user_id, leave_date),   -- one leave per person per day
    KEY idx_leaves_date (leave_date),                       -- calendar loads by date range
    CONSTRAINT fk_leaves_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT chk_leaves_type CHECK (type IN ('P', 'U', '1HF', '2HF'))
);

CREATE TABLE holidays (
    holiday_date DATE         NOT NULL,
    name         VARCHAR(100) NOT NULL,
    PRIMARY KEY (holiday_date)
);
