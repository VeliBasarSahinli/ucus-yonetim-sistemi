<script setup lang="ts">
import { computed } from 'vue';
import { useRoute } from 'vue-router';
import Sidebar from '../components/Sidebar.vue';
import { useAuthStore } from '../stores/auth';

const route = useRoute();

const authStore = useAuthStore();

const avatarInitials = computed(() => {
  const name = authStore.user?.username || '';
  if (!name) return '??';
  return name.slice(0, 2).toUpperCase();
});

// UX-05: Turkish page title mapping
const pageTitleMap: Record<string, string> = {
  dashboard: 'Gösterge Paneli',
  flights: 'Uçuş Yönetimi',
  reference: 'Referans Veriler',
  reports: 'Sistem Raporları',
  logs: 'Denetim Logları',
};

const pageTitle = computed(() => {
  const routeName = route.name?.toString() || '';
  return pageTitleMap[routeName] || routeName.toUpperCase();
});
</script>

<template>
  <div class="min-h-screen bg-aviation-bg text-aviation-text flex">
    <Sidebar />
    
    <main class="flex-1 ml-64 p-8 transition-all duration-300">
      <!-- Top Bar / Breadcrumb Area can go here -->
      <header class="flex justify-between items-center mb-8">
        <div>
          <h1 class="text-2xl font-bold tracking-tight text-white mb-1">
            {{ pageTitle }}
          </h1>
          <p class="text-slate-400 text-sm">Uçuş Operasyon Yönetimi</p>
        </div>
        
        <div class="flex items-center gap-4">
          <div class="h-10 w-10 rounded-full bg-aviation-panel border border-white/10 flex items-center justify-center text-aviation-primary font-bold">
            {{ avatarInitials }}
          </div>
        </div>
      </header>
      
      <!-- Dynamic Content -->
      <RouterView v-slot="{ Component }">
        <Transition 
          enter-active-class="transition ease-out duration-300" 
          enter-from-class="opacity-0 translate-y-4" 
          enter-to-class="opacity-100 translate-y-0" 
          leave-active-class="transition ease-in duration-200" 
          leave-from-class="opacity-100 translate-y-0" 
          leave-to-class="opacity-0 -translate-y-4"
          mode="out-in"
        >
          <component :is="Component" />
        </Transition>
      </RouterView>
    </main>
  </div>
</template>
