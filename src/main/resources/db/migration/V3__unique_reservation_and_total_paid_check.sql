ALTER TABLE orders
    DROP CONSTRAINT orders_total_paid_check;

ALTER TABLE orders
    ADD CONSTRAINT orders_total_paid_check CHECK (total_paid >= 0);

CREATE UNIQUE INDEX uq_orders_active_bun_id
    ON orders (bun_id)
    WHERE bun_id IS NOT NULL;