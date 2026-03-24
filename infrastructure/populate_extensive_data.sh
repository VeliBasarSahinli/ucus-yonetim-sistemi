#!/bin/bash

GREEN='\033[0;32m'
NC='\033[0m'

RM_URL="http://localhost:8083/api"
FS_URL="http://localhost:8082/api"

echo -e "${GREEN}### UYS Kapsamlı Veri Yükleme Scripti ###${NC}"

echo -e "\n${GREEN}[1/5] Havayolları (Airlines) Yükleniyor...${NC}"
curl -s -X POST $RM_URL/airlines -H "Content-Type: application/json" -H "X-Role: ROLE_ADMIN" -d '{"iata":"TK","icao":"THY","name":"Turkish Airlines","isActive":true}'
curl -s -X POST $RM_URL/airlines -H "Content-Type: application/json" -H "X-Role: ROLE_ADMIN" -d '{"iata":"LH","icao":"DLH","name":"Lufthansa","isActive":true}'
curl -s -X POST $RM_URL/airlines -H "Content-Type: application/json" -H "X-Role: ROLE_ADMIN" -d '{"iata":"BA","icao":"BAW","name":"British Airways","isActive":true}'
curl -s -X POST $RM_URL/airlines -H "Content-Type: application/json" -H "X-Role: ROLE_ADMIN" -d '{"iata":"AA","icao":"AAL","name":"American Airlines","isActive":true}'
curl -s -X POST $RM_URL/airlines -H "Content-Type: application/json" -H "X-Role: ROLE_ADMIN" -d '{"iata":"EK","icao":"UAE","name":"Emirates","isActive":true}'
curl -s -X POST $RM_URL/airlines -H "Content-Type: application/json" -H "X-Role: ROLE_ADMIN" -d '{"iata":"QR","icao":"QTR","name":"Qatar Airways","isActive":true}'
curl -s -X POST $RM_URL/airlines -H "Content-Type: application/json" -H "X-Role: ROLE_ADMIN" -d '{"iata":"AF","icao":"AFR","name":"Air France","isActive":true}'
curl -s -X POST $RM_URL/airlines -H "Content-Type: application/json" -H "X-Role: ROLE_ADMIN" -d '{"iata":"DL","icao":"DAL","name":"Delta Air Lines","isActive":true}'
curl -s -X POST $RM_URL/airlines -H "Content-Type: application/json" -H "X-Role: ROLE_ADMIN" -d '{"iata":"UA","icao":"UAL","name":"United Airlines","isActive":true}'
curl -s -X POST $RM_URL/airlines -H "Content-Type: application/json" -H "X-Role: ROLE_ADMIN" -d '{"iata":"SQ","icao":"SIA","name":"Singapore Airlines","isActive":true}'
curl -s -X POST $RM_URL/airlines -H "Content-Type: application/json" -H "X-Role: ROLE_ADMIN" -d '{"iata":"CX","icao":"CPA","name":"Cathay Pacific","isActive":true}'
curl -s -X POST $RM_URL/airlines -H "Content-Type: application/json" -H "X-Role: ROLE_ADMIN" -d '{"iata":"NH","icao":"ANA","name":"All Nippon Airways","isActive":true}'
curl -s -X POST $RM_URL/airlines -H "Content-Type: application/json" -H "X-Role: ROLE_ADMIN" -d '{"iata":"QF","icao":"QFA","name":"Qantas","isActive":true}'
curl -s -X POST $RM_URL/airlines -H "Content-Type: application/json" -H "X-Role: ROLE_ADMIN" -d '{"iata":"KL","icao":"KLM","name":"KLM Royal Dutch Airlines","isActive":true}'
curl -s -X POST $RM_URL/airlines -H "Content-Type: application/json" -H "X-Role: ROLE_ADMIN" -d '{"iata":"AC","icao":"ACA","name":"Air Canada","isActive":true}'
curl -s -X POST $RM_URL/airlines -H "Content-Type: application/json" -H "X-Role: ROLE_ADMIN" -d '{"iata":"PC","icao":"PGT","name":"Pegasus Airlines","isActive":true}'

