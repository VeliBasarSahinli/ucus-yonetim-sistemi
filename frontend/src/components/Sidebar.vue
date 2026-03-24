<script setup lang="ts">
import { computed } from 'vue';
import { RouterLink, useRoute } from 'vue-router';
import { LayoutDashboard, Plane, Database, FileText, Settings, LogOut } from 'lucide-vue-next';
import { useAuthStore } from '../stores/auth';

const route = useRoute();
const authStore = useAuthStore();

const allMenuItems = [
  { name: 'Dashboard', path: '/', icon: LayoutDashboard, roles: [] }, // Public/All
  { name: 'Uçuş Yönetimi', path: '/flights', icon: Plane, roles: [] }, // All logged in
  { name: 'Referans Veriler', path: '/reference', icon: Database, roles: ['ADMIN'] },
  { name: 'Raporlar', path: '/reports', icon: FileText, roles: ['ADMIN', 'MANAGER'] },
  { name: 'Audit & Logs', path: '/logs', icon: Settings, roles: ['ADMIN'] },
];

const menuItems = computed(() => {
    return allMenuItems.filter(item => {
        if (item.roles.length === 0) return true;
        return item.roles.some(role => authStore.hasRole(role));
    });
});

// UX-04 FIX: Use startsWith for child route highlighting, strict for root
const isActive = (path: string) => path === '/' ? route.path === '/' : route.path.startsWith(path);
</script>

<template>
  <aside class="w-64 bg-aviation-panel backdrop-blur-xl border-r border-white/10 flex flex-col h-screen fixed left-0 top-0 z-50 transition-all duration-300">
    <!-- Header -->
    <div class="h-24 flex items-center px-8 border-b border-white/5 relative overflow-hidden">
        <!-- Logo Text -->
        <div class="z-10">
            <div class="text-2xl font-black italic tracking-tighter bg-gradient-to-r from-white via-aviation-primary to-blue-400 bg-clip-text text-transparent transform -skew-x-6">
                SKY<span class="text-white">TURK</span>
            </div>
            <div class="text-[10px] text-slate-400 font-mono tracking-widest pl-1">AVIATION SYSTEM</div>
        </div>
        
        <!-- Decorative Glow -->
        <div class="absolute -right-6 -top-6 w-24 h-24 bg-aviation-primary/20 blur-3xl rounded-full"></div>
    </div>

    <nav class="flex-1 px-4 py-8 space-y-2 overflow-y-auto custom-scrollbar">
      <RouterLink 
        v-for="item in menuItems" 
        :key="item.path" 
        :to="item.path"
        class="flex items-center gap-3 px-4 py-3 rounded-xl transition-all duration-200 group relative overflow-hidden"
        :class="isActive(item.path) ? 'bg-aviation-primary/20 text-aviation-primary shadow-lg shadow-aviation-primary/10' : 'text-slate-400 hover:text-white hover:bg-white/5'"
      >
        <component :is="item.icon" class="w-5 h-5 transition-transform group-hover:scale-110" />
        <span class="font-medium tracking-wide text-sm">{{ item.name }}</span>
        
        <!-- Active Indicator -->
        <div v-if="isActive(item.path)" class="absolute left-0 top-1/2 -translate-y-1/2 w-1 h-6 bg-aviation-primary rounded-r-full shadow-[0_0_10px_2px_rgba(16,185,129,0.5)]"></div>
      </RouterLink>
    </nav>

    <div class="p-4 border-t border-white/5 bg-black/10">
      <button 
        @click="authStore.logout()" 
        class="w-full flex items-center gap-3 px-4 py-3 text-slate-400 hover:text-red-400 hover:bg-red-500/10 rounded-xl transition-all border border-transparent hover:border-red-500/20"
      >
        <LogOut class="w-5 h-5" />
        <span class="font-medium text-sm">Çıkış Yap</span>
      </button>
    </div>
  </aside>
</template>

<style scoped>
.custom-scrollbar::-webkit-scrollbar {
    width: 4px;
}
.custom-scrollbar::-webkit-scrollbar-track {
    background: transparent;
}
.custom-scrollbar::-webkit-scrollbar-thumb {
    background: rgba(255, 255, 255, 0.1);
    border-radius: 4px;
}
</style>
