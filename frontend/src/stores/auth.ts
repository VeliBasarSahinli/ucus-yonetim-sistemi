import { defineStore } from 'pinia';
import { ref, computed } from 'vue';

export const useAuthStore = defineStore('auth', () => {
    const token = ref<string | null>(sessionStorage.getItem('token'));
    const user = ref<any | null>(null);

    // Initial hydrate
    if (token.value) {
        decodeToken(token.value);
    }

    const isAuthenticated = computed(() => !!token.value);
    const isAdmin = computed(() => user.value?.roles?.includes('ADMIN'));

    function setToken(newToken: string) {
        token.value = newToken;
        sessionStorage.setItem('token', newToken);
        decodeToken(newToken);
    }

    function logout() {
        token.value = null;
        user.value = null;
        sessionStorage.removeItem('token');
        // CODE-01 FIX: Use Vue Router instead of window.location for SPA navigation
        import('../router').then(m => m.default.push('/login'));
    }

    function decodeToken(t: string) {
        try {
            const parts = t.split('.');
            if (parts.length < 2) throw new Error('Invalid token format');
            const segment = parts[1];
            if (!segment) throw new Error('Invalid token segment');
            const payload = JSON.parse(atob(segment));

            // JWT expiry kontrolü
            if (payload.exp && payload.exp * 1000 < Date.now()) {
                console.warn('Token süresi dolmuş, çıkış yapılıyor.');
                token.value = null;
                user.value = null;
                sessionStorage.removeItem('token');
                return;
            }

            // Backend sends "role": "ROLE_ADMIN" (singular)
            // We need to map it to ["ADMIN"] or ["MANAGER"] for the frontend
            let rawRoles: string[] = [];
            if (payload.role) {
                rawRoles = [payload.role];
            } else if (payload.roles) {
                rawRoles = payload.roles;
            } else if (payload.authorities) {
                rawRoles = payload.authorities;
            }

            const mappedRoles = rawRoles.map(r => {
                if (r === 'ROLE_ADMIN') return 'ADMIN';
                if (r === 'ROLE_OPERATOR') return 'MANAGER';
                if (r === 'ROLE_VIEWER') return 'USER';
                return r; // Fallback
            });

            user.value = {
                username: payload.sub,
                roles: mappedRoles
            };
        } catch (e) {
            console.error('Invalid Token', e);
            logout(); // Force logout if token is corrupted
        }
    }

    function hasRole(role: string) {
        return user.value?.roles?.includes(role) || false;
    }

    return {
        token,
        user,
        isAuthenticated,
        isAdmin,
        setToken,
        logout,
        hasRole
    };
});
