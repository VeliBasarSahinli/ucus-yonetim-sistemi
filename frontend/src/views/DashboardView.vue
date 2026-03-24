<script setup lang="ts">
import { ref, onMounted, onUnmounted, computed, watch } from 'vue';
import * as echarts from 'echarts';
import { Plane, AlertTriangle, CheckCircle, Clock, ChevronLeft, ChevronRight, Calendar } from 'lucide-vue-next';
import api from '../services/api';
import { useFlightStore } from '../stores/flight';
import type { Flight, FlightStats } from '../types';
import AlertDrawer from '../components/AlertDrawer.vue';

const flightStore = useFlightStore();

// Stats State
const totalFlights = ref(0);
const onTimeRate = ref(0);
const delayRate = ref(0);
const activeAlerts = ref(0);
const recentActivities = ref<any[]>([]);
const isAlertDrawerOpen = ref(false);

// Chart State
const chartRef = ref<HTMLElement | null>(null);
let chartInstance: echarts.ECharts | null = null;
let resizeHandler: (() => void) | null = null;
const selectedDate = ref(new Date()); // Defaults to today

// Computed Stats for Display
const stats = computed(() => [
  { title: 'Toplam Uçuş', value: totalFlights.value.toString(), icon: Plane, color: 'text-blue-400' },
  { title: 'Zamanında Kalkış', value: `%${onTimeRate.value.toFixed(1)}`, icon: CheckCircle, color: 'text-green-400' },
  { title: 'Rötar Oranı', value: `%${delayRate.value.toFixed(1)}`, icon: Clock, color: 'text-yellow-400' },
  { title: 'Aktif Uyarılar', value: activeAlerts.value.toString(), icon: AlertTriangle, color: 'text-red-400' },
]);

const formatDate = (date: Date) => {
    return date.toISOString().split('T')[0];
};

const getWeekRange = (date: Date) => {
    const start = new Date(date);
    const end = new Date(date);
    end.setDate(end.getDate() + 6);
    return `${start.toLocaleDateString('tr-TR', { month: 'short', day: 'numeric' })} - ${end.toLocaleDateString('tr-TR', { month: 'short', day: 'numeric' })}`;
};

const changeWeek = (days: number) => {
    const newDate = new Date(selectedDate.value);
    newDate.setDate(newDate.getDate() + days);
    selectedDate.value = newDate;
};

