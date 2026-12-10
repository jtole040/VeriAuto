--INVALID INSERTS

-- Duplicate primary key, user_id 1 already exists
BEGIN;
INSERT INTO users
VALUES (1, 'Test', 'User', 'new@gmail.com', NULL);
ROLLBACK;

--Duplicate email, email already belongs to user 1
BEGIN;
INSERT INTO users
VALUES (21, 'Test', 'User', 'avariv@gmail.com', NULL);
ROLLBACK;

-- Duplicate composite key, user 12 already flagged listing 7
BEGIN;
INSERT INTO flags
VALUES (12, 7, 'Flagging again.', '2026-11-05', 'pending');
ROLLBACK;

--Missing required email
BEGIN;
INSERT INTO users
VALUES (21, 'Test', 'User', NULL, NULL);
ROLLBACK;

--Missing required listing status
BEGIN;
INSERT INTO listing
VALUES (101, 1, 'DEMV0000000000001', 9000, 150000, NULL, NULL, NULL);
ROLLBACK;

--Seller that doesnt exist
BEGIN;
INSERT INTO listing
VALUES (101, 999, 'DEMV0000000000001', 9000, 150000, NULL, NULL, 'draft');
ROLLBACK;

 
 
--Delete a user who still has listings
BEGIN;
DELETE FROM users
WHERE user_id = 1;
ROLLBACK;

-- Testing Negative asking price
BEGIN;
INSERT INTO listing
VALUES (101, 1, 'DEMV0000000000001', -500, 150000, NULL, NULL, 'draft');
ROLLBACK;

--Testing Negative mileage
BEGIN;
INSERT INTO listing
VALUES (101, 1, 'DEMV0000000000001', 9000, -5, NULL, NULL, 'draft');
ROLLBACK;

--VIN longer than CHAR(17) (18 characters)
BEGIN;
INSERT INTO vehicle
VALUES ('TEST00000000000001', 'Toyota', 'Corolla', 2015, 'Black', '1.8L I4', 'clean', false);
ROLLBACK;

--First name longer than VARCHAR(50) (51 characters)
BEGIN;
INSERT INTO users
VALUES (21, REPEAT('A', 51), 'User', 'cgromo@gmail.com', NULL);
ROLLBACK;


--Year out of range for NUMERIC(4,0) (5 digits)
BEGIN;
INSERT INTO vehicle
VALUES ('TEST0000000000001', 'Toyota', 'Corolla', 20150, 'Black', '1.8L I4', 'clean', false);
ROLLBACK;

--Valid Inserts

-- A vehicle can have many history reports (second report for vehicle 1).
BEGIN;

INSERT INTO vehicle_history_report
    (report_id, vin, uploaded_by, provider, report_date,
     accident_reported, owner_count, personal_use_only,
     last_recorded_mileage, lastmileage_recorded_date)
VALUES
    (61, 'DEMV0000000000001', 1, 'VeriAuto Synthetic Demo', '2026-11-10',
     false, 2, true, 148237, '2026-10-31');

ROLLBACK;

--A sold vehicle can be relisted (vehicle 86 gets a new active listing)
BEGIN;
INSERT INTO listing
VALUES (101, 3, 'DEMV0000000000086', 16500, 125000, 'Relisted 2012 Ford Fusion.', '2026-11-10', 'active');
ROLLBACK;


--A user can save many listings (user 14 already saved listing 11)
BEGIN;
INSERT INTO saves
VALUES (14, 12, '2026-11-05');
ROLLBACK;

--Service record document is optional
BEGIN;
INSERT INTO service_record
VALUES (101, 'DEMV0000000000001', 1, '2026-11-01', 149000, 'Brake pad replacement.', NULL);
ROLLBACK;