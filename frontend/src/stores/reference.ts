import { defineStore } from 'pinia';
import { ref } from 'vue';
import api from '../services/api';
import type { Airline, Station, Aircraft, FlightType, Route } from '../types';

export const useReferenceStore = defineStore('reference', () => {
    const airlines = ref<Airline[]>([]);
    const stations = ref<Station[]>([]);
    const aircraft = ref<Aircraft[]>([]);
    const flightTypes = ref<FlightType[]>([]);
    const routes = ref<Route[]>([]);

    // 1.4 FIX: Per-entity loading states
    const loadingStates = ref({
        airlines: false,
        stations: false,
        aircraft: false,
        flightTypes: false,
        routes: false,
    });

    // Backward-compatible computed for templates that use generic `loading`
    const loading = ref(false);

    const error = ref<string | null>(null);

    // --- Airlines ---
    async function fetchAirlines() {
        loadingStates.value.airlines = true;
        try {
            const response = await api.get('/reference/airlines');
            airlines.value = response.data;
        } catch (err: any) {
            error.value = err.userMessage || 'Havayolu verileri çekilemedi.';
            throw err;
        } finally {
            loadingStates.value.airlines = false;
        }
    }

    async function createAirline(data: Airline) {
        loadingStates.value.airlines = true;
        try {
            await api.post('/reference/airlines', data);
            await fetchAirlines();
        } catch (err: any) {
            throw err;
        } finally {
            loadingStates.value.airlines = false;
        }
    }

    async function updateAirline(id: number, data: Airline) {
        loadingStates.value.airlines = true;
        try {
            await api.put(`/reference/airlines/${id}`, data);
            await fetchAirlines();
        } catch (err: any) {
            throw err;
        } finally {
            loadingStates.value.airlines = false;
        }
    }

    async function deleteAirline(id: number) {
        loadingStates.value.airlines = true;
        try {
            await api.delete(`/reference/airlines/${id}`);
            airlines.value = airlines.value.filter(a => a.id !== id);
        } catch (err: any) {
            throw err;
        } finally {
            loadingStates.value.airlines = false;
        }
    }


    // --- Stations ---
    async function fetchStations() {
        loadingStates.value.stations = true;
        try {
            const response = await api.get('/reference/stations');
            stations.value = response.data;
        } catch (err: any) {
            error.value = err.userMessage || 'İstasyon verileri çekilemedi.';
            throw err;
        } finally {
            loadingStates.value.stations = false;
        }
    }

    async function createStation(data: Station) {
        loadingStates.value.stations = true;
        try {
            await api.post('/reference/stations', data);
            await fetchStations();
        } catch (err: any) {
            throw err;
        } finally {
            loadingStates.value.stations = false;
        }
    }

    async function updateStation(id: number, data: Station) {
        loadingStates.value.stations = true;
        try {
            await api.put(`/reference/stations/${id}`, data);
            await fetchStations();
        } catch (err: any) {
            throw err;
        } finally {
            loadingStates.value.stations = false;
        }
    }

    async function deleteStation(id: number) {
        loadingStates.value.stations = true;
        try {
            await api.delete(`/reference/stations/${id}`);
            stations.value = stations.value.filter(s => s.id !== id);
        } catch (err: any) {
            throw err;
        } finally {
            loadingStates.value.stations = false;
        }
    }

    // --- Aircraft ---
    async function fetchAircraft() {
        loadingStates.value.aircraft = true;
        try {
            const response = await api.get('/reference/aircrafts');
            aircraft.value = response.data;
        } catch (err: any) {
            error.value = err.userMessage || 'Uçak tipleri çekilemedi.';
            throw err;
        } finally {
            loadingStates.value.aircraft = false;
        }
    }

    async function createAircraft(data: Aircraft) {
        loadingStates.value.aircraft = true;
        try {
            await api.post('/reference/aircrafts', data);
            await fetchAircraft();
        } catch (err: any) {
            throw err;
        } finally {
            loadingStates.value.aircraft = false;
        }
    }

    async function updateAircraft(id: number, data: Aircraft) {
        loadingStates.value.aircraft = true;
        try {
            await api.put(`/reference/aircrafts/${id}`, data);
            await fetchAircraft();
        } catch (err: any) {
            throw err;
        } finally {
            loadingStates.value.aircraft = false;
        }
    }

    async function deleteAircraft(id: number) {
        loadingStates.value.aircraft = true;
        try {
            await api.delete(`/reference/aircrafts/${id}`);
            aircraft.value = aircraft.value.filter(a => a.id !== id);
        } catch (err: any) {
            throw err;
        } finally {
            loadingStates.value.aircraft = false;
        }
    }

    // --- Flight Types ---
    async function fetchFlightTypes() {
        loadingStates.value.flightTypes = true;
        try {
            const response = await api.get('/reference/flighttypes');
            flightTypes.value = response.data;
        } catch (err: any) {
            error.value = err.userMessage || 'Uçuş tipleri çekilemedi.';
            throw err;
        } finally {
            loadingStates.value.flightTypes = false;
        }
    }

    async function createFlightType(data: FlightType) {
        loadingStates.value.flightTypes = true;
        try {
            await api.post('/reference/flighttypes', data);
            await fetchFlightTypes();
        } catch (err: any) {
            throw err;
        } finally {
            loadingStates.value.flightTypes = false;
        }
    }

    async function updateFlightType(id: number, data: FlightType) {
        loadingStates.value.flightTypes = true;
        try {
            await api.put(`/reference/flighttypes/${id}`, data);
            await fetchFlightTypes();
        } catch (err: any) {
            throw err;
        } finally {
            loadingStates.value.flightTypes = false;
        }
    }

    async function deleteFlightType(id: number) {
        loadingStates.value.flightTypes = true;
        try {
            await api.delete(`/reference/flighttypes/${id}`);
            flightTypes.value = flightTypes.value.filter(ft => ft.id !== id);
        } catch (err: any) {
            throw err;
        } finally {
            loadingStates.value.flightTypes = false;
        }
    }

    // --- Routes ---
    async function fetchRoutes() {
        loadingStates.value.routes = true;
        try {
            const response = await api.get('/reference/routes');
            routes.value = response.data;
        } catch (err: any) {
            error.value = err.userMessage || 'Rota verileri çekilemedi.';
            throw err;
        } finally {
            loadingStates.value.routes = false;
        }
    }

    async function createRoute(data: { origin: string; destination: string }) {
        loadingStates.value.routes = true;
        try {
            await api.post('/reference/routes', data);
            await fetchRoutes();
        } catch (err: any) {
            throw err;
        } finally {
            loadingStates.value.routes = false;
        }
    }

    async function updateRoute(id: number, data: { origin: string; destination: string }) {
        loadingStates.value.routes = true;
        try {
            await api.put(`/reference/routes/${id}`, data);
            await fetchRoutes();
        } catch (err: any) {
            throw err;
        } finally {
            loadingStates.value.routes = false;
        }
    }

    async function deleteRoute(id: number) {
        loadingStates.value.routes = true;
        try {
            await api.delete(`/reference/routes/${id}`);
            routes.value = routes.value.filter(r => r.id !== id);
        } catch (err: any) {
            throw err;
        } finally {
            loadingStates.value.routes = false;
        }
    }


    return {
        airlines,
        stations,
        aircraft,
        flightTypes,
        routes,
        loading,
        loadingStates,
        error,
        fetchAirlines,
        createAirline,
        updateAirline,
        deleteAirline,
        fetchStations,
        createStation,
        updateStation,
        deleteStation,
        fetchAircraft,
        createAircraft,
        updateAircraft,
        deleteAircraft,
        fetchFlightTypes,
        createFlightType,
        updateFlightType,
        deleteFlightType,
        fetchRoutes,
        createRoute,
        updateRoute,
        deleteRoute,
    };
});
