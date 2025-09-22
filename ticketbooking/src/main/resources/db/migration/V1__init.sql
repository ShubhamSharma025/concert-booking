CREATE TABLE venue (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    address VARCHAR(255),
    total_capacity INT NOT NULL
);

CREATE TABLE event (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    venue_id BIGINT NOT NULL REFERENCES venue(id),
    total_capacity INT NOT NULL,
    left_capacity INT NOT NULL
);
