import { defineStore } from 'pinia';
import { ref } from 'vue';
import api from '../services/api';
import type { Flight } from '../types';

export const useFlightStore = defineStore('flight', () => {
    // State
    const flights = ref<Flight[]>([]);
    const loading = ref(false);
    const error = ref<string | null>(null);

    // Pagination State
    const page = ref(0);
    const size = ref(10);
    const totalElements = ref(0);
    const totalPages = ref(0);

    // Dashboard Stats State
    const dashboardStats = ref<any>(null);

    async function fetchFlights(filters?: any) {
        loading.value = true;
        try {
            const params = { sort: 'flightDate,asc', ...filters, page: page.value, size: size.value };
            const response = await api.get('/flights', { params });

            // Checks if response is Page (has content) or List (array)
            if (response.data.content) {
                flights.value = response.data.content;
                totalElements.value = response.data.totalElements;
                totalPages.value = response.data.totalPages;
            } else {
                // Fallback for list
                flights.value = response.data;
                totalElements.value = response.data.length;
            }
        } catch (err: any) {
            error.value = err.userMessage || 'Uçuş listesi alınamadı.';
        } finally {
            loading.value = false;
        }
    }

    async function fetchDashboardStats() {
        try {
            const response = await api.get('/flights/stats/dashboard');
            dashboardStats.value = response.data;
        } catch (err) {
            console.error('Failed to fetch dashboard stats', err);
        }
    }

    async function createFlight(flightData: Flight) {
        loading.value = true;
        try {
            await api.post('/flights', flightData);
            await fetchFlights(); // Refresh list
        } catch (err: any) {
            throw err;
        } finally {
            loading.value = false;
        }
    }

    async function updateFlight(id: number, flightData: Flight) {
        loading.value = true;
        try {
            await api.put(`/flights/${id}`, flightData);
            await fetchFlights(); // Refresh list
        } catch (err: any) {
            throw err;
        } finally {
            loading.value = false;
        }
    }

    async function uploadBulkFlights(file: File) {
        loading.value = true;
        const formData = new FormData();
        formData.append('file', file);

        try {
            // Assuming endpoint /flight-service/api/flights/bulk-upload
            await api.post('/flights/bulk-upload', formData, {
                headers: { 'Content-Type': 'multipart/form-data' }
            });
            await fetchFlights();
        } catch (err: any) {
            throw err;
        } finally {
            loading.value = false;
        }
    }

    // FEAT-01: Delete flight (soft-delete on backend)
    async function deleteFlight(id: number) {
        loading.value = true;
        try {
            await api.delete(`/flights/${id}`);
            await fetchFlights(); // Refresh list
        } catch (err: any) {
            throw err;
        } finally {
            loading.value = false;
        }
    }

    function setPage(p: number) {
        page.value = p;
        fetchFlights();
    }

    return {
        flights,
        loading,
        error,
        page,
        size,
        totalElements,
        totalPages,
        dashboardStats,
        fetchFlights,
        fetchDashboardStats,
        createFlight,
        updateFlight,
        deleteFlight,
        uploadBulkFlights,
        setPage
    };
});
