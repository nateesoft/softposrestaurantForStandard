-- Order type on the queue (FoodCenter): E = Dine-In, T = Take Away, D = Delivery (same codes as balance.R_ETD).
-- QueueService.ensureTable() applies this at startup (Login) when the column is missing,
-- so running it by hand is optional. Fails with "Duplicate column" if already applied.
ALTER TABLE queue_works
  ADD COLUMN queue_etd CHAR(1) NOT NULL DEFAULT 'E' AFTER queue_customer;
