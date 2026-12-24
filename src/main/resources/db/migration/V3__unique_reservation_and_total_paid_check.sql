ALTER TABLE orders
    DROP CONSTRAINT IF EXISTS orders_total_paid_check;

ALTER TABLE orders
    ADD CONSTRAINT orders_total_paid_check CHECK (total_paid >= 0);

WITH duplicate_reservations AS (
    SELECT id,
           ROW_NUMBER() OVER (PARTITION BY bun_id ORDER BY id ASC) AS rn
    FROM orders
    WHERE bun_id IS NOT NULL
)
UPDATE orders o
SET bun_id = NULL,
    comment = LEFT(o.comment || ' (резерв снят при миграции V3)', 255)
FROM duplicate_reservations dr
WHERE o.id = dr.id
  AND dr.rn > 1;

CREATE UNIQUE INDEX uq_orders_active_bun_id
    ON orders (bun_id)
    WHERE bun_id IS NOT NULL;
