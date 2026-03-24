-- Seed Admin User
-- Password is 'password' (BCrypt hash)
INSERT IGNORE INTO users (username, email, password, role) VALUES 
('admin', 'admin@uys.com', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'ROLE_ADMIN');

INSERT IGNORE INTO users (username, email, password, role) VALUES 
('manager', 'manager@uys.com', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'ROLE_OPERATOR');

INSERT IGNORE INTO users (username, email, password, role) VALUES 
('user', 'user@uys.com', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', 'ROLE_VIEWER');
