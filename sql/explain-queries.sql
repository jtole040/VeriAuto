ANALYZE;

\echo '===== Option 2 (Search cars): active Toyotas under $15,000 and 150,000 miles ====='
\echo '      Index: vehicle_make_idx (make)'
EXPLAIN ANALYZE
SELECT L.listing_id, V.year, V.make, V.model, L.mileage, L.asking_price,
       U.first_name || ' ' || U.last_name AS seller, U.email, U.phone
FROM listing L
JOIN vehicle V ON L.vin = V.vin
JOIN users U ON L.seller_id = U.user_id
WHERE L.status = 'active'
  AND LOWER(V.make) = LOWER('Toyota')
  AND L.asking_price <= 15000
  AND L.mileage <= 150000
ORDER BY L.asking_price;

\echo '===== Option 5 (Find cars by color): white cars ====='
\echo '      Index: vehicle_color_idx (color)'
EXPLAIN ANALYZE
SELECT V.vin, V.make, V.model, V.year, V.color
FROM vehicle V
WHERE LOWER(V.color) = LOWER('White')
ORDER BY V.make, V.model, V.year;