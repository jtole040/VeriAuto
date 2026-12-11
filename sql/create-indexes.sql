\i sql/create-tables.sql

DROP INDEX IF EXISTS vehicle_make_idx;
DROP INDEX IF EXISTS listing_asking_price_idx;

-- Option 2 (Search cars)
CREATE INDEX vehicle_make_idx
ON vehicle
USING BTREE
(LOWER(make));

-- Option 5 (Find cars by color)
CREATE INDEX vehicle_color_idx
ON vehicle
USING BTREE
(LOWER(color));