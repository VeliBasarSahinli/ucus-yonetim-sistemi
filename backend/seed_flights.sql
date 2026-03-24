-- Seed Data for Flight Graph (Last 7 Days)

-- Day -6 (5 flights)
INSERT INTO dbfs.flights (flight_number, origin_airport, destination_airport, airline_code, aircraft_type, flight_date, flight_type, departure_time, arrival_time, status, is_active, created_at, updated_at) VALUES 
('TK101', 'IST', 'LHR', 'TK', 'B777', DATE_SUB(CURDATE(), INTERVAL 6 DAY), 'J', NOW(), NOW(), 'COMPLETED', 1, NOW(), NOW()),
('TK102', 'IST', 'JFK', 'TK', 'B787', DATE_SUB(CURDATE(), INTERVAL 6 DAY), 'J', NOW(), NOW(), 'COMPLETED', 1, NOW(), NOW()),
('LH201', 'FRA', 'MUC', 'LH', 'A320', DATE_SUB(CURDATE(), INTERVAL 6 DAY), 'J', NOW(), NOW(), 'COMPLETED', 1, NOW(), NOW()),
('BA301', 'LHR', 'CDG', 'BA', 'A319', DATE_SUB(CURDATE(), INTERVAL 6 DAY), 'J', NOW(), NOW(), 'COMPLETED', 1, NOW(), NOW()),
('AF401', 'CDG', 'AMS', 'AF', 'B737', DATE_SUB(CURDATE(), INTERVAL 6 DAY), 'J', NOW(), NOW(), 'COMPLETED', 1, NOW(), NOW());

-- Day -5 (8 flights)
INSERT INTO dbfs.flights (flight_number, origin_airport, destination_airport, airline_code, aircraft_type, flight_date, flight_type, departure_time, arrival_time, status, is_active, created_at, updated_at) VALUES 
('TK103', 'IST', 'DXB', 'TK', 'A330', DATE_SUB(CURDATE(), INTERVAL 5 DAY), 'J', NOW(), NOW(), 'COMPLETED', 1, NOW(), NOW()),
('TK104', 'SAW', 'STN', 'TK', 'B737', DATE_SUB(CURDATE(), INTERVAL 5 DAY), 'J', NOW(), NOW(), 'COMPLETED', 1, NOW(), NOW()),
('LH202', 'MUC', 'HAM', 'LH', 'A321', DATE_SUB(CURDATE(), INTERVAL 5 DAY), 'J', NOW(), NOW(), 'COMPLETED', 1, NOW(), NOW()),
('BA302', 'LHR', 'MAD', 'BA', 'A320', DATE_SUB(CURDATE(), INTERVAL 5 DAY), 'J', NOW(), NOW(), 'COMPLETED', 1, NOW(), NOW()),
('AF402', 'CDG', 'NCE', 'AF', 'A318', DATE_SUB(CURDATE(), INTERVAL 5 DAY), 'J', NOW(), NOW(), 'COMPLETED', 1, NOW(), NOW()),
('DL101', 'JFK', 'LAX', 'DL', 'B767', DATE_SUB(CURDATE(), INTERVAL 5 DAY), 'J', NOW(), NOW(), 'COMPLETED', 1, NOW(), NOW()),
('AA201', 'ORD', 'MIA', 'AA', 'B737', DATE_SUB(CURDATE(), INTERVAL 5 DAY), 'J', NOW(), NOW(), 'COMPLETED', 1, NOW(), NOW()),
('UA301', 'SFO', 'DEN', 'UA', 'B757', DATE_SUB(CURDATE(), INTERVAL 5 DAY), 'J', NOW(), NOW(), 'COMPLETED', 1, NOW(), NOW());

-- Day -4 (3 flights)
INSERT INTO dbfs.flights (flight_number, origin_airport, destination_airport, airline_code, aircraft_type, flight_date, flight_type, departure_time, arrival_time, status, is_active, created_at, updated_at) VALUES 
('TK105', 'ADB', 'ESB', 'TK', 'B737', DATE_SUB(CURDATE(), INTERVAL 4 DAY), 'J', NOW(), NOW(), 'COMPLETED', 1, NOW(), NOW()),
('TK106', 'ESB', 'IST', 'TK', 'A321', DATE_SUB(CURDATE(), INTERVAL 4 DAY), 'J', NOW(), NOW(), 'COMPLETED', 1, NOW(), NOW()),
('LH203', 'FRA', 'BER', 'LH', 'A320', DATE_SUB(CURDATE(), INTERVAL 4 DAY), 'J', NOW(), NOW(), 'COMPLETED', 1, NOW(), NOW());

