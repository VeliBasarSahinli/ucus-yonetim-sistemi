<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue';
import { Search, AlertTriangle, CheckCircle, Info, Clock, RefreshCw, Pause, Play } from 'lucide-vue-next';
import api from '../services/api';

interface LogEntry {
  id: string;
  timestamp: string;
  level: 'INFO' | 'WARN' | 'ERROR' | 'SUCCESS';
  service: string;
  message: string;
  details?: string;
}

const logs = ref<LogEntry[]>([]);
const searchQuery = ref('');
const activeFilter = ref<'ALL' | 'ERROR'>('ALL');
const isLive = ref(true);
let pollingInterval: any = null;

// BUG-10 FIX: Derive log level from eventType instead of hardcoding INFO
const deriveLevel = (eventType: string): LogEntry['level'] => {
  if (!eventType) return 'INFO';
  const upper = eventType.toUpperCase();
  if (upper.includes('CANCELLED') || upper.includes('ERROR') || upper.includes('FAIL')) return 'ERROR';
  if (upper.includes('DELAYED') || upper.includes('WARN')) return 'WARN';
  if (upper.includes('CREATED') || upper.includes('ARRIVED') || upper.includes('SUCCESS')) return 'SUCCESS';
  return 'INFO';
};

const fetchLogs = async () => {
    try {
        const response = await api.get('/audit');
        const rawLogs = response.data;
        
        logs.value = rawLogs.map((log: any) => ({
            id: log.eventId || log.id?.toString() || '',
            timestamp: log.createdAt,
            level: deriveLevel(log.eventType),
            service: (log.producer || 'SYSTEM').toUpperCase(),
            message: `Event: ${log.eventType}`,
            details: log.payload
        }));
    } catch (err) {
        console.error("Failed to fetch logs:", err);
    }
};

const toggleLive = () => {
    isLive.value = !isLive.value;
    if (isLive.value) {
        fetchLogs();
        pollingInterval = setInterval(fetchLogs, 5000);
    } else {
        if (pollingInterval) clearInterval(pollingInterval);
    }
};

onMounted(() => {
    fetchLogs();
    pollingInterval = setInterval(fetchLogs, 5000);
});

onUnmounted(() => {
    if (pollingInterval) clearInterval(pollingInterval);
});

const getLevelColor = (level: string) => {
    switch(level) {
        case 'INFO': return 'text-blue-400';
        case 'SUCCESS': return 'text-green-400';
        case 'WARN': return 'text-yellow-400';
        case 'ERROR': return 'text-red-400';
        default: return 'text-slate-400';
    }
};

const getLevelIcon = (level: string) => {
    switch(level) {
        case 'INFO': return Info;
        case 'SUCCESS': return CheckCircle;
        case 'WARN': return AlertTriangle;
        case 'ERROR': return AlertTriangle;
        default: return Info;
    }
};

// UX-02 FIX: Convert to computed for efficient reactivity
const filteredLogs = computed(() => {
    const q = searchQuery.value.toLowerCase();
    return logs.value.filter(l => {
        const matchesFilter = activeFilter.value === 'ALL' || l.level === 'ERROR';
        const matchesSearch = !q || 
            l.message.toLowerCase().includes(q) || 
            l.id.toLowerCase().includes(q) ||
            l.service.toLowerCase().includes(q) ||
            (l.details && l.details.toLowerCase().includes(q));
        return matchesFilter && matchesSearch;
    });
});
</script>