const fetchDashboardData = async () => {
  try {
    // 1. Fetch Stats from Backend
    await flightStore.fetchDashboardStats();
    const serverStats = flightStore.dashboardStats;

    if (serverStats) {
        totalFlights.value = serverStats.total || 0;
        
        const delayed = serverStats.delayed || 0;
        const onTime = serverStats.onTime || 0;

        activeAlerts.value = delayed;

        if (totalFlights.value > 0) {
            delayRate.value = (delayed / totalFlights.value) * 100;
            onTimeRate.value = (onTime / totalFlights.value) * 100;
        }
    }

    // 2. Fetch Recent Flights (LIFO - Sort by ID DESC or Date DESC from backend)
    // We request a larger size to ensure we get enough recent ones, or backend should sort by ID DESC by default
    const response = await api.get('/flights', { params: { page: 0, size: 20, sort: 'id,desc' } });
    const flights = response.data.content || response.data || [];

    // Client-side sort just in case, though backend sort is preferred
    // Assuming higher ID is newer
    const sortedFlights = flights.sort((a: Flight, b: Flight) => (b.id || 0) - (a.id || 0));

    const statusMessages: Record<string, string> = {
      'SCHEDULED': 'planlandı',
      'BOARDING': 'kapı açıldı',
      'DEPARTED': 'kalkış yaptı',
      'ARRIVED': 'iniş yaptı',
      'COMPLETED': 'tamamlandı',
      'DELAYED': 'ertelendi',
      'CANCELLED': 'iptal edildi',
      'ON_TIME': 'zamanında'
    };

    recentActivities.value = sortedFlights.map((f: Flight) => ({
      flightNumber: f.flightNumber,
      message: `${f.originAirport} -> ${f.destinationAirport} ${statusMessages[f.status] || 'durumu güncellendi.'}`,
      time: new Date(f.departureTime).toLocaleTimeString('tr-TR', { hour: '2-digit', minute: '2-digit' }),
      status: f.status
    }));

    // 3. Fetch Weekly Stats for Chart
    const dateStr = formatDate(selectedDate.value);
    const statsResponse = await api.get<FlightStats[]>('/flights/stats/weekly', { params: { date: dateStr } });
    const weeklyStats = statsResponse.data;
    
    // Process Chart Data
    const chartData = {
        dates: [] as string[],
        total: [] as number[],
        scheduled: [] as number[],
        completed: [] as number[],
        delayed: [] as number[]
    };

    // Generate 7 days labels starting from selectedDate
    for (let i = 0; i < 7; i++) {
        const d = new Date(selectedDate.value);
        d.setDate(d.getDate() + i);
        const dateKey = d.toISOString().split('T')[0]; // YYYY-MM-DD
        const displayLabel = d.toLocaleDateString('tr-TR', { day: 'numeric', month: 'short' });

        chartData.dates.push(displayLabel);
        
        // Find stat for this day
        const dayStat = weeklyStats.find((s: any) => s.flightDate === dateKey);
        
        if (dayStat) {
            chartData.total.push(dayStat.count || 0);
            chartData.scheduled.push(dayStat.scheduledCount || 0);
            // Completed also includes ON_TIME usually, dependent on backend mapping
             chartData.completed.push(dayStat.completedCount || 0);
             chartData.delayed.push(dayStat.delayedCount || 0);
        } else {
            chartData.total.push(0);
            chartData.scheduled.push(0);
            chartData.completed.push(0);
             chartData.delayed.push(0);
        }
    }

    if (chartRef.value) {
      if (chartInstance) chartInstance.dispose();
      chartInstance = echarts.init(chartRef.value);
      
      const option = {
        backgroundColor: 'transparent',
        tooltip: {
          trigger: 'axis',
          backgroundColor: 'rgba(15, 23, 42, 0.9)',
          borderColor: '#334155',
          textStyle: { color: '#cbd5e1' },
          axisPointer: { type: 'cross' }
        },
        legend: {
            data: ['Toplam', 'Planlanan', 'Tamamlanan', 'Rötar'],
            textStyle: { color: '#94a3b8' },
            bottom: 0
        },
        grid: { left: '3%', right: '4%', bottom: '10%', top: '5%', containLabel: true },
        xAxis: {
          type: 'category',
          boundaryGap: false,
          data: chartData.dates,
          axisLine: { lineStyle: { color: '#475569' } },
          axisLabel: { color: '#94a3b8' }
        },
        yAxis: {
          type: 'value',
          splitLine: { lineStyle: { color: '#1e293b' } },
          axisLabel: { color: '#94a3b8' }
        },
        series: [
          {
            name: 'Toplam',
            type: 'line',
            smooth: true,
            symbol: 'none',
             lineStyle: { width: 1, type: 'dashed' },
            itemStyle: { color: '#64748b' }, // State Gray
            data: chartData.total
          },
          {
            name: 'Planlanan',
            type: 'line',
            smooth: true,
            symbol: 'circle',
            symbolSize: 6,
            itemStyle: { color: '#3b82f6' }, // Blue
            areaStyle: {
                color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                    { offset: 0, color: 'rgba(59, 130, 246, 0.3)' },
                    { offset: 1, color: 'rgba(59, 130, 246, 0.0)' }
                ])
            },
            data: chartData.scheduled
          },
           {
            name: 'Tamamlanan',
            type: 'line',
            smooth: true,
            symbol: 'circle',
            symbolSize: 6,
            itemStyle: { color: '#10b981' }, // Green
            data: chartData.completed
          },
          {
            name: 'Rötar',
            type: 'line',
            smooth: true,
            symbol: 'circle',
            symbolSize: 6,
            itemStyle: { color: '#f59e0b' }, // Yellow/Orange
            data: chartData.delayed
          }
        ]
      };
      chartInstance.setOption(option);
      
      resizeHandler = () => chartInstance?.resize();
      window.addEventListener('resize', resizeHandler);
    }

  } catch (error) {
    console.error('Dashboard data fetch failed:', error);
  }
};

onMounted(async () => {
  await fetchDashboardData();
});

// Watch for date changes
watch(selectedDate, () => {
    fetchDashboardData();
});

onUnmounted(() => {
  if (resizeHandler) {
    window.removeEventListener('resize', resizeHandler);
  }
  if (chartInstance) {
    chartInstance.dispose();
    chartInstance = null;
  }
});
</script>

