\i sql/create-tables.sql

DROP INDEX IF EXISTS vehicle_make_idx;
DROP INDEX IF EXISTS listing_asking_price_idx;

-- Query 1 (JOIN): search active listings by make
CREATE INDEX vehicle_make_idx
ON vehicle
USING BTREE
(LOWER(make));

-- Query 5 (RANKING): 5 cheapest cars, and Query 1's price limit
CREATE INDEX listing_asking_price_idx
ON listing
USING BTREE
(asking_price);