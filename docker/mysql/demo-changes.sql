USE shop;

INSERT INTO customers (name, email, balance) VALUES ('Grace Hopper', 'grace@example.com', 75.25);

UPDATE customers SET balance = balance + 10 WHERE name = 'Ada Lovelace';

START TRANSACTION;
UPDATE customers SET email = 'turing@example.com' WHERE name = 'Alan Turing';
DELETE FROM customers WHERE name = 'Grace Hopper';
COMMIT;


SET @ddl = IF(
  (SELECT COUNT(*) FROM information_schema.columns
    WHERE table_schema = 'shop' AND table_name = 'customers' AND column_name = 'country') = 0,
  'ALTER TABLE customers ADD COLUMN country VARCHAR(2)',
  'ALTER TABLE customers MODIFY COLUMN country VARCHAR(2)');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

INSERT INTO customers (name, email, country) VALUES ('Linus Torvalds', 'linus@example.com', 'FI');