<template>
  <div class="h-[calc(100vh-8rem)] flex flex-col gap-4 animate-fade-in text-xs md:text-sm font-mono">
    
    <!-- Controls -->
    <div class="flex justify-between items-center bg-aviation-panel/50 p-4 rounded-xl border border-white/5 backdrop-blur-sm">
        <div class="flex items-center gap-4">
            <h2 class="text-lg font-bold text-white font-sans">System Audit Logs</h2>
            <div class="h-4 w-px bg-white/10"></div>
            <div class="flex items-center gap-2">
                <span class="relative flex h-3 w-3">
                  <span v-if="isLive" class="animate-ping absolute inline-flex h-full w-full rounded-full bg-green-400 opacity-75"></span>
                  <span class="relative inline-flex rounded-full h-3 w-3" :class="isLive ? 'bg-green-500' : 'bg-slate-500'"></span>
                </span>
                <span class="text-slate-400">{{ isLive ? 'LIVE' : 'PAUSED' }}</span>
            </div>
        </div>

        <div class="flex items-center gap-3">
             <div class="relative group">
                <Search class="absolute left-3 top-1/2 -translate-y-1/2 text-slate-500 w-4 h-4 group-focus-within:text-aviation-primary transition-colors" />
                <!-- BUG-08 FIX: Updated placeholder text -->
                <input 
                    v-model="searchQuery"
                    type="text" 
                    placeholder="Etkinlik Ara..." 
                    class="w-64 bg-black/20 border border-white/10 rounded-lg py-2 pl-9 pr-4 text-white focus:outline-none focus:border-aviation-primary/50 transition-all font-sans"
                >
            </div>
            
            <div class="flex bg-black/20 rounded-lg p-1 border border-white/10">
                <button @click="activeFilter = 'ALL'" class="px-3 py-1 rounded-md transition-all" :class="activeFilter === 'ALL' ? 'bg-white/10 text-white' : 'text-slate-500 hover:text-slate-300'">ALL</button>
                <button @click="activeFilter = 'ERROR'" class="px-3 py-1 rounded-md transition-all flex items-center gap-2" :class="activeFilter === 'ERROR' ? 'bg-red-500/20 text-red-400' : 'text-slate-500 hover:text-slate-300'">
                    ERRORS
                </button>
            </div>

            <!-- BUG-07 FIX: Use imported Pause/Play components instead of string literals -->
            <button @click="toggleLive" class="p-2 rounded-lg border border-white/10 hover:bg-white/5 text-slate-400 hover:text-white transition-colors flex items-center">
                <Pause v-if="isLive" class="w-4 h-4" />
                <Play v-else class="w-4 h-4" />
                <span class="ml-2">{{ isLive ? 'Pause' : 'Resume' }}</span>
            </button>
            
             <button @click="fetchLogs" class="p-2 rounded-lg border border-white/10 hover:bg-white/5 text-slate-400 hover:text-white transition-colors" title="Refresh Logs">
                <RefreshCw class="w-4 h-4" />
            </button>
        </div>
    </div>

    <!-- Terminal Output -->
    <div class="flex-1 glass overflow-hidden flex flex-col relative bg-black/40">
        <div class="flex-1 overflow-y-auto p-4 space-y-1 custom-scrollbar">
            <transition-group name="list">
                <div 
                    v-for="log in filteredLogs" 
                    :key="log.id + log.timestamp"
                    class="flex gap-2 items-start py-1.5 px-2 hover:bg-white/5 rounded transition-colors group cursor-pointer border-l-2 border-transparent hover:border-white/10"
                >
                    <!-- Timestamp -->
                    <div class="text-slate-500 shrink-0 w-36 flex items-center gap-2">
                        <Clock class="w-3 h-3" />
                        {{ log?.timestamp?.split('T')[1]?.replace('Z','') || '--:--:--' }}
                    </div>

                    <!-- Level -->
                    <div class="w-20 shrink-0 font-bold flex items-center gap-1.5" :class="getLevelColor(log.level)">
                        <component :is="getLevelIcon(log.level)" class="w-3 h-3" />
                        {{ log.level }}
                    </div>

                    <!-- Service -->
                    <div class="w-24 shrink-0 text-slate-300 font-medium">
                        [{{ log.service }}]
                    </div>

                    <!-- Event ID -->
                    <div class="w-24 shrink-0 text-aviation-secondary select-all">
                        #{{ log.id }}
                    </div>

                    <!-- Message -->
                    <div class="flex-1 text-slate-300 group-hover:text-white transition-colors">
                        {{ log?.message }}
                         <span v-if="log?.details" class="ml-2 text-red-400/80 text-[10px] bg-red-500/10 px-1.5 py-0.5 rounded border border-red-500/20">{{ log.details }}</span>
                    </div>
                </div>
            </transition-group>
            
            <div v-if="logs.length === 0" class="h-full flex flex-col items-center justify-center text-slate-600">
                <div class="animate-pulse">Waiting for system events...</div>
            </div>
        </div>
        
        <!-- BUG-03 FIX: Replaced fake WebSocket status with accurate polling info -->
        <div class="p-2 bg-black/60 border-t border-white/10 text-[10px] text-slate-500 flex justify-between px-4">
            <div>{{ isLive ? 'Canlı mod: Her 5 saniyede güncelleniyor' : 'Duraklatıldı — yenileme için Resume\'a tıklayın' }}</div>
            <div>Gösterilen: {{ filteredLogs.length }} / {{ logs.length }} etkinlik</div>
        </div>
    </div>

  </div>
</template>

<style scoped>
.animate-fade-in {
  animation: fadeIn 0.5s ease-out;
}
@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

.list-enter-active,
.list-leave-active {
  transition: all 0.3s ease;
}
.list-enter-from,
.list-leave-to {
  opacity: 0;
  transform: translateX(-10px);
}

.custom-scrollbar::-webkit-scrollbar {
  width: 8px;
}
.custom-scrollbar::-webkit-scrollbar-track {
  background: rgba(0, 0, 0, 0.2);
}
.custom-scrollbar::-webkit-scrollbar-thumb {
  background: rgba(255, 255, 255, 0.1);
  border-radius: 4px;
}
.custom-scrollbar::-webkit-scrollbar-thumb:hover {
  background: rgba(255, 255, 255, 0.2);
}
</style>
