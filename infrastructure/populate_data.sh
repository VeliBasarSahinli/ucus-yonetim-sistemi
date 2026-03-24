#!/bin/bash

GREEN='\033[0;32m'
NC='\033[0m'

RM_URL="http://localhost:8083/api"
FS_URL="http://localhost:8082/api"

echo -e "${GREEN}### UYS Test Verisi Yükleme Scripti ###${NC}"

# 1. Reference Data (Reference Manager)
echo -e "\n${GREEN}[1/5] Havayolları (Airlines) Yükleniyor...${NC}"
curl -s -X POST $RM_URL/airlines -H "Content-Type: application/json" -H "X-Role: ROLE_ADMIN" -d '{"iata":"TK","icao":"THY","name":"Turkish Airlines","isActive":true}'
curl -s -X POST $RM_URL/airlines -H "Content-Type: application/json" -H "X-Role: ROLE_ADMIN" -d '{"iata":"LH","icao":"DLH","name":"Lufthansa","isActive":true}'
curl -s -X POST $RM_URL/airlines -H "Content-Type: application/json" -H "X-Role: ROLE_ADMIN" -d '{"iata":"BA","icao":"BAW","name":"British Airways","isActive":true}'
curl -s -X POST $RM_URL/airlines -H "Content-Type: application/json" -H "X-Role: ROLE_ADMIN" -d '{"iata":"AA","icao":"AAL","name":"American Airlines","isActive":true}'
curl -s -X POST $RM_URL/airlines -H "Content-Type: application/json" -H "X-Role: ROLE_ADMIN" -d '{"iata":"EK","icao":"UAE","name":"Emirates","isActive":true}'

echo -e "\n${GREEN}[2/5] İstasyonlar (Stations) Yükleniyor...${NC}"
curl -s -X POST $RM_URL/stations -H "Content-Type: application/json" -H "X-Role: ROLE_ADMIN" -d '{"iata":"IST","icao":"LTFM","name":"Istanbul Airport","country":"Turkey"}'
curl -s -X POST $RM_URL/stations -H "Content-Type: application/json" -H "X-Role: ROLE_ADMIN" -d '{"iata":"ESB","icao":"LTAC","name":"Esenboga Airport","country":"Turkey"}'
curl -s -X POST $RM_URL/stations -H "Content-Type: application/json" -H "X-Role: ROLE_ADMIN" -d '{"iata":"LHR","icao":"EGLL","name":"Heathrow Airport","country":"UK"}'
curl -s -X POST $RM_URL/stations -H "Content-Type: application/json" -H "X-Role: ROLE_ADMIN" -d '{"iata":"FRA","icao":"EDDF","name":"Frankfurt Airport","country":"Germany"}'
curl -s -X POST $RM_URL/stations -H "Content-Type: application/json" -H "X-Role: ROLE_ADMIN" -d '{"iata":"JFK","icao":"KJFK","name":"John F. Kennedy International Airport","country":"USA"}'

echo -e "\n${GREEN}[3/5] Uçak Tipleri (Aircrafts) Yükleniyor...${NC}"
curl -s -X POST $RM_URL/aircrafts -H "Content-Type: application/json" -H "X-Role: ROLE_ADMIN" -d '{"typeCode":"B738","manufacturer":"Boeing","seats":189}'
curl -s -X POST $RM_URL/aircrafts -H "Content-Type: application/json" -H "X-Role: ROLE_ADMIN" -d '{"typeCode":"A320","manufacturer":"Airbus","seats":180}'
curl -s -X POST $RM_URL/aircrafts -H "Content-Type: application/json" -H "X-Role: ROLE_ADMIN" -d '{"typeCode":"B77W","manufacturer":"Boeing","seats":396}'
curl -s -X POST $RM_URL/aircrafts -H "Content-Type: application/json" -H "X-Role: ROLE_ADMIN" -d '{"typeCode":"A359","manufacturer":"Airbus","seats":325}'

echo -e "\n${GREEN}[4/5] Uçuş Tipleri (Flight Types) Yükleniyor...${NC}"
curl -s -X POST $RM_URL/flighttypes -H "Content-Type: application/json" -H "X-Role: ROLE_ADMIN" -d '{"code":"J","description":"Scheduled Passenger"}'
curl -s -X POST $RM_URL/flighttypes -H "Content-Type: application/json" -H "X-Role: ROLE_ADMIN" -d '{"code":"C","description":"Cargo"}'
curl -s -X POST $RM_URL/flighttypes -H "Content-Type: application/json" -H "X-Role: ROLE_ADMIN" -d '{"code":"G","description":"General Aviation"}'

# 2. Flight Data (Flight Service)
echo -e "\n${GREEN}[5/5] Uçuşlar (Flights) Oluşturuluyor...${NC}"

# Valid Uçuş 1
echo "Uçuş 1: TK1903 IST-ESB"
curl -s -X POST $FS_URL/flights -H "Content-Type: application/json" -H "X-Role: ROLE_ADMIN" -d '{
  "flightNumber": "TK1903",
  "airlineCode": "TK",
  "originAirport": "IST",
  "destinationAirport": "ESB",
  "flightDate": "'$(date +%Y-%m-%d)'",
  "departureTime": "'$(date +%Y-%m-%d)T10:00:00Z'",
  "arrivalTime": "'$(date +%Y-%m-%d)T11:00:00Z'",
  "aircraftType": "B738",
  "flightType": "J"
}'

# Valid Uçuş 2
echo "Uçuş 2: LH1234 FRA-LHR"
curl -s -X POST $FS_URL/flights -H "Content-Type: application/json" -H "X-Role: ROLE_ADMIN" -d '{
  "flightNumber": "LH1234",
  "airlineCode": "LH",
  "originAirport": "FRA",
  "destinationAirport": "LHR",
  "flightDate": "'$(date +%Y-%m-%d)'",
  "departureTime": "'$(date +%Y-%m-%d)T14:00:00Z'",
  "arrivalTime": "'$(date +%Y-%m-%d)T16:00:00Z'",
  "aircraftType": "A320",
  "flightType": "J"
}'

# Valid Uçuş 3
echo "Uçuş 3: BA0101 LHR-JFK (Uzun menzil)"
curl -s -X POST $FS_URL/flights -H "Content-Type: application/json" -H "X-Role: ROLE_ADMIN" -d '{
  "flightNumber": "BA0101",
  "airlineCode": "BA",
  "originAirport": "LHR",
  "destinationAirport": "JFK",
  "flightDate": "'$(date +%Y-%m-%d)'",
  "departureTime": "'$(date +%Y-%m-%d)T08:00:00Z'",
  "arrivalTime": "'$(date +%Y-%m-%d)T16:00:00Z'",
  "aircraftType": "B77W",
  "flightType": "J"
}'

# Hatalı Uçuş Denemesi (Bilinmeyen Havayolu)
echo "Uçuş 4 (Hatalı): XX123 (Bilinmeyen Havayolu)"
curl -s -X POST $FS_URL/flights -H "Content-Type: application/json" -H "X-Role: ROLE_ADMIN" -d '{
  "flightNumber": "XX123",
  "airlineCode": "XX",
  "originAirport": "IST",
  "destinationAirport": "ESB",
  "flightDate": "'$(date +%Y-%m-%d)'",
  "departureTime": "'$(date +%Y-%m-%d)T12:00:00Z'",
  "arrivalTime": "'$(date +%Y-%m-%d)T13:00:00Z'",
  "aircraftType": "B738",
  "flightType": "J"
}'

echo -e "\n\n${GREEN}✅ Veri yükleme tamamlandı!${NC}"
