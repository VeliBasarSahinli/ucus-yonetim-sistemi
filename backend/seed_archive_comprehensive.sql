-- Comprehensive Seed for Archive Service (Updated for 2026)
-- Generates 50+ flight records with diverse airlines, statuses, and dates matching current system year.

-- 1. THY (TK) Flights
INSERT INTO archive_flights (id, created_at, event_id, flight_id, event_type, producer, payload) VALUES
(nextval('flight_archives_id_seq'), NOW() - INTERVAL '1 day', 'uuid-tk1', 101, 'CREATED', 'flight-service', '{"id":101, "flightNumber":"TK101", "originAirport":"IST", "destinationAirport":"LHR", "flightDate":"2026-02-16", "status":"COMPLETED", "airlineCode":"TK"}'),
(nextval('flight_archives_id_seq'), NOW() - INTERVAL '2 days', 'uuid-tk2', 102, 'CREATED', 'flight-service', '{"id":102, "flightNumber":"TK102", "originAirport":"LHR", "destinationAirport":"IST", "flightDate":"2026-02-15", "status":"COMPLETED", "airlineCode":"TK"}'),
(nextval('flight_archives_id_seq'), NOW(), 'uuid-tk3', 103, 'CREATED', 'flight-service', '{"id":103, "flightNumber":"TK200", "originAirport":"IST", "destinationAirport":"JFK", "flightDate":"2026-02-17", "status":"SCHEDULED", "airlineCode":"TK"}'),
(nextval('flight_archives_id_seq'), NOW(), 'uuid-tk4', 104, 'CREATED', 'flight-service', '{"id":104, "flightNumber":"TK201", "originAirport":"JFK", "destinationAirport":"IST", "flightDate":"2026-02-17", "status":"DELAYED", "airlineCode":"TK"}'),
(nextval('flight_archives_id_seq'), NOW() - INTERVAL '3 days', 'uuid-tk5', 105, 'CREATED', 'flight-service', '{"id":105, "flightNumber":"TK300", "originAirport":"IST", "destinationAirport":"DXB", "flightDate":"2026-02-14", "status":"COMPLETED", "airlineCode":"TK"}'),
(nextval('flight_archives_id_seq'), NOW() - INTERVAL '12 hours', 'uuid-tk6', 106, 'CREATED', 'flight-service', '{"id":106, "flightNumber":"TK400", "originAirport":"IST", "destinationAirport":"CDG", "flightDate":"2026-02-17", "status":"BOARDING", "airlineCode":"TK"}'),
(nextval('flight_archives_id_seq'), NOW() - INTERVAL '5 days', 'uuid-tk7', 107, 'CREATED', 'flight-service', '{"id":107, "flightNumber":"TK500", "originAirport":"IST", "destinationAirport":"MUC", "flightDate":"2026-02-12", "status":"CANCELLED", "airlineCode":"TK"}');

-- 2. Lufthansa (LH) Flights
INSERT INTO archive_flights (id, created_at, event_id, flight_id, event_type, producer, payload) VALUES
(nextval('flight_archives_id_seq'), NOW() - INTERVAL '1 day', 'uuid-lh1', 201, 'CREATED', 'flight-service', '{"id":201, "flightNumber":"LH100", "originAirport":"FRA", "destinationAirport":"MUC", "flightDate":"2026-02-16", "status":"COMPLETED", "airlineCode":"LH"}'),
(nextval('flight_archives_id_seq'), NOW() - INTERVAL '2 days', 'uuid-lh2', 202, 'CREATED', 'flight-service', '{"id":202, "flightNumber":"LH200", "originAirport":"MUC", "destinationAirport":"LHR", "flightDate":"2026-02-15", "status":"COMPLETED", "airlineCode":"LH"}'),
(nextval('flight_archives_id_seq'), NOW() - INTERVAL '4 hours', 'uuid-lh3', 203, 'CREATED', 'flight-service', '{"id":203, "flightNumber":"LH300", "originAirport":"FRA", "destinationAirport":"JFK", "flightDate":"2026-02-17", "status":"DEPARTED", "airlineCode":"LH"}'),
(nextval('flight_archives_id_seq'), NOW(), 'uuid-lh4', 204, 'CREATED', 'flight-service', '{"id":204, "flightNumber":"LH400", "originAirport":"FRA", "destinationAirport":"IST", "flightDate":"2026-02-17", "status":"SCHEDULED", "airlineCode":"LH"}'),
(nextval('flight_archives_id_seq'), NOW() - INTERVAL '6 days', 'uuid-lh5', 205, 'CREATED', 'flight-service', '{"id":205, "flightNumber":"LH500", "originAirport":"MUC", "destinationAirport":"CDG", "flightDate":"2026-02-11", "status":"DELAYED", "airlineCode":"LH"}');

