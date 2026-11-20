-- Part A: Drop existing tables
-- Might delete this, I dont think resetting the tables everytime we run is necessary?

DROP TABLE IF EXISTS flags;
DROP TABLE IF EXISTS saves;
DROP TABLE IF EXISTS service_record;
DROP TABLE IF EXISTS vehicle_history_report;
DROP TABLE IF EXISTS listing;
DROP TABLE IF EXISTS vehicle;
DROP TABLE IF EXISTS users;

-- Part B: Create tables

CREATE TABLE users (
    user_id INTEGER,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    email VARCHAR(250) NOT NULL UNIQUE,
    phone VARCHAR(20),
    PRIMARY KEY (user_id)
);

CREATE TABLE vehicle (
    vin CHAR(17),
    make VARCHAR(50) NOT NULL,
    model VARCHAR(80) NOT NULL,
    year NUMERIC(4,0) NOT NULL,
    color VARCHAR(30) NOT NULL,
    engine VARCHAR(50) NOT NULL,
    title_status VARCHAR(20),
    frame_damage BOOLEAN,
    PRIMARY KEY (vin)
);

CREATE TABLE listing (
    listing_id INTEGER,
    seller_id INTEGER NOT NULL,
    vin CHAR(17) NOT NULL,
    asking_price NUMERIC(10,2) NOT NULL CHECK (asking_price > 0),
    mileage INTEGER NOT NULL CHECK (mileage >= 0),
    description TEXT,
    date_posted DATE,
    status VARCHAR(10) NOT NULL,
    PRIMARY KEY (listing_id),
    FOREIGN KEY (seller_id) REFERENCES users(user_id),
    FOREIGN KEY (vin) REFERENCES vehicle(vin)
);

CREATE TABLE vehicle_history_report (
    report_id INTEGER,
    vin CHAR(17) NOT NULL,
    uploaded_by INTEGER NOT NULL,
    provider VARCHAR(50) NOT NULL,
    report_date DATE NOT NULL,
    document VARCHAR(250) NOT NULL,
    document_pdf BYTEA,
    accident_reported BOOLEAN,
    one_owner BOOLEAN,
    personal_use_only BOOLEAN,
    PRIMARY KEY (report_id),
    UNIQUE (vin),
    FOREIGN KEY (vin) REFERENCES vehicle(vin),
    FOREIGN KEY (uploaded_by) REFERENCES users(user_id)
);

CREATE TABLE service_record (
    record_id INTEGER,
    vin CHAR(17) NOT NULL,
    added_by INTEGER NOT NULL,
    service_date DATE NOT NULL,
    mileage_at_service INTEGER NOT NULL CHECK (mileage_at_service >= 0),
    service_description TEXT NOT NULL,
    document VARCHAR(255),
    PRIMARY KEY (record_id),
    FOREIGN KEY (vin) REFERENCES vehicle(vin),
    FOREIGN KEY (added_by) REFERENCES users(user_id)
);

CREATE TABLE saves (
    user_id INTEGER,
    listing_id INTEGER,
    date_saved DATE NOT NULL,
    PRIMARY KEY (user_id, listing_id),
    FOREIGN KEY (user_id) REFERENCES users(user_id),
    FOREIGN KEY (listing_id) REFERENCES listing(listing_id)
);

CREATE TABLE flags (
    user_id INTEGER,
    listing_id INTEGER,
    reason VARCHAR(255) NOT NULL,
    date_flagged DATE NOT NULL,
    review_status VARCHAR(10) NOT NULL,
    PRIMARY KEY (user_id, listing_id),
    FOREIGN KEY (user_id) REFERENCES users(user_id),
    FOREIGN KEY (listing_id) REFERENCES listing(listing_id)
);

-- Part C: Load data

COPY users(user_id, first_name, last_name, email, phone)
FROM '/home/csmajs/cgarc418/VeriAuto/data/users.csv'
WITH (FORMAT csv, DELIMITER ',', HEADER true);

COPY vehicle(vin, make, model, year, color, engine, title_status, frame_damage)
FROM '/home/csmajs/cgarc418/VeriAuto/data/vehicle.csv'
WITH (FORMAT csv, DELIMITER ',', HEADER true);

COPY vehicle_history_report(report_id, vin, uploaded_by, provider, report_date, document, accident_reported, one_owner, personal_use_only)
FROM '/home/csmajs/cgarc418/VeriAuto/data/vehicle_history_report.csv'
WITH (FORMAT csv, DELIMITER ',', HEADER true);

COPY service_record(record_id, vin, added_by, service_date, mileage_at_service, service_description, document)
FROM '/home/csmajs/cgarc418/VeriAuto/data/service_record.csv'
WITH (FORMAT csv, DELIMITER ',', HEADER true);

COPY listing(listing_id, seller_id, vin, asking_price, mileage, description, date_posted, status)
FROM '/home/csmajs/cgarc418/VeriAuto/data/listing.csv'
WITH (FORMAT csv, DELIMITER ',', HEADER true);

COPY saves(user_id, listing_id, date_saved)
FROM '/home/csmajs/cgarc418/VeriAuto/data/saves.csv'
WITH (FORMAT csv, DELIMITER ',', HEADER true);

COPY flags(user_id, listing_id, reason, date_flagged, review_status)
FROM '/home/csmajs/cgarc418/VeriAuto/data/flags.csv'
WITH (FORMAT csv, DELIMITER ',', HEADER true);