-- Day -3 (12 flights)
INSERT INTO dbfs.flights (flight_number, origin_airport, destination_airport, airline_code, aircraft_type, flight_date, flight_type, departure_time, arrival_time, status, is_active, created_at, updated_at) VALUES 
('TK107', 'IST', 'BOS', 'TK', 'A330', DATE_SUB(CURDATE(), INTERVAL 3 DAY), 'J', NOW(), NOW(), 'COMPLETED', 1, NOW(), NOW()),
('TK108', 'IST', 'MIA', 'TK', 'B777', DATE_SUB(CURDATE(), INTERVAL 3 DAY), 'J', NOW(), NOW(), 'COMPLETED', 1, NOW(), NOW()),
('LH204', 'FRA', 'CDG', 'LH', 'A320', DATE_SUB(CURDATE(), INTERVAL 3 DAY), 'J', NOW(), NOW(), 'COMPLETED', 1, NOW(), NOW()),
('BA303', 'LHR', 'JFK', 'BA', 'B777', DATE_SUB(CURDATE(), INTERVAL 3 DAY), 'J', NOW(), NOW(), 'COMPLETED', 1, NOW(), NOW()),
('AF403', 'CDG', 'LHR', 'AF', 'A320', DATE_SUB(CURDATE(), INTERVAL 3 DAY), 'J', NOW(), NOW(), 'COMPLETED', 1, NOW(), NOW()),
('DL102', 'JFK', 'LHR', 'DL', 'B767', DATE_SUB(CURDATE(), INTERVAL 3 DAY), 'J', NOW(), NOW(), 'COMPLETED', 1, NOW(), NOW()),
('AA202', 'ORD', 'LHR', 'AA', 'B787', DATE_SUB(CURDATE(), INTERVAL 3 DAY), 'J', NOW(), NOW(), 'COMPLETED', 1, NOW(), NOW()),
('UA302', 'SFO', 'NRT', 'UA', 'B777', DATE_SUB(CURDATE(), INTERVAL 3 DAY), 'J', NOW(), NOW(), 'COMPLETED', 1, NOW(), NOW()),
('EK101', 'DXB', 'JFK', 'EK', 'A380', DATE_SUB(CURDATE(), INTERVAL 3 DAY), 'J', NOW(), NOW(), 'COMPLETED', 1, NOW(), NOW()),
('QR101', 'DOH', 'LHR', 'QR', 'B787', DATE_SUB(CURDATE(), INTERVAL 3 DAY), 'J', NOW(), NOW(), 'COMPLETED', 1, NOW(), NOW()),
('SQ101', 'SIN', 'LHR', 'SQ', 'A380', DATE_SUB(CURDATE(), INTERVAL 3 DAY), 'J', NOW(), NOW(), 'COMPLETED', 1, NOW(), NOW()),
('QF101', 'SYD', 'LHR', 'QF', 'B787', DATE_SUB(CURDATE(), INTERVAL 3 DAY), 'J', NOW(), NOW(), 'COMPLETED', 1, NOW(), NOW());

-- Day -2 (7 flights)
INSERT INTO dbfs.flights (flight_number, origin_airport, destination_airport, airline_code, aircraft_type, flight_date, flight_type, departure_time, arrival_time, status, is_active, created_at, updated_at) VALUES 
('TK109', 'IST', 'IAD', 'TK', 'B787', DATE_SUB(CURDATE(), INTERVAL 2 DAY), 'J', NOW(), NOW(), 'COMPLETED', 1, NOW(), NOW()),
('TK110', 'IST', 'LAX', 'TK', 'B777', DATE_SUB(CURDATE(), INTERVAL 2 DAY), 'J', NOW(), NOW(), 'COMPLETED', 1, NOW(), NOW()),
('LH205', 'FRA', 'JFK', 'LH', 'B747', DATE_SUB(CURDATE(), INTERVAL 2 DAY), 'J', NOW(), NOW(), 'COMPLETED', 1, NOW(), NOW()),
('BA304', 'LHR', 'LAX', 'BA', 'A380', DATE_SUB(CURDATE(), INTERVAL 2 DAY), 'J', NOW(), NOW(), 'COMPLETED', 1, NOW(), NOW()),
('AF404', 'CDG', 'JFK', 'AF', 'B777', DATE_SUB(CURDATE(), INTERVAL 2 DAY), 'J', NOW(), NOW(), 'COMPLETED', 1, NOW(), NOW()),
('DL103', 'ATL', 'CDG', 'DL', 'A330', DATE_SUB(CURDATE(), INTERVAL 2 DAY), 'J', NOW(), NOW(), 'COMPLETED', 1, NOW(), NOW()),
('AA203', 'DFW', 'LHR', 'AA', 'B777', DATE_SUB(CURDATE(), INTERVAL 2 DAY), 'J', NOW(), NOW(), 'COMPLETED', 1, NOW(), NOW());

