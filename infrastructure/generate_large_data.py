import requests
import random
import json
from datetime import datetime, timedelta

# Configuration
RM_URL = "http://localhost:8083/api"
FS_URL = "http://localhost:8082/api"
HEADERS = {
    "Content-Type": "application/json",
    "X-Role": "ROLE_ADMIN"
}

# --- Reference Data ---

airlines = [
    {"iata": "QR", "icao": "QTR", "name": "Qatar Airways", "isActive": True},
    {"iata": "AF", "icao": "AFR", "name": "Air France", "isActive": True},
    {"iata": "DL", "icao": "DAL", "name": "Delta Air Lines", "isActive": True},
    {"iata": "UA", "icao": "UAL", "name": "United Airlines", "isActive": True},
    {"iata": "SQ", "icao": "SIA", "name": "Singapore Airlines", "isActive": True},
    {"iata": "JL", "icao": "JAL", "name": "Japan Airlines", "isActive": True},
    {"iata": "LX", "icao": "SWR", "name": "Swiss International Air Lines", "isActive": True},
    {"iata": "OS", "icao": "AUA", "name": "Austrian Airlines", "isActive": True},
]

stations = [
    {"iata": "DXB", "icao": "OMDB", "name": "Dubai International Airport", "country": "UAE"},
    {"iata": "CDG", "icao": "LFPG", "name": "Charles de Gaulle Airport", "country": "France"},
    {"iata": "ATL", "icao": "KATL", "name": "Hartsfield-Jackson Atlanta", "country": "USA"},
    {"iata": "ORD", "icao": "KORD", "name": "O'Hare International Airport", "country": "USA"},
    {"iata": "SIN", "icao": "WSSS", "name": "Singapore Changi Airport", "country": "Singapore"},
    {"iata": "HND", "icao": "RJTT", "name": "Haneda Airport", "country": "Japan"},
    {"iata": "AMS", "icao": "EHAM", "name": "Amsterdam Airport Schiphol", "country": "Netherlands"},
    {"iata": "MUC", "icao": "EDDM", "name": "Munich Airport", "country": "Germany"},
    {"iata": "ZRH", "icao": "LSZH", "name": "Zurich Airport", "country": "Switzerland"},
    {"iata": "VIE", "icao": "LOWW", "name": "Vienna International Airport", "country": "Austria"},
]

aircrafts = [
    {"typeCode": "A380", "manufacturer": "Airbus", "seats": 525},
    {"typeCode": "B789", "manufacturer": "Boeing", "seats": 290},
    {"typeCode": "A330", "manufacturer": "Airbus", "seats": 277},
    {"typeCode": "A220", "manufacturer": "Airbus", "seats": 130},
    {"typeCode": "B748", "manufacturer": "Boeing", "seats": 410},
]

existing_airlines = ["TK", "LH", "BA", "AA", "EK"]
existing_stations = ["IST", "ESB", "LHR", "FRA", "JFK"]
existing_aircrafts = ["B738", "A320", "B77W", "A359"]

# Combine for flight generation
all_airlines = [a["iata"] for a in airlines] + existing_airlines
all_stations = [s["iata"] for s in stations] + existing_stations
all_aircrafts = [a["typeCode"] for a in aircrafts] + existing_aircrafts


def post_reference_data(url, data_list, name_field="name"):
    print(f"Populating {url}...")
    for data in data_list:
        try:
            response = requests.post(url, headers=HEADERS, json=data)
            if response.status_code == 201:
                print(f"  [+] Added: {data.get(name_field, 'Unknown')}")
            elif response.status_code == 409 or response.status_code == 400: # Handle duplicate or bad request (if already exists)
                 # Some APIs return 400 for duplicates, others 409. 
                 # We assume if it fails it might be because it exists or is invalid.
                 # Given the task 'avoid duplicates', we just skip.
                print(f"  [.] Skipped (Exists): {data.get(name_field, 'Unknown')}")
            else:
                print(f"  [!] Failed ({response.status_code}): {data}")
        except Exception as e:
            print(f"  [!] Error: {e}")

# --- Flight Generation ---

def generate_flight():
    origin = random.choice(all_stations)
    destination = random.choice(all_stations)
    while destination == origin:
        destination = random.choice(all_stations)
    
    airline = random.choice(all_airlines)
    flight_num = f"{airline}{random.randint(100, 9999)}"
    
    # Date logic: spread over last 7 days and next 7 days
    days_offset = random.randint(-7, 7)
    flight_date = datetime.now() + timedelta(days=days_offset)
    date_str = flight_date.strftime("%Y-%m-%d")
    
    # Time logic
    hour = random.randint(0, 23)
    minute = random.choice([0, 15, 30, 45])
    dep_time = flight_date.replace(hour=hour, minute=minute, second=0, microsecond=0)
    duration_hours = random.randint(1, 12)
    arr_time = dep_time + timedelta(hours=duration_hours)
    
    dep_time_str = dep_time.strftime("%Y-%m-%dT%H:%M:%SZ")
    arr_time_str = arr_time.strftime("%Y-%m-%dT%H:%M:%SZ")

    # Status logic based on date
    now = datetime.now()
    if arr_time < now:
        status = "COMPLETED"
    elif dep_time > now:
        status = random.choice(["SCHEDULED", "SCHEDULED", "SCHEDULED", "DELAYED", "CANCELLED"]) # Weighted towards SCHEDULED
    else: # In progress
        status = random.choice(["DEPARTED", "DELAYED"])
        
    return {
        "flightNumber": flight_num,
        "airlineCode": airline,
        "originAirport": origin,
        "destinationAirport": destination,
        "flightDate": date_str,
        "departureTime": dep_time_str,
        "arrivalTime": arr_time_str,
        "aircraftType": random.choice(all_aircrafts),
        "flightType": "J", # Scheduled Passenger
        "status": status
    }

def populate_flights(count=60):
    print(f"\nGenerating {count} flights...")
    success_count = 0
    # Use existing helper to create the POST request
    for i in range(count):
        flight_data = generate_flight()
        try:
            response = requests.post(f"{FS_URL}/flights", headers=HEADERS, json=flight_data)
            if response.status_code == 201:
                print(f"  [+] Flight Created: {flight_data['flightNumber']} ({flight_data['status']})")
                success_count += 1
            else:
                 # Check if duplicate by error message or status
                if response.status_code == 409 or "duplicate" in response.text.lower():
                    print(f"  [.] Skipped (Duplicate): {flight_data['flightNumber']}")
                else:
                    print(f"  [!] Failed ({response.status_code}): {flight_data['flightNumber']} - {response.text}")
        except Exception as e:
            print(f"  [!] Error: {e}")
    print(f"\nSuccessfully created {success_count} flights.")

if __name__ == "__main__":
    print("starting Data Population...")
    
    # 1. Reference Data
    post_reference_data(f"{RM_URL}/airlines", airlines, "name")
    post_reference_data(f"{RM_URL}/stations", stations, "name")
    post_reference_data(f"{RM_URL}/aircrafts", aircrafts, "typeCode")
    
    # 2. Flights
    populate_flights(60) # Generate 60 flights
    
    print("Data Population Complete.")
