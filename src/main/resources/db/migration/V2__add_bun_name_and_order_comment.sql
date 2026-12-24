ALTER TABLE buns
    ADD COLUMN name VARCHAR(100) NOT NULL DEFAULT 'Классическая булочка';

ALTER TABLE orders
    ADD COLUMN comment VARCHAR(255) NOT NULL DEFAULT 'Покупка на витрине';

UPDATE buns SET name = 'Булочка с корицей' WHERE id = 1;
UPDATE buns SET name = 'Булочка с маком' WHERE id = 2;
UPDATE buns SET name = 'Круассан сливочный' WHERE id = 3;