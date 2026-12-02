ALTER TABLE product
ADD CONSTRAINT chk_price_positive CHECK (price > 0),
ADD CONSTRAINT chk_quantity_greater_or_equals_zero CHECK (quantity >= 0);