echo -e "\n${GREEN}[2/5] İstasyonlar (Stations) Yükleniyor...${NC}"
curl -s -X POST $RM_URL/stations -H "Content-Type: application/json" -H "X-Role: ROLE_ADMIN" -d '{"iata":"IST","icao":"LTFM","name":"Istanbul Airport","city":"Istanbul","country":"Turkey"}'
curl -s -X POST $RM_URL/stations -H "Content-Type: application/json" -H "X-Role: ROLE_ADMIN" -d '{"iata":"SAW","icao":"LTFJ","name":"Sabiha Gokcen Airport","city":"Istanbul","country":"Turkey"}'
curl -s -X POST $RM_URL/stations -H "Content-Type: application/json" -H "X-Role: ROLE_ADMIN" -d '{"iata":"ESB","icao":"LTAC","name":"Esenboga Airport","city":"Ankara","country":"Turkey"}'
curl -s -X POST $RM_URL/stations -H "Content-Type: application/json" -H "X-Role: ROLE_ADMIN" -d '{"iata":"LHR","icao":"EGLL","name":"Heathrow Airport","city":"London","country":"UK"}'
curl -s -X POST $RM_URL/stations -H "Content-Type: application/json" -H "X-Role: ROLE_ADMIN" -d '{"iata":"FRA","icao":"EDDF","name":"Frankfurt Airport","city":"Frankfurt","country":"Germany"}'
curl -s -X POST $RM_URL/stations -H "Content-Type: application/json" -H "X-Role: ROLE_ADMIN" -d '{"iata":"MUC","icao":"EDDM","name":"Munich Airport","city":"Munich","country":"Germany"}'
curl -s -X POST $RM_URL/stations -H "Content-Type: application/json" -H "X-Role: ROLE_ADMIN" -d '{"iata":"JFK","icao":"KJFK","name":"John F. Kennedy International Airport","city":"New York","country":"USA"}'
curl -s -X POST $RM_URL/stations -H "Content-Type: application/json" -H "X-Role: ROLE_ADMIN" -d '{"iata":"LAX","icao":"KLAX","name":"Los Angeles International Airport","city":"Los Angeles","country":"USA"}'
curl -s -X POST $RM_URL/stations -H "Content-Type: application/json" -H "X-Role: ROLE_ADMIN" -d '{"iata":"SFO","icao":"KSFO","name":"San Francisco International Airport","city":"San Francisco","country":"USA"}'
curl -s -X POST $RM_URL/stations -H "Content-Type: application/json" -H "X-Role: ROLE_ADMIN" -d '{"iata":"ORD","icao":"KORD","name":"O Hare International Airport","city":"Chicago","country":"USA"}'
curl -s -X POST $RM_URL/stations -H "Content-Type: application/json" -H "X-Role: ROLE_ADMIN" -d '{"iata":"DXB","icao":"OMDB","name":"Dubai International Airport","city":"Dubai","country":"UAE"}'
curl -s -X POST $RM_URL/stations -H "Content-Type: application/json" -H "X-Role: ROLE_ADMIN" -d '{"iata":"DOH","icao":"OTHH","name":"Hamad International Airport","city":"Doha","country":"Qatar"}'
curl -s -X POST $RM_URL/stations -H "Content-Type: application/json" -H "X-Role: ROLE_ADMIN" -d '{"iata":"CDG","icao":"LFPG","name":"Charles de Gaulle Airport","city":"Paris","country":"France"}'
curl -s -X POST $RM_URL/stations -H "Content-Type: application/json" -H "X-Role: ROLE_ADMIN" -d '{"iata":"AMS","icao":"EHAM","name":"Amsterdam Airport Schiphol","city":"Amsterdam","country":"Netherlands"}'
curl -s -X POST $RM_URL/stations -H "Content-Type: application/json" -H "X-Role: ROLE_ADMIN" -d '{"iata":"SIN","icao":"WSSS","name":"Changi Airport","city":"Singapore","country":"Singapore"}'
curl -s -X POST $RM_URL/stations -H "Content-Type: application/json" -H "X-Role: ROLE_ADMIN" -d '{"iata":"HKG","icao":"VHHH","name":"Hong Kong International Airport","city":"Hong Kong","country":"Hong Kong"}'
curl -s -X POST $RM_URL/stations -H "Content-Type: application/json" -H "X-Role: ROLE_ADMIN" -d '{"iata":"HND","icao":"RJTT","name":"Tokyo Haneda Airport","city":"Tokyo","country":"Japan"}'
curl -s -X POST $RM_URL/stations -H "Content-Type: application/json" -H "X-Role: ROLE_ADMIN" -d '{"iata":"NRT","icao":"RJAA","name":"Narita International Airport","city":"Tokyo","country":"Japan"}'
curl -s -X POST $RM_URL/stations -H "Content-Type: application/json" -H "X-Role: ROLE_ADMIN" -d '{"iata":"SYD","icao":"YSSY","name":"Sydney Airport","city":"Sydney","country":"Australia"}'
curl -s -X POST $RM_URL/stations -H "Content-Type: application/json" -H "X-Role: ROLE_ADMIN" -d '{"iata":"ADB","icao":"LTBJ","name":"Adnan Menderes Airport","city":"Izmir","country":"Turkey"}'

