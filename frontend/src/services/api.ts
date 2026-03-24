import axios from 'axios';
import { useAuthStore } from '../stores/auth';

const api = axios.create({
    baseURL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api',
    headers: {
        'Content-Type': 'application/json',
    },
});

// Request Interceptor: Add JWT & Correlation ID
api.interceptors.request.use((config) => {
    const authStore = useAuthStore();

    if (authStore.token) {
        config.headers.Authorization = `Bearer ${authStore.token}`;
    }

    // Generate or pass through Correlation ID for tracing
    const correlationId = crypto.randomUUID();
    config.headers['X-Correlation-ID'] = correlationId;

    return config;
});

// Response Interceptor: Error Handling
api.interceptors.response.use(
    (response) => response,
    (error) => {
        const correlationId = error.config?.headers?.['X-Correlation-ID'];
        const status = error.response?.status;
        const message = error.response?.data?.message || 'Bir hata oluştu.';

        console.error(`[API Error] ${status} - ${correlationId}`, error);

        // Global error notification logic can be triggered here
        // Example: toast.error(`${message} (Takip ID: ${correlationId})`);

        if (status === 401) {
            const authStore = useAuthStore();
            authStore.logout();
        }

        return Promise.reject({ ...error, correlationId, userMessage: message });
    }
);

export default api;
