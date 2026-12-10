ANALYZE;

\echo '===== Query 1 (JOIN): active Toyota listings under $15,000 ====='
\echo '      Index: vehicle_make_idx (make), listing_asking_price_idx (price)'
EXPLAIN ANALYZE
SELECT L.listing_id, V.year, V.make, V.model, L.mileage, L.asking_price,
       V.title_status, U.first_name || ' ' || U.last_name AS seller, U.email, U.phone
FROM listing L
JOIN vehicle V ON L.vin = V.vin
JOIN users U ON L.seller_id = U.user_id
WHERE L.status = 'active'
  AND LOWER(V.make) = LOWER('Toyota')
  AND L.asking_price <= 15000
ORDER BY L.asking_price;

\echo '===== Query 5 (RANKING): 5 cheapest cars ====='
\echo '      Index: listing_asking_price_idx (price)'
EXPLAIN ANALYZE
SELECT RANK() OVER (ORDER BY L.asking_price) AS rank,
       L.listing_id, V.year, V.make, V.model, L.mileage, L.asking_price,
       V.title_status, V.frame_damage
FROM listing L
JOIN vehicle V ON L.vin = V.vin
WHERE L.status = 'active'
ORDER BY rank
LIMIT 5;