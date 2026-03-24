-- ==========================================
-- PHASE 2: FLIGHTS (dbfs) - Linked to References
-- ==========================================

USE dbfs;

-- Day -6 (5 flights)
INSERT INTO flights (flight_number, origin_airport, destination_airport, airline_code, aircraft_type, flight_date, flight_type, departure_time, arrival_time, status, is_active, created_at, updated_at) VALUES 
('TK101', 'IST', 'LHR', 'TK', 'B777', DATE_SUB(CURDATE(), INTERVAL 6 DAY), 'J', NOW(), NOW(), 'COMPLETED', 1, NOW(), NOW()),
('TK102', 'IST', 'JFK', 'TK', 'B787', DATE_SUB(CURDATE(), INTERVAL 6 DAY), 'J', NOW(), NOW(), 'COMPLETED', 1, NOW(), NOW()),
('LH201', 'FRA', 'MUC', 'LH', 'A320', DATE_SUB(CURDATE(), INTERVAL 6 DAY), 'J', NOW(), NOW(), 'COMPLETED', 1, NOW(), NOW()),
('BA301', 'LHR', 'CDG', 'BA', 'A330', DATE_SUB(CURDATE(), INTERVAL 6 DAY), 'J', NOW(), NOW(), 'COMPLETED', 1, NOW(), NOW()),
('AF401', 'CDG', 'AMS', 'AF', 'B737', DATE_SUB(CURDATE(), INTERVAL 6 DAY), 'J', NOW(), NOW(), 'COMPLETED', 1, NOW(), NOW());

-- Day -5 (8 flights)
INSERT INTO flights (flight_number, origin_airport, destination_airport, airline_code, aircraft_type, flight_date, flight_type, departure_time, arrival_time, status, is_active, created_at, updated_at) VALUES 
('TK103', 'IST', 'DXB', 'TK', 'A330', DATE_SUB(CURDATE(), INTERVAL 5 DAY), 'J', NOW(), NOW(), 'COMPLETED', 1, NOW(), NOW()),
('TK104', 'SAW', 'LHR', 'TK', 'B737', DATE_SUB(CURDATE(), INTERVAL 5 DAY), 'J', NOW(), NOW(), 'COMPLETED', 1, NOW(), NOW()),
('LH202', 'MUC', 'FRA', 'LH', 'A321', DATE_SUB(CURDATE(), INTERVAL 5 DAY), 'J', NOW(), NOW(), 'COMPLETED', 1, NOW(), NOW()),
('BA302', 'LHR', 'JFK', 'BA', 'A320', DATE_SUB(CURDATE(), INTERVAL 5 DAY), 'J', NOW(), NOW(), 'COMPLETED', 1, NOW(), NOW()),
('AF402', 'CDG', 'LHR', 'AF', 'A320', DATE_SUB(CURDATE(), INTERVAL 5 DAY), 'J', NOW(), NOW(), 'COMPLETED', 1, NOW(), NOW()),
('DL101', 'JFK', 'LAX', 'DL', 'B767', DATE_SUB(CURDATE(), INTERVAL 5 DAY), 'J', NOW(), NOW(), 'COMPLETED', 1, NOW(), NOW()),
('AA201', 'LAX', 'JFK', 'AA', 'B737', DATE_SUB(CURDATE(), INTERVAL 5 DAY), 'J', NOW(), NOW(), 'COMPLETED', 1, NOW(), NOW()),
('UA301', 'LAX', 'HND', 'UA', 'B757', DATE_SUB(CURDATE(), INTERVAL 5 DAY), 'J', NOW(), NOW(), 'COMPLETED', 1, NOW(), NOW());