echo -e "\n${GREEN}[3/5] Uçak Tipleri (Aircrafts) Yükleniyor...${NC}"
curl -s -X POST $RM_URL/aircrafts -H "Content-Type: application/json" -H "X-Role: ROLE_ADMIN" -d '{"typeCode":"B738","model":"737-800","manufacturer":"Boeing","seats":189}'
curl -s -X POST $RM_URL/aircrafts -H "Content-Type: application/json" -H "X-Role: ROLE_ADMIN" -d '{"typeCode":"B739","model":"737-900ER","manufacturer":"Boeing","seats":215}'
curl -s -X POST $RM_URL/aircrafts -H "Content-Type: application/json" -H "X-Role: ROLE_ADMIN" -d '{"typeCode":"B77W","model":"777-300ER","manufacturer":"Boeing","seats":396}'
curl -s -X POST $RM_URL/aircrafts -H "Content-Type: application/json" -H "X-Role: ROLE_ADMIN" -d '{"typeCode":"B789","model":"787-9 Dreamliner","manufacturer":"Boeing","seats":290}'
curl -s -X POST $RM_URL/aircrafts -H "Content-Type: application/json" -H "X-Role: ROLE_ADMIN" -d '{"typeCode":"B748","model":"747-8i","manufacturer":"Boeing","seats":410}'
curl -s -X POST $RM_URL/aircrafts -H "Content-Type: application/json" -H "X-Role: ROLE_ADMIN" -d '{"typeCode":"A320","model":"A320-200","manufacturer":"Airbus","seats":180}'
curl -s -X POST $RM_URL/aircrafts -H "Content-Type: application/json" -H "X-Role: ROLE_ADMIN" -d '{"typeCode":"A321","model":"A321neo","manufacturer":"Airbus","seats":236}'
curl -s -X POST $RM_URL/aircrafts -H "Content-Type: application/json" -H "X-Role: ROLE_ADMIN" -d '{"typeCode":"A333","model":"A330-300","manufacturer":"Airbus","seats":289}'
curl -s -X POST $RM_URL/aircrafts -H "Content-Type: application/json" -H "X-Role: ROLE_ADMIN" -d '{"typeCode":"A359","model":"A350-900","manufacturer":"Airbus","seats":325}'
curl -s -X POST $RM_URL/aircrafts -H "Content-Type: application/json" -H "X-Role: ROLE_ADMIN" -d '{"typeCode":"A388","model":"A380-800","manufacturer":"Airbus","seats":520}'

echo -e "\n${GREEN}[4/5] Uçuş Tipleri (Flight Types) Yükleniyor...${NC}"
curl -s -X POST $RM_URL/flighttypes -H "Content-Type: application/json" -H "X-Role: ROLE_ADMIN" -d '{"code":"J","description":"Scheduled"}'
curl -s -X POST $RM_URL/flighttypes -H "Content-Type: application/json" -H "X-Role: ROLE_ADMIN" -d '{"code":"C","description":"Cargo"}'
curl -s -X POST $RM_URL/flighttypes -H "Content-Type: application/json" -H "X-Role: ROLE_ADMIN" -d '{"code":"G","description":"General Aviation"}'
curl -s -X POST $RM_URL/flighttypes -H "Content-Type: application/json" -H "X-Role: ROLE_ADMIN" -d '{"code":"I","description":"Intercontinental"}'
curl -s -X POST $RM_URL/flighttypes -H "Content-Type: application/json" -H "X-Role: ROLE_ADMIN" -d '{"code":"D","description":"Domestic"}'