-- Day -1 (15 flights)
INSERT INTO dbfs.flights (flight_number, origin_airport, destination_airport, airline_code, aircraft_type, flight_date, flight_type, departure_time, arrival_time, status, is_active, created_at, updated_at) VALUES 
('TK111', 'IST', 'SFO', 'TK', 'B787', DATE_SUB(CURDATE(), INTERVAL 1 DAY), 'J', NOW(), NOW(), 'COMPLETED', 1, NOW(), NOW()),
('TK112', 'IST', 'ORD', 'TK', 'B777', DATE_SUB(CURDATE(), INTERVAL 1 DAY), 'J', NOW(), NOW(), 'COMPLETED', 1, NOW(), NOW()),
('LH206', 'MUC', 'SFO', 'LH', 'A350', DATE_SUB(CURDATE(), INTERVAL 1 DAY), 'J', NOW(), NOW(), 'COMPLETED', 1, NOW(), NOW()),
('BA305', 'LHR', 'SFO', 'BA', 'A380', DATE_SUB(CURDATE(), INTERVAL 1 DAY), 'J', NOW(), NOW(), 'COMPLETED', 1, NOW(), NOW()),
('AF405', 'CDG', 'LAX', 'AF', 'B777', DATE_SUB(CURDATE(), INTERVAL 1 DAY), 'J', NOW(), NOW(), 'COMPLETED', 1, NOW(), NOW()),
('DL104', 'DTW', 'AMS', 'DL', 'A330', DATE_SUB(CURDATE(), INTERVAL 1 DAY), 'J', NOW(), NOW(), 'COMPLETED', 1, NOW(), NOW()),
('AA204', 'MIA', 'LHR', 'AA', 'B777', DATE_SUB(CURDATE(), INTERVAL 1 DAY), 'J', NOW(), NOW(), 'COMPLETED', 1, NOW(), NOW()),
('UA303', 'EWR', 'LHR', 'UA', 'B767', DATE_SUB(CURDATE(), INTERVAL 1 DAY), 'J', NOW(), NOW(), 'COMPLETED', 1, NOW(), NOW()),
('EK102', 'JFK', 'DXB', 'EK', 'A380', DATE_SUB(CURDATE(), INTERVAL 1 DAY), 'J', NOW(), NOW(), 'COMPLETED', 1, NOW(), NOW()),
('QR102', 'LHR', 'DOH', 'QR', 'B787', DATE_SUB(CURDATE(), INTERVAL 1 DAY), 'J', NOW(), NOW(), 'COMPLETED', 1, NOW(), NOW()),
('SQ102', 'LHR', 'SIN', 'SQ', 'A380', DATE_SUB(CURDATE(), INTERVAL 1 DAY), 'J', NOW(), NOW(), 'COMPLETED', 1, NOW(), NOW()),
('QF102', 'LHR', 'SYD', 'QF', 'B787', DATE_SUB(CURDATE(), INTERVAL 1 DAY), 'J', NOW(), NOW(), 'COMPLETED', 1, NOW(), NOW()),
('CX101', 'HKG', 'LHR', 'CX', 'A350', DATE_SUB(CURDATE(), INTERVAL 1 DAY), 'J', NOW(), NOW(), 'COMPLETED', 1, NOW(), NOW()),
('NH101', 'HND', 'LHR', 'NH', 'B777', DATE_SUB(CURDATE(), INTERVAL 1 DAY), 'J', NOW(), NOW(), 'COMPLETED', 1, NOW(), NOW()),
('JAL101', 'HND', 'LHR', 'JL', 'B787', DATE_SUB(CURDATE(), INTERVAL 1 DAY), 'J', NOW(), NOW(), 'COMPLETED', 1, NOW(), NOW());

-- Day 0 (Today - 10 flights)
INSERT INTO dbfs.flights (flight_number, origin_airport, destination_airport, airline_code, aircraft_type, flight_date, flight_type, departure_time, arrival_time, status, is_active, created_at, updated_at) VALUES 
('TK113', 'IST', 'ATL', 'TK', 'B787', CURDATE(), 'J', NOW(), NOW(), 'SCHEDULED', 1, NOW(), NOW()),
('TK114', 'IST', 'IAH', 'TK', 'B777', CURDATE(), 'J', NOW(), NOW(), 'SCHEDULED', 1, NOW(), NOW()),
('LH207', 'FRA', 'LAX', 'LH', 'B747', CURDATE(), 'J', NOW(), NOW(), 'SCHEDULED', 1, NOW(), NOW()),
('BA306', 'LHR', 'MIA', 'BA', 'A380', CURDATE(), 'J', NOW(), NOW(), 'SCHEDULED', 1, NOW(), NOW()),
('AF406', 'CDG', 'MIA', 'AF', 'B777', CURDATE(), 'J', NOW(), NOW(), 'SCHEDULED', 1, NOW(), NOW()),
('DL105', 'SEA', 'AMS', 'DL', 'A330', CURDATE(), 'J', NOW(), NOW(), 'SCHEDULED', 1, NOW(), NOW()),
('AA205', 'PHL', 'LHR', 'AA', 'A330', CURDATE(), 'J', NOW(), NOW(), 'SCHEDULED', 1, NOW(), NOW()),
('UA304', 'IAH', 'LHR', 'UA', 'B777', CURDATE(), 'J', NOW(), NOW(), 'SCHEDULED', 1, NOW(), NOW()),
('EK103', 'DXB', 'LAX', 'EK', 'A380', CURDATE(), 'J', NOW(), NOW(), 'SCHEDULED', 1, NOW(), NOW()),
('QR103', 'DOH', 'JFK', 'QR', 'A350', CURDATE(), 'J', NOW(), NOW(), 'SCHEDULED', 1, NOW(), NOW());
