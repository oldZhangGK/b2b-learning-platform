-- Sprint 1.5: initial learning schema
-- account_id columns reference identity_db.accounts — no cross-schema FK by design (ADR-001).
-- Enrollment status values: ACTIVE, INACTIVE, EXPIRED
-- Video status values:      PENDING_UPLOAD, PROCESSING, READY, FAILED

CREATE TABLE courses (
    id          BIGINT       AUTO_INCREMENT PRIMARY KEY,
    title       VARCHAR(200) NOT NULL,
    description TEXT,
    published   BOOLEAN      NOT NULL DEFAULT FALSE,
    created_by  BIGINT       NOT NULL,
    created_at  DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at  DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6)
);

CREATE TABLE instructor_assignments (
    id          BIGINT      AUTO_INCREMENT PRIMARY KEY,
    course_id   BIGINT      NOT NULL,
    account_id  BIGINT      NOT NULL,
    assigned_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    UNIQUE KEY uq_course_instructor (course_id, account_id),
    CONSTRAINT fk_ia_course FOREIGN KEY (course_id) REFERENCES courses (id) ON DELETE CASCADE
);

CREATE TABLE enrollments (
    id          BIGINT      AUTO_INCREMENT PRIMARY KEY,
    course_id   BIGINT      NOT NULL,
    account_id  BIGINT      NOT NULL,
    status      VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    enrolled_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at  DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    UNIQUE KEY uq_enrollment (course_id, account_id),
    CONSTRAINT fk_enr_course FOREIGN KEY (course_id) REFERENCES courses (id) ON DELETE CASCADE
);

CREATE TABLE videos (
    id               BIGINT       AUTO_INCREMENT PRIMARY KEY,
    course_id        BIGINT       NOT NULL,
    title            VARCHAR(200) NOT NULL,
    position         INT          NOT NULL DEFAULT 0,
    duration_seconds INT,
    status           VARCHAR(20)  NOT NULL DEFAULT 'PENDING_UPLOAD',
    created_at       DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at       DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_vid_course FOREIGN KEY (course_id) REFERENCES courses (id) ON DELETE CASCADE
);
