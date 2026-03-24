<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { X, AlertTriangle, AlertOctagon, Info, ArrowRight, RefreshCw } from 'lucide-vue-next';
import api from '../services/api';
import { useRouter } from 'vue-router';

// Props
const props = defineProps<{
  isOpen: boolean;
}>();

// Emits
const emit = defineEmits(['close']);

// Utils
const router = useRouter();

// State
const alerts = ref<any[]>([]);
const loading = ref(false);

const fetchAlerts = async () => {
    loading.value = true;
    try {
        const res = await api.get('/flights/alerts');
        alerts.value = res.data;
    } catch (e) {
        console.error("Alerts fetch failed", e);
    } finally {
        loading.value = false;
    }
};

const goToFlight = (flightId: number) => {
    emit('close');
    router.push({ name: 'flights', query: { highlight: flightId } });
};

const getSeverityColor = (severity: string) => {
    switch(severity) {
        case 'CRITICAL': return 'bg-red-500/10 text-red-400 border-red-500/20';
        case 'URGENT': return 'bg-orange-500/10 text-orange-400 border-orange-500/20';
        case 'WARNING': return 'bg-yellow-500/10 text-yellow-400 border-yellow-500/20';
        default: return 'bg-blue-500/10 text-blue-400 border-blue-500/20';
    }
};

const getIcon = (severity: string) => {
    switch(severity) {
        case 'CRITICAL': return AlertOctagon;
        case 'URGENT': return AlertTriangle;
        default: return Info;
    }
};

onMounted(() => {
    if (props.isOpen) fetchAlerts();
});

// Watch isOpen to refetch
import { watch } from 'vue';
watch(() => props.isOpen, (newVal) => {
    if (newVal) fetchAlerts();
});

</script>

<template>
  <div>
    <!-- Backdrop -->
    <div 
        v-if="isOpen" 
        class="fixed inset-0 bg-black/50 backdrop-blur-sm z-40 transition-opacity" 
        @click="emit('close')"
    ></div>

    <!-- Drawer -->
    <div 
        class="fixed top-0 right-0 h-full w-96 bg-[#0f172a] border-l border-white/10 z-50 transform transition-transform duration-300 ease-in-out shadow-2xl"
        :class="isOpen ? 'translate-x-0' : 'translate-x-full'"
    >
        <!-- Header -->
        <div class="flex items-center justify-between p-6 border-b border-white/5">
            <div>
                <h2 class="text-xl font-bold text-white flex items-center gap-2">
                    <AlertTriangle class="w-5 h-5 text-red-500" />
                    Operasyonel Uyarılar
                </h2>
                <p class="text-slate-400 text-sm mt-1">Sistemdeki anormallikler</p>
            </div>
            <button @click="emit('close')" class="p-2 hover:bg-white/5 rounded-full text-slate-400 hover:text-white transition-colors">
                <X class="w-5 h-5" />
            </button>
        </div>

        <!-- Content -->
        <div class="p-4 overflow-y-auto h-[calc(100vh-80px)] custom-scrollbar">
            
            <div v-if="loading" class="flex justify-center py-10">
                <RefreshCw class="w-8 h-8 text-aviation-primary animate-spin" />
            </div>

            <div v-else-if="alerts.length === 0" class="flex flex-col items-center justify-center py-20 text-slate-500">
                <CheckCircle class="w-12 h-12 mb-4 text-green-500/50" />
                <p>Sistemde aktif uyarı bulunmadı.</p>
                <p class="text-sm">Her şey yolunda!</p>
            </div>

            <div v-else class="space-y-4">
                <div v-for="alert in alerts" :key="alert.id" 
                    class="p-4 rounded-xl border transition-all hover:bg-white/5 cursor-pointer group"
                    :class="getSeverityColor(alert.severity)"
                    @click="goToFlight(alert.id)"
                >
                    <div class="flex justify-between items-start mb-2">
                        <div class="flex items-center gap-2">
                            <component :is="getIcon(alert.severity)" class="w-4 h-4" />
                            <span class="font-bold text-sm tracking-wide">{{ alert.severity }}</span>
                        </div>
                        <span class="text-xs opacity-70 font-mono">{{ new Date(alert.timestamp).toLocaleTimeString([], {hour:'2-digit', minute:'2-digit'}) }}</span>
                    </div>
                    
                    <h4 class="text-white font-bold mb-1">{{ alert.flightNumber }}</h4>
                    <p class="text-sm opacity-90 leading-relaxed">{{ alert.message }}</p>

                    <div class="mt-3 flex items-center text-xs font-medium opacity-0 group-hover:opacity-100 transition-opacity">
                        Uçuş detayına git <ArrowRight class="w-3 h-3 ml-1" />
                    </div>
                </div>
            </div>

        </div>

        <!-- Footer -->
    </div>
  </div>
</template>
