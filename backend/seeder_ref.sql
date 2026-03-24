-- ==========================================
-- PHASE 1: REFERENCE DATA (dbrm)
-- ==========================================

USE dbrm;

-- 1. Airlines (Table: airlines)
-- Schema: id, created_at, is_active, updated_at, iata, icao, name
-- Mapping: code -> iata, code -> icao. Country removed as it's not in schema.
INSERT IGNORE INTO airlines (iata, icao, name, is_active, created_at, updated_at) VALUES
('TK', 'THY', 'Turkish Airlines', 1, NOW(), NOW()),
('LH', 'DLH', 'Lufthansa', 1, NOW(), NOW()),
('BA', 'BAW', 'British Airways', 1, NOW(), NOW()),
('AF', 'AFR', 'Air France', 1, NOW(), NOW()),
('DL', 'DAL', 'Delta Air Lines', 1, NOW(), NOW()),
('AA', 'AAL', 'American Airlines', 1, NOW(), NOW()),
('UA', 'UAL', 'United Airlines', 1, NOW(), NOW()),
('EK', 'UAE', 'Emirates', 1, NOW(), NOW()),
('QR', 'QTR', 'Qatar Airways', 1, NOW(), NOW()),
('SQ', 'SIA', 'Singapore Airlines', 1, NOW(), NOW()),
('QF', 'QFA', 'Qantas', 1, NOW(), NOW()),
('CX', 'CPA', 'Cathay Pacific', 1, NOW(), NOW()),
('NH', 'ANA', 'All Nippon Airways', 1, NOW(), NOW()),
('JL', 'JAL', 'Japan Airlines', 1, NOW(), NOW());

-- 2. Aircraft Types (Table: aircrafts - NOT aircraft_types)
-- Schema: id, created_at, is_active, updated_at, type_code, model, manufacturer, seats
INSERT IGNORE INTO aircrafts (type_code, model, manufacturer, seats, is_active, created_at, updated_at) VALUES 
('B777', 'Boeing 777', 'Boeing', 350, 1, NOW(), NOW()),
('B787', 'Boeing 787 Dreamliner', 'Boeing', 250, 1, NOW(), NOW()),
('A320', 'Airbus A320', 'Airbus', 150, 1, NOW(), NOW()),
('A321', 'Airbus A321', 'Airbus', 180, 1, NOW(), NOW()),
('A330', 'Airbus A330', 'Airbus', 280, 1, NOW(), NOW()),
('A350', 'Airbus A350', 'Airbus', 300, 1, NOW(), NOW()),
('A380', 'Airbus A380', 'Airbus', 500, 1, NOW(), NOW()),
('B737', 'Boeing 737', 'Boeing', 160, 1, NOW(), NOW()),
('B747', 'Boeing 747', 'Boeing', 400, 1, NOW(), NOW()),
('B757', 'Boeing 757', 'Boeing', 200, 1, NOW(), NOW()),
('B767', 'Boeing 767', 'Boeing', 220, 1, NOW(), NOW());

-- 3. Stations (Airports) (Table: stations)
-- Schema: id, created_at, is_active, updated_at, city, country, iata, icao, name
-- Mapping: code -> iata, code -> icao. 
INSERT IGNORE INTO stations (iata, icao, name, city, country, is_active, created_at, updated_at) VALUES
('IST', 'LTFM', 'Istanbul Airport', 'Istanbul', 'Turkey', 1, NOW(), NOW()),
('SAW', 'LTFJ', 'Sabiha Gokcen Airport', 'Istanbul', 'Turkey', 1, NOW(), NOW()),
('ESB', 'LTAC', 'Esenboga Airport', 'Ankara', 'Turkey', 1, NOW(), NOW()),
('ADB', 'LTBJ', 'Adnan Menderes Airport', 'Izmir', 'Turkey', 1, NOW(), NOW()),
('LHR', 'EGLL', 'Heathrow Airport', 'London', 'United Kingdom', 1, NOW(), NOW()),
('JFK', 'KJFK', 'John F. Kennedy International Airport', 'New York', 'USA', 1, NOW(), NOW()),
('FRA', 'EDDF', 'Frankfurt Airport', 'Frankfurt', 'Germany', 1, NOW(), NOW()),
('MUC', 'EDDM', 'Munich Airport', 'Munich', 'Germany', 1, NOW(), NOW()),
('CDG', 'LFPG', 'Charles de Gaulle Airport', 'Paris', 'France', 1, NOW(), NOW()),
('AMS', 'EHAM', 'Schiphol Airport', 'Amsterdam', 'Netherlands', 1, NOW(), NOW()),
('DXB', 'OMDB', 'Dubai International Airport', 'Dubai', 'UAE', 1, NOW(), NOW()),
('LAX', 'KLAX', 'Los Angeles International Airport', 'Los Angeles', 'USA', 1, NOW(), NOW()),
('HND', 'RJTT', 'Haneda Airport', 'Tokyo', 'Japan', 1, NOW(), NOW()),
('SIN', 'WSSS', 'Changi Airport', 'Singapore', 'Singapore', 1, NOW(), NOW());
