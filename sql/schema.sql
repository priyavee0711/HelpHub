-- HelpHub database schema (MySQL / MariaDB / H2 compatible)
-- With the default H2 setup you do NOT need to run this: Hibernate creates the tables.
-- Use it when switching to MySQL (see README) and set spring.jpa.hibernate.ddl-auto=none.

CREATE TABLE users (
  id            BIGINT AUTO_INCREMENT PRIMARY KEY,
  name          VARCHAR(60)  NOT NULL,
  email         VARCHAR(120) NOT NULL UNIQUE,
  password_hash VARCHAR(200) NOT NULL,
  role          VARCHAR(20)  NOT NULL,            -- ORGANISATION, DONOR or VOLUNTEER
  created_at    TIMESTAMP,
  sample_data   BOOLEAN      NOT NULL DEFAULT FALSE
);

CREATE TABLE needs (
  id                BIGINT AUTO_INCREMENT PRIMARY KEY,
  organisation_id   BIGINT        NOT NULL,
  title             VARCHAR(100)  NOT NULL,
  description       VARCHAR(1000) NOT NULL,
  category          VARCHAR(40)   NOT NULL,
  location          VARCHAR(100),
  deadline          DATE,
  target_amount     BIGINT        NOT NULL DEFAULT 0,  -- rupees; 0 = money not requested
  item_name         VARCHAR(60),
  target_quantity   INT           NOT NULL DEFAULT 0,  -- 0 = items not requested
  volunteers_needed INT           NOT NULL DEFAULT 0,  -- 0 = volunteers not requested
  created_at        TIMESTAMP,
  sample_data       BOOLEAN       NOT NULL DEFAULT FALSE,
  FOREIGN KEY (organisation_id) REFERENCES users(id)
);

CREATE TABLE money_donations (
  id          BIGINT AUTO_INCREMENT PRIMARY KEY,
  need_id     BIGINT      NOT NULL,
  donor_id    BIGINT      NOT NULL,
  amount      BIGINT      NOT NULL,
  note        VARCHAR(200),
  status      VARCHAR(20) NOT NULL,               -- PLEDGED, RECEIVED or CANCELLED
  created_at  TIMESTAMP,
  sample_data BOOLEAN     NOT NULL DEFAULT FALSE,
  FOREIGN KEY (need_id)  REFERENCES needs(id),
  FOREIGN KEY (donor_id) REFERENCES users(id)
);

CREATE TABLE item_donations (
  id          BIGINT AUTO_INCREMENT PRIMARY KEY,
  need_id     BIGINT      NOT NULL,
  donor_id    BIGINT      NOT NULL,
  item_name   VARCHAR(60) NOT NULL,
  quantity    INT         NOT NULL,
  note        VARCHAR(200),
  status      VARCHAR(20) NOT NULL,               -- PLEDGED, RECEIVED or CANCELLED
  created_at  TIMESTAMP,
  sample_data BOOLEAN     NOT NULL DEFAULT FALSE,
  FOREIGN KEY (need_id)  REFERENCES needs(id),
  FOREIGN KEY (donor_id) REFERENCES users(id)
);

CREATE TABLE volunteer_registrations (
  id           BIGINT AUTO_INCREMENT PRIMARY KEY,
  need_id      BIGINT      NOT NULL,
  volunteer_id BIGINT      NOT NULL,
  message      VARCHAR(200),
  status       VARCHAR(20) NOT NULL,              -- REGISTERED, CONFIRMED or CANCELLED
  created_at   TIMESTAMP,
  sample_data  BOOLEAN     NOT NULL DEFAULT FALSE,
  FOREIGN KEY (need_id)      REFERENCES needs(id),
  FOREIGN KEY (volunteer_id) REFERENCES users(id),
  UNIQUE (need_id, volunteer_id)                  -- one registration per volunteer per need
);