echo -e "\n${GREEN}[5/5] Sonraki 10 Gün İçin Uçuşlar (Flights) Oluşturuluyor...${NC}"

# Define an array of flight templates to avoid writing 40 static curls
# flightNumber|airline|origin|destination|aircraft|type|deptHour|durHours
FLIGHTS=(
    "TK1903|TK|IST|ESB|B738|D|08|1"
    "PC1234|PC|SAW|ADB|A320|D|09|1"
    "LH1300|LH|FRA|IST|A321|J|10|3"
    "BA0678|BA|LHR|IST|A320|J|11|4"
    "TK2024|TK|IST|JFK|B77W|I|14|11"
    "AF1502|AF|CDG|IST|A320|J|09|3"
    "QR0239|QR|DOH|IST|A359|J|13|4"
    "EK0121|EK|DXB|IST|A388|J|15|4"
    "UA0980|UA|ORD|FRA|B789|I|18|10"
    "DL0106|DL|JFK|FRA|A333|I|19|8"
)

START_DATE="2026-02-20"

# Loop for 10 days
for i in {0..9}; do
    # Calculate flight date
    FLIGHT_DATE=$(date -v+${i}d -j -f "%Y-%m-%d" "$START_DATE" "+%Y-%m-%d")
    
    echo "--- OLUŞTURULAN GÜN: $FLIGHT_DATE ---"
    
    # We will generate 9 flights per day from the list (9 * 10 = 90 total flights)
    for f in {0..8}; do
        IDX=$(((i * 9 + f) % 10))
        IFS='|' read -r F_NUM AIRLINE ORIGIN DEST AIRCRAFT TYPE DEPHOUR DURHOURS <<< "${FLIGHTS[$IDX]}"
        
        # We vary the flight number slightly to keep them unique per day
        ACTUAL_F_NUM="${AIRLINE}$((1000 + i*100 + f))"
        
        DEPART_TIME="${FLIGHT_DATE}T${DEPHOUR}:00:00Z"
        
        # Arrival Time calculation (simplified: add DURHOURS to DEPHOUR)
        # Using bash arithmetic for simple hour addition. Note: ignores day wrap-around for simplicity in test data.
        ARR_HOUR=$(( (10#$DEPHOUR + DURHOURS) % 24 ))
        ARR_HOUR_P=$(printf "%02d" $ARR_HOUR)
        
        # If wrapped around, add 1 day
        ARR_DATE=$FLIGHT_DATE
        if [ $ARR_HOUR -lt 10#$DEPHOUR ]; then
           ARR_DATE=$(date -v+1d -j -f "%Y-%m-%d" "$FLIGHT_DATE" "+%Y-%m-%d")
        fi
        
        ARRIVE_TIME="${ARR_DATE}T${ARR_HOUR_P}:00:00Z"
        
        # Randomizing Status for future flights
        STATUS="SCHEDULED"
        if [ $i -eq 0 ] && [ $f -lt 2 ]; then
            # If today, earlier flights might have departed
            STATUS="DEPARTED"
        else
            # Random 20% delayed, 10% cancelled
            R=$((RANDOM % 10))
            if [ $R -lt 2 ]; then
                STATUS="DELAYED"
            elif [ $R -eq 2 ]; then
                STATUS="CANCELLED"
            fi
        fi
        
        cat <<EOF > tmp_flight.json
{
  "flightNumber": "${ACTUAL_F_NUM}",
  "airlineCode": "${AIRLINE}",
  "originAirport": "${ORIGIN}",
  "destinationAirport": "${DEST}",
  "flightDate": "${FLIGHT_DATE}",
  "departureTime": "${DEPART_TIME}",
  "arrivalTime": "${ARRIVE_TIME}",
  "aircraftType": "${AIRCRAFT}",
  "flightType": "${TYPE}",
  "status": "${STATUS}"
}
EOF
        
        curl -s -X POST $FS_URL/flights -H "Content-Type: application/json" -H "X-Role: ROLE_ADMIN" -d @tmp_flight.json > /dev/null
        echo " > $ACTUAL_F_NUM from $ORIGIN to $DEST at $DEPART_TIME (Status: $STATUS)"
    done
done

rm tmp_flight.json
echo -e "\n\n${GREEN}✅ Kapsamlı veri yükleme tamamlandı!${NC}"
