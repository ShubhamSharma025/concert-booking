CREATE TABLE orders (
    id BIGSERIAL PRIMARY KEY,
    total NUMERIC(10,2) NOT NULL,
    quantity BIGINT NOT NULL,
    placed_at BIGINT NOT NULL,
    customer_id BIGINT,
    event_id BIGINT,
    CONSTRAINT fk_orders_customer FOREIGN KEY (customer_id) REFERENCES customer(id) ON DELETE SET NULL,
    CONSTRAINT fk_orders_event FOREIGN KEY (event_id) REFERENCES event(id) ON DELETE SET NULL
);
