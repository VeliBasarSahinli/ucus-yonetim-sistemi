export interface Airline {
    id?: number;
    iata: string;
    icao: string;
    name: string;
    baseAirport?: string;
    country: string;
    isActive?: boolean;
    status?: 'ACTIVE' | 'PASSIVE';
}

export interface Station {
    id?: number;
    iata: string;
    icao: string;
    name: string;
    city: string;
    country: string;
    latitude?: number;
    longitude?: number;
    timezone?: string;
    isActive?: boolean;
}

export interface Aircraft {
    id?: number;
    manufacturer: string;
    model: string;
    typeCode: string; // ICAO Type Code (e.g. B738)
    capacity: number;
    rangeKm?: number;
    isActive?: boolean;
    status?: 'ACTIVE' | 'MAINTENANCE' | 'RETIRED';
}

export interface Flight {
    id?: number;
    flightNumber: string;
    airlineCode: string;
    originAirport: string;
    destinationAirport: string;
    flightDate: string; // YYYY-MM-DD
    flightType: string; // e.g. 'J'
    departureTime: string; // ISO String
    arrivalTime: string; // ISO String
    aircraftType: string;
    status: 'SCHEDULED' | 'BOARDING' | 'DEPARTED' | 'ARRIVED' | 'CANCELLED' | 'DELAYED';
    isActive?: boolean;
    createdAt?: string;
    updatedAt?: string;
}

export interface FlightStats {
    flightDate: string;
    count: number;
    scheduled?: number;
    completed?: number;
    delayed?: number;
    scheduledCount?: number;
    completedCount?: number;
    delayedCount?: number;
}

export interface FlightType {
    id?: number;
    code: string;
    description: string;
    isActive?: boolean;
}

export interface Route {
    id?: number;
    origin: Station;
    destination: Station;
    isActive?: boolean;
}