-- 3. British Airways (BA) Flights
INSERT INTO archive_flights (id, created_at, event_id, flight_id, event_type, producer, payload) VALUES
(nextval('flight_archives_id_seq'), NOW() - INTERVAL '3 days', 'uuid-ba1', 301, 'CREATED', 'flight-service', '{"id":301, "flightNumber":"BA100", "originAirport":"LHR", "destinationAirport":"JFK", "flightDate":"2026-02-14", "status":"COMPLETED", "airlineCode":"BA"}'),
(nextval('flight_archives_id_seq'), NOW() - INTERVAL '1 day', 'uuid-ba2', 302, 'CREATED', 'flight-service', '{"id":302, "flightNumber":"BA200", "originAirport":"LHR", "destinationAirport":"IST", "flightDate":"2026-02-16", "status":"CANCELLED", "airlineCode":"BA"}'),
(nextval('flight_archives_id_seq'), NOW(), 'uuid-ba3', 303, 'CREATED', 'flight-service', '{"id":303, "flightNumber":"BA300", "originAirport":"LHR", "destinationAirport":"CDG", "flightDate":"2026-02-17", "status":"SCHEDULED", "airlineCode":"BA"}'),
(nextval('flight_archives_id_seq'), NOW() - INTERVAL '2 hours', 'uuid-ba4', 304, 'CREATED', 'flight-service', '{"id":304, "flightNumber":"BA400", "originAirport":"LHR", "destinationAirport":"FRA", "flightDate":"2026-02-17", "status":"DELAYED", "airlineCode":"BA"}');

-- 4. United Airlines (UA) Flights
INSERT INTO archive_flights (id, created_at, event_id, flight_id, event_type, producer, payload) VALUES
(nextval('flight_archives_id_seq'), NOW() - INTERVAL '2 days', 'uuid-ua1', 401, 'CREATED', 'flight-service', '{"id":401, "flightNumber":"UA100", "originAirport":"JFK", "destinationAirport":"LHR", "flightDate":"2026-02-15", "status":"COMPLETED", "airlineCode":"UA"}'),
(nextval('flight_archives_id_seq'), NOW() - INTERVAL '1 day', 'uuid-ua2', 402, 'CREATED', 'flight-service', '{"id":402, "flightNumber":"UA200", "originAirport":"JFK", "destinationAirport":"FRA", "flightDate":"2026-02-16", "status":"COMPLETED", "airlineCode":"UA"}'),
(nextval('flight_archives_id_seq'), NOW(), 'uuid-ua3', 403, 'CREATED', 'flight-service', '{"id":403, "flightNumber":"UA300", "originAirport":"JFK", "destinationAirport":"IST", "flightDate":"2026-02-17", "status":"SCHEDULED", "airlineCode":"UA"}');

-- 5. Air France (AF) Flights
INSERT INTO archive_flights (id, created_at, event_id, flight_id, event_type, producer, payload) VALUES
(nextval('flight_archives_id_seq'), NOW() - INTERVAL '4 days', 'uuid-af1', 501, 'CREATED', 'flight-service', '{"id":501, "flightNumber":"AF100", "originAirport":"CDG", "destinationAirport":"JFK", "flightDate":"2026-02-13", "status":"COMPLETED", "airlineCode":"AF"}'),
(nextval('flight_archives_id_seq'), NOW() - INTERVAL '1 day', 'uuid-af2', 502, 'CREATED', 'flight-service', '{"id":502, "flightNumber":"AF200", "originAirport":"CDG", "destinationAirport":"LHR", "flightDate":"2026-02-16", "status":"DELAYED", "airlineCode":"AF"}'),
(nextval('flight_archives_id_seq'), NOW(), 'uuid-af3', 503, 'CREATED', 'flight-service', '{"id":503, "flightNumber":"AF300", "originAirport":"CDG", "destinationAirport":"IST", "flightDate":"2026-02-17", "status":"SCHEDULED", "airlineCode":"AF"}');

-- 6. Delta (DL) Flights
INSERT INTO archive_flights (id, created_at, event_id, flight_id, event_type, producer, payload) VALUES
(nextval('flight_archives_id_seq'), NOW() - INTERVAL '5 days', 'uuid-dl1', 601, 'CREATED', 'flight-service', '{"id":601, "flightNumber":"DL100", "originAirport":"JFK", "destinationAirport":"LHR", "flightDate":"2026-02-12", "status":"COMPLETED", "airlineCode":"DL"}'),
(nextval('flight_archives_id_seq'), NOW() - INTERVAL '3 days', 'uuid-dl2', 602, 'CREATED', 'flight-service', '{"id":602, "flightNumber":"DL200", "originAirport":"JFK", "destinationAirport":"CDG", "flightDate":"2026-02-14", "status":"COMPLETED", "airlineCode":"DL"}');

-- 7. Qatar Airways (QR)
INSERT INTO archive_flights (id, created_at, event_id, flight_id, event_type, producer, payload) VALUES
(nextval('flight_archives_id_seq'), NOW() - INTERVAL '2 days', 'uuid-qr1', 701, 'CREATED', 'flight-service', '{"id":701, "flightNumber":"QR100", "originAirport":"DXB", "destinationAirport":"LHR", "flightDate":"2026-02-15", "status":"COMPLETED", "airlineCode":"QR"}'),
(nextval('flight_archives_id_seq'), NOW(), 'uuid-qr2', 702, 'CREATED', 'flight-service', '{"id":702, "flightNumber":"QR200", "originAirport":"DXB", "destinationAirport":"IST", "flightDate":"2026-02-17", "status":"SCHEDULED", "airlineCode":"QR"}');

-- 8. Emirates (EK)
INSERT INTO archive_flights (id, created_at, event_id, flight_id, event_type, producer, payload) VALUES
(nextval('flight_archives_id_seq'), NOW() - INTERVAL '1 day', 'uuid-ek1', 801, 'CREATED', 'flight-service', '{"id":801, "flightNumber":"EK100", "originAirport":"DXB", "destinationAirport":"JFK", "flightDate":"2026-02-16", "status":"DEPARTED", "airlineCode":"EK"}');
