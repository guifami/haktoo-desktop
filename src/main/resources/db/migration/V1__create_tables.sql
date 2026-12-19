CREATE TABLE users (
    id            BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    name          VARCHAR(50)  NOT NULL,
    email         VARCHAR(100) NOT NULL,
    enrollment    VARCHAR(10)  NOT NULL,
    password_hash VARCHAR(200) NOT NULL,
    teacher       BOOLEAN      NOT NULL,
    CONSTRAINT uk_users_name UNIQUE (name),
    CONSTRAINT uk_users_enrollment UNIQUE (enrollment)
);

CREATE TABLE questions (
    number   INT          NOT NULL PRIMARY KEY,
    text     VARCHAR(100) NOT NULL,
    option_a VARCHAR(70)  NOT NULL,
    option_b VARCHAR(70)  NOT NULL,
    option_c VARCHAR(70)  NOT NULL,
    option_d VARCHAR(70)  NOT NULL,
    answer   INT          NOT NULL COMMENT '0 is the option A',
    CONSTRAINT ck_questions_number CHECK (number BETWEEN 1 AND 10),
    CONSTRAINT ck_questions_answer CHECK (answer BETWEEN 0 AND 3)
);

CREATE TABLE results (
    id           BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    user_id      BIGINT       NOT NULL,
    student_name VARCHAR(100) NOT NULL,
    course       VARCHAR(50)  NOT NULL,
    score        INT          NOT NULL,
    finished_at  TIMESTAMP    NOT NULL,
    CONSTRAINT fk_results_user FOREIGN KEY (user_id) REFERENCES users (id)
);
