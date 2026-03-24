-- Seeding Archive Protocol
-- This script manually inserts 'CREATED' events for the flights seeded in FlightService (MySQL)
-- into the FlightArchiveService (PostgreSQL) so that reports and dashboards have data.

INSERT INTO archive_flights (id, created_at, event_id, flight_id, event_type, producer, payload) VALUES
(nextval('flight_archives_id_seq'), NOW() - INTERVAL '6 days', 'uuid-1', 1, 'CREATED', 'flight-service', '{"id":1, "flightNumber":"TK101", "originAirport":"IST", "destinationAirport":"LHR", "flightDate":"2024-02-10", "status":"COMPLETED", "airlineCode":"THY"}'),
(nextval('flight_archives_id_seq'), NOW() - INTERVAL '6 days 2 hours', 'uuid-2', 2, 'CREATED', 'flight-service', '{"id":2, "flightNumber":"TK102", "originAirport":"LHR", "destinationAirport":"IST", "flightDate":"2024-02-10", "status":"COMPLETED", "airlineCode":"THY"}'),
(nextval('flight_archives_id_seq'), NOW() - INTERVAL '5 days', 'uuid-3', 3, 'CREATED', 'flight-service', '{"id":3, "flightNumber":"LH200", "originAirport":"FRA", "destinationAirport":"JFK", "flightDate":"2024-02-11", "status":"DELAYED", "airlineCode":"LH"}'),
(nextval('flight_archives_id_seq'), NOW() - INTERVAL '5 days', 'uuid-4', 4, 'CREATED', 'flight-service', '{"id":4, "flightNumber":"BA150", "originAirport":"LHR", "destinationAirport":"CDG", "flightDate":"2024-02-11", "status":"CANCELLED", "airlineCode":"BA"}'),
(nextval('flight_archives_id_seq'), NOW() - INTERVAL '4 days', 'uuid-5', 5, 'CREATED', 'flight-service', '{"id":5, "flightNumber":"TK202", "originAirport":"IST", "destinationAirport":"JFK", "flightDate":"2024-02-12", "status":"COMPLETED", "airlineCode":"THY"}'),
(nextval('flight_archives_id_seq'), NOW() - INTERVAL '3 days', 'uuid-6', 6, 'CREATED', 'flight-service', '{"id":6, "flightNumber":"LH205", "originAirport":"MUC", "destinationAirport":"LHR", "flightDate":"2024-02-13", "status":"COMPLETED", "airlineCode":"LH"}'),
(nextval('flight_archives_id_seq'), NOW() - INTERVAL '2 days', 'uuid-7', 7, 'CREATED', 'flight-service', '{"id":7, "flightNumber":"TK101", "originAirport":"IST", "destinationAirport":"LHR", "flightDate":"2024-02-14", "status":"COMPLETED", "airlineCode":"THY"}'),
(nextval('flight_archives_id_seq'), NOW() - INTERVAL '2 days', 'uuid-8', 8, 'CREATED', 'flight-service', '{"id":8, "flightNumber":"BA120", "originAirport":"LHR", "destinationAirport":"IST", "flightDate":"2024-02-14", "status":"DELAYED", "airlineCode":"BA"}'),
(nextval('flight_archives_id_seq'), NOW() - INTERVAL '1 day', 'uuid-9', 9, 'CREATED', 'flight-service', '{"id":9, "flightNumber":"LH300", "originAirport":"FRA", "destinationAirport":"DXB", "flightDate":"2024-02-15", "status":"SCHEDULED", "airlineCode":"LH"}'),
(nextval('flight_archives_id_seq'), NOW(), 'uuid-10', 10, 'CREATED', 'flight-service', '{"id":10, "flightNumber":"TK900", "originAirport":"IST", "destinationAirport":"AMS", "flightDate":"2024-02-16", "status":"SCHEDULED", "airlineCode":"THY"}'),
(nextval('flight_archives_id_seq'), NOW(), 'uuid-11', 11, 'CREATED', 'flight-service', '{"id":11, "flightNumber":"BA500", "originAirport":"LHR", "destinationAirport":"JFK", "flightDate":"2024-02-16", "status":"SCHEDULED", "airlineCode":"BA"}');