<template>
  <div class="space-y-6 animate-fade-in pb-10">
    <!-- Stats Grid -->
    <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
      <div 
        v-for="(stat, index) in stats" 
        :key="index"
        class="glass p-6 relative overflow-hidden group hover:-translate-y-1 transition-transform duration-300"
        :class="{ 'cursor-pointer hover:border-red-500/30': stat.title === 'Aktif Uyarılar' }"
        @click="stat.title === 'Aktif Uyarılar' ? isAlertDrawerOpen = true : null"
      >
        <div class="flex justify-between items-start">
          <div>
            <p class="text-slate-400 text-sm font-medium">{{ stat.title }}</p>
            <h3 class="text-3xl font-bold text-white mt-2">{{ stat.value }}</h3>
          </div>
          <div class="p-3 bg-white/5 rounded-xl group-hover:bg-white/10 transition-colors">
            <component :is="stat.icon" class="w-6 h-6" :class="stat.color" />
          </div>
        </div>
        
        <!-- Decoration -->
        <div class="absolute -right-6 -bottom-6 w-24 h-24 bg-gradient-to-br from-white/5 to-transparent rounded-full blur-2xl group-hover:bg-white/10 transition-colors"></div>
      </div>
    </div>

    <!-- Main Chart Section -->
    <div class="grid grid-cols-1 lg:grid-cols-3 gap-6">
      <!-- Line Chart -->
      <div class="lg:col-span-2 glass p-6 flex flex-col">
        <div class="flex justify-between items-center mb-6">
          <div class="flex items-center gap-4">
              <h3 class="text-lg font-bold text-white">Haftalık Uçuş Trafiği</h3>
              <div class="text-sm text-slate-400 bg-white/5 px-3 py-1 rounded-full flex items-center gap-2">
                 <Calendar class="w-3 h-3" />
                 {{ getWeekRange(selectedDate) }}
              </div>
          </div>
          
          <!-- Date Controls -->
          <div class="flex gap-2">
            <button @click="changeWeek(-7)" class="p-1.5 rounded-lg bg-white/5 hover:bg-white/10 text-white transition-colors" title="Önceki Hafta">
                <ChevronLeft class="w-5 h-5" />
            </button>
            <button @click="selectedDate = new Date()" class="px-3 py-1.5 text-xs font-medium rounded-lg bg-aviation-primary text-white hover:bg-aviation-primary/80 transition-colors">
                Bu Hafta
            </button>
            <button @click="changeWeek(7)" class="p-1.5 rounded-lg bg-white/5 hover:bg-white/10 text-white transition-colors" title="Sonraki Hafta">
                <ChevronRight class="w-5 h-5" />
            </button>
          </div>
        </div>
        <div ref="chartRef" class="w-full h-[350px]"></div>
      </div>

      <!-- Live Activities / Recent Alerts -->
      <div class="glass p-0 flex flex-col h-[450px]">
        <div class="p-6 border-b border-white/5 bg-white/5">
            <h3 class="text-lg font-bold text-white">Son Aktiviteler</h3>
            <p class="text-xs text-slate-400 mt-1">Sistemdeki son uçuş hareketleri (Canlı)</p>
        </div>
        
        <!-- Scrollable Area -->
        <div class="flex-1 overflow-y-auto p-4 space-y-3 custom-scrollbar">
          <div v-for="(activity, i) in recentActivities" :key="i" class="flex items-center gap-4 p-3 rounded-xl hover:bg-white/5 transition-colors cursor-pointer border border-transparent hover:border-white/5 bg-black/20">
            <div class="w-10 h-10 shrink-0 rounded-full bg-blue-500/10 flex items-center justify-center border border-blue-500/20">
              <Plane class="w-5 h-5 text-blue-400" />
            </div>
            <div class="flex-1 min-w-0">
              <div class="flex justify-between items-center mb-1">
                  <span class="text-sm font-bold text-white truncate">{{ activity.flightNumber }}</span>
                  <span class="text-[10px] text-slate-500 bg-white/5 px-1.5 py-0.5 rounded">{{ activity.time }}</span>
              </div>
              <p class="text-xs text-slate-300 truncate" :title="activity.message">{{ activity.message }}</p>
            </div>
            <div class="w-2 h-2 shrink-0 rounded-full shadow-[0_0_8px_rgba(255,255,255,0.2)]" 
                :class="{
                    'bg-red-500': activity.status === 'CANCELLED',
                    'bg-yellow-500': activity.status === 'DELAYED',
                    'bg-blue-500': activity.status === 'SCHEDULED' || activity.status === 'BOARDING',
                    'bg-green-500': activity.status === 'COMPLETED' || activity.status === 'ARRIVED' || activity.status === 'DEPARTED' || activity.status === 'ON_TIME'
                }"></div>
          </div>
          
          <div v-if="recentActivities.length === 0" class="flex flex-col items-center justify-center h-full text-slate-500 gap-2">
            <Clock class="w-8 h-8 opacity-20" />
            <p class="text-sm">Henüz aktivite yok.</p>
          </div>
        </div>
      </div>
    </div>


    <!-- Alert Drawer -->
    <AlertDrawer :is-open="isAlertDrawerOpen" @close="isAlertDrawerOpen = false" />
  </div>
</template>
