<script setup lang="ts">
import { ref, onMounted, onUnmounted, watch } from 'vue';
import * as echarts from 'echarts';
import api from '../services/api';
import { PieChart, BarChart, Calendar, AlertTriangle, XCircle, Download } from 'lucide-vue-next';
import { useToast } from '../composables/useToast';

const loading = ref(true);
const stats = ref<any>(null);
const activeTab = ref<'overview' | 'daily' | 'delays' | 'cancellations'>('overview');

// Report Data
const dailyFlights = ref<any[]>([]);
const delayedFlights = ref<any[]>([]);
const cancelledFlights = ref<any[]>([]);
const selectedDate = ref(new Date().toISOString().split('T')[0]);

// Date Raconst stats = ref<any>(null);
// Date range removed for "General Status" view - defaults handled by backend
const startDate = ref('');
const endDate = ref('');

const airlineChartRef = ref<HTMLElement | null>(null);
const statusChartRef = ref<HTMLElement | null>(null);
const leaderboardChartRef = ref<HTMLElement | null>(null);

const fetchStats = async () => {
    try {
        const response = await api.get(`/audit/reports/stats?startDate=${startDate.value}&endDate=${endDate.value}`);
        stats.value = response.data;
        setTimeout(() => renderCharts(), 100);
    } catch (e) {
        console.error('Stats load failed', e);
    }
};

const fetchDailyList = async () => {
    loading.value = true;
    try {
        const response = await api.get(`/audit/reports/daily-list?date=${selectedDate.value}`);
        dailyFlights.value = response.data;
    } catch (e) {
        console.error('Daily list failed', e);
    } finally {
        loading.value = false;
    }
};

const fetchDelays = async () => {
    loading.value = true;
    try {
        const response = await api.get('/audit/reports/delays');
        delayedFlights.value = response.data;
    } catch (e) {
        console.error('Delays failed', e);
    } finally {
        loading.value = false;
    }
};

const fetchCancellations = async () => {
    loading.value = true;
    try {
        const response = await api.get('/audit/reports/cancellations');
        cancelledFlights.value = response.data;
    } catch (e) {
        console.error('Cancellations failed', e);
    } finally {
        loading.value = false;
    }
};

// BUG-05 FIX: Implement CSV export
const { showSuccess, showWarning } = useToast();

// UX-08 FIX: Escape CSV cell values to prevent formula injection
const escapeCSV = (value: any): string => {
    if (value == null) return '';
    const str = String(value);
    // If the value contains comma, quote, newline, or starts with =, +, -, @, wrap in quotes
    if (/[,"\n\r]/.test(str) || /^[=+\-@]/.test(str)) {
        return '"' + str.replace(/"/g, '""') + '"';
    }
    return str;
};

const downloadCSV = () => {
    if (dailyFlights.value.length === 0) {
        showWarning('İndirilecek veri yok. Lütfen önce bir tarih seçin.');
        return;
    }

    const headers = ['Uçuş No', 'Tip', 'Kalkış', 'Varış', 'Planlanan', 'Durum'];
    const rows = dailyFlights.value.map((f: any) => [
        escapeCSV(f.flightNumber),
        escapeCSV(f.flightType),
        escapeCSV(f.originAirport),
        escapeCSV(f.destinationAirport),
        escapeCSV(f.departureTime ? new Date(f.departureTime).toLocaleString('tr-TR') : '-'),
        escapeCSV(f.status)
    ]);

    const csvContent = [headers, ...rows].map(row => row.join(',')).join('\n');
    const blob = new Blob([`\uFEFF${csvContent}`], { type: 'text/csv;charset=utf-8;' });
    const url = URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.href = url;
    link.download = `ucus-rapor-${selectedDate.value}.csv`;
    link.click();
    URL.revokeObjectURL(url);
    showSuccess(`${rows.length} uçuş raporu indirildi.`);
};

// Initial Data Load based on Tab
watch(activeTab, (newTab) => {
    if (newTab === 'overview') {
        if (!stats.value) modalFetch(fetchStats);
        else setTimeout(() => renderCharts(), 100); // Re-render charts if tab switched
    } else if (newTab === 'daily') {
        fetchDailyList();
    } else if (newTab === 'delays') {
        fetchDelays();
    } else if (newTab === 'cancellations') {
        fetchCancellations();
    }
});

const modalFetch = async (fn: () => Promise<void>) => {
    loading.value = true;
    await fn();
    loading.value = false;
};

const renderCharts = () => {
    if (!stats.value || activeTab.value !== 'overview') return;

    // 1. Airline Distribution (Pie)
    if (airlineChartRef.value && stats.value.airlines) {
        if (echarts.getInstanceByDom(airlineChartRef.value)) echarts.getInstanceByDom(airlineChartRef.value)?.dispose();
        const chart = echarts.init(airlineChartRef.value);
        const data = Object.entries(stats.value.airlines).map(([name, value]) => ({ name, value }));
        
        chart.setOption({
            backgroundColor: 'transparent',
            tooltip: { trigger: 'item' },
            legend: { top: '5%', left: 'center', textStyle: { color: '#94a3b8' } },
            series: [{
                name: 'Havayolu Dağılımı',
                type: 'pie',
                radius: ['40%', '70%'],
                itemStyle: { borderRadius: 10, borderColor: '#1e293b', borderWidth: 2 },
                label: { show: false },
                data: data
            }]
        });
    }

    // 2. Status Distribution (Bar)
    if (statusChartRef.value && stats.value.statuses) {
        if (echarts.getInstanceByDom(statusChartRef.value)) echarts.getInstanceByDom(statusChartRef.value)?.dispose();
        const chart = echarts.init(statusChartRef.value);
        const categories = Object.keys(stats.value.statuses);
        const data = Object.values(stats.value.statuses);

        chart.setOption({
            backgroundColor: 'transparent',
            tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
            grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
            xAxis: { type: 'category', data: categories, axisLabel: { color: '#94a3b8' } },
            yAxis: { type: 'value', splitLine: { lineStyle: { color: '#334155' } } },
            series: [{
                data: data,
                type: 'bar',
                itemStyle: { color: '#3b82f6', borderRadius: [4, 4, 0, 0] }
            }]
        });
    }
    
    // 3. Performance Leaderboard (Bar Chart)
    if (leaderboardChartRef.value && stats.value.airlinePerformance) {
        if (echarts.getInstanceByDom(leaderboardChartRef.value)) echarts.getInstanceByDom(leaderboardChartRef.value)?.dispose();
        const chart = echarts.init(leaderboardChartRef.value);

        // Sort by OTP (Best to Worst)
        const data = [...stats.value.airlinePerformance].sort((a: any, b: any) => a.otp - b.otp);
        const categories = data.map((d: any) => d.airline);
        const values = data.map((d: any) => d.otp);

        chart.setOption({
            backgroundColor: 'transparent',
            tooltip: {
                trigger: 'axis',
                axisPointer: { type: 'shadow' },
                formatter: '{b}: %{c} Başarı'
            },
            grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
            xAxis: {
                type: 'value',
                max: 100,
                splitLine: { lineStyle: { color: '#334155' } },
                axisLabel: { color: '#94a3b8', formatter: '%{value}' }
            },
            yAxis: {
                type: 'category',
                data: categories,
                axisLabel: { color: '#fff', fontWeight: 'bold' }
            },
            series: [{
                type: 'bar',
                data: values,
                label: { show: true, position: 'right', formatter: '%{c}', color: '#fff' },
                itemStyle: {
                    color: (params: any) => {
                        const val = params.value;
                        if (val >= 90) return '#10b981';
                        if (val >= 75) return '#f59e0b';
                        return '#ef4444';
                    },
                    borderRadius: [0, 4, 4, 0]
                }
            }]
        });
    }
};

const formatDate = (dateStr: string) => {
    if(!dateStr) return '-';
    return new Date(dateStr).toLocaleString('tr-TR');
}

onMounted(() => {
    modalFetch(fetchStats);
});

// FEAT-03 FIX: Dispose all ECharts instances on unmount to prevent memory leaks
onUnmounted(() => {
    [airlineChartRef, statusChartRef, leaderboardChartRef].forEach(chartRef => {
        if (chartRef.value) {
            const instance = echarts.getInstanceByDom(chartRef.value);
            if (instance) instance.dispose();
        }
    });
});
</script>

<template>
  <div class="space-y-6 animate-fade-in pb-10">
    <div class="flex items-center justify-between">
        <div>
            <h2 class="text-xl font-bold text-white">Sistem Raporları</h2>
            <p class="text-slate-400 text-sm">Denetim logları ve arşiv verileri üzerinden analizler</p>
        </div>
        
        <!-- Tabs -->
        <div class="flex bg-black/20 p-1 rounded-xl border border-white/5">
            <button @click="activeTab = 'overview'" :class="activeTab === 'overview' ? 'bg-aviation-primary text-white shadow-lg' : 'text-slate-400 hover:text-white'" class="px-4 py-2 rounded-lg text-sm font-medium transition-all">Genel Özet</button>
            <button @click="activeTab = 'daily'" :class="activeTab === 'daily' ? 'bg-aviation-primary text-white shadow-lg' : 'text-slate-400 hover:text-white'" class="px-4 py-2 rounded-lg text-sm font-medium transition-all">Günlük Liste</button>
            <button @click="activeTab = 'delays'" :class="activeTab === 'delays' ? 'bg-aviation-primary text-white shadow-lg' : 'text-slate-400 hover:text-white'" class="px-4 py-2 rounded-lg text-sm font-medium transition-all">Rötarlar</button>
            <button @click="activeTab = 'cancellations'" :class="activeTab === 'cancellations' ? 'bg-aviation-primary text-white shadow-lg' : 'text-slate-400 hover:text-white'" class="px-4 py-2 rounded-lg text-sm font-medium transition-all">İptaller</button>
        </div>
    </div>

    <!-- Content Area -->
    <div v-if="loading" class="flex justify-center py-20">
        <div class="animate-spin w-8 h-8 border-4 border-aviation-primary border-t-transparent rounded-full"></div>
    </div>

    <!-- Tab: OVERVIEW -->
    <div v-else-if="activeTab === 'overview'" class="grid grid-cols-1 md:grid-cols-2 gap-6 animate-fade-in">
        <div v-if="!stats" class="col-span-2 text-center text-slate-400 py-10">Veri bulunamadı.</div>
        <template v-else>
             <!-- Airline Chart -->
            <div class="glass p-6">
                <h3 class="text-lg font-bold text-white mb-4 flex items-center gap-2">
                    <PieChart class="w-5 h-5 text-purple-400" />
                    Havayolu Dağılımı
                </h3>
                <div ref="airlineChartRef" class="w-full h-[300px]"></div>
            </div>

            <!-- Status Chart -->
            <div class="glass p-6">
                <h3 class="text-lg font-bold text-white mb-4 flex items-center gap-2">
                    <BarChart class="w-5 h-5 text-blue-400" />
                    Uçuş Durum Analizi
                </h3>
                <div ref="statusChartRef" class="w-full h-[300px]"></div>
            </div>

            <!-- Airline Status Cards -->
            <div class="md:col-span-2 grid grid-cols-2 md:grid-cols-4 lg:grid-cols-6 gap-4">
                <div v-for="airline in stats.airlinePerformance" :key="airline.airline" 
                     class="glass p-4 flex flex-col items-center justify-center relative overflow-hidden group hover:bg-white/5 transition-all">
                    <!-- High Level Status Indicator (Background Glow) -->
                    <div class="absolute inset-0 opacity-10"
                         :class="{
                             'bg-emerald-500': airline.otp >= 90,
                             'bg-amber-500': airline.otp >= 75 && airline.otp < 90,
                             'bg-red-500': airline.otp < 75
                         }"></div>
                    
                    <h3 class="text-2xl font-black text-white mb-1 z-10">{{ airline.airline }}</h3>
                    <div class="text-xs text-indigo-300 font-mono mb-2 z-10">{{ airline.total }} UÇUŞ</div>
                    
                    <!-- Health Bar -->
                    <div class="w-full bg-slate-700 h-1.5 rounded-full mt-2 overflow-hidden z-10">
                        <div class="h-full rounded-full"
                             :style="{ width: `${airline.otp}%` }"
                             :class="{
                                 'bg-emerald-400': airline.otp >= 90,
                                 'bg-amber-400': airline.otp >= 75 && airline.otp < 90,
                                 'bg-red-400': airline.otp < 75
                             }"></div>
                    </div>
                    <div class="flex justify-between w-full mt-1 text-[10px] text-slate-400 z-10">
                        <span>OTP: %{{ airline.otp }}</span>
                        <span v-if="airline.issues > 0" class="text-red-400 font-bold">⚠️ {{ airline.issues }}</span>
                    </div>
                </div>
            </div>

            <!-- Performance Leaderboard -->
            <div class="glass p-6 md:col-span-2">
                <div class="flex items-center justify-between mb-4">
                    <h3 class="text-lg font-bold text-white flex items-center gap-2">
                        <BarChart class="w-5 h-5 text-indigo-400" />
                        Performans Liderlik Tablosu (OTP %)
                    </h3>
                </div>
                <div ref="leaderboardChartRef" class="w-full h-[400px]"></div>
            </div>
        </template>
    </div>

    <!-- Tab: DAILY LIST -->
    <div v-else-if="activeTab === 'daily'" class="space-y-4 animate-fade-in">
        <div class="flex items-center gap-4 bg-black/20 p-4 rounded-xl border border-white/5">
            <Calendar class="w-5 h-5 text-aviation-primary" />
            <span class="text-slate-300 font-medium">Tarih Seç:</span>
            <input type="date" v-model="selectedDate" @change="fetchDailyList" class="bg-black/40 border border-white/10 rounded-lg px-3 py-1.5 text-white focus:outline-none focus:border-aviation-primary">
            <div class="ml-auto">
                <button @click="downloadCSV" class="btn-secondary text-xs flex items-center gap-2">
                    <Download class="w-4 h-4" /> CSV İndir
                </button>
            </div>
        </div>

        <div class="glass overflow-hidden">
            <table class="w-full text-left text-sm text-slate-300">
                <thead class="bg-white/5 text-white font-medium uppercase text-xs">
                    <tr>
                        <th class="p-4">Uçuş No</th>
                        <th class="p-4">Tip</th>
                        <th class="p-4">Kalkış</th>
                        <th class="p-4">Varış</th>
                        <th class="p-4">Planlanan</th>
                        <th class="p-4">Durum</th>
                    </tr>
                </thead>
                <tbody class="divide-y divide-white/5">
                    <tr v-for="f in dailyFlights" :key="f.id" class="hover:bg-white/5 transition-colors">
                        <td class="p-4 font-bold text-white">{{ f.flightNumber }}</td>
                        <td class="p-4">{{ f.flightType }}</td>
                        <td class="p-4">{{ f.originAirport }}</td>
                        <td class="p-4">{{ f.destinationAirport }}</td>
                        <td class="p-4">{{ formatDate(f.departureTime) }}</td>
                        <td class="p-4">
                            <span class="px-2 py-1 rounded text-xs font-bold bg-white/10">{{ f.status }}</span>
                        </td>
                    </tr>
                    <tr v-if="dailyFlights.length === 0">
                        <td colspan="6" class="p-8 text-center text-slate-500">Bu tarihte uçuş bulunamadı.</td>
                    </tr>
                </tbody>
            </table>
        </div>
    </div>

    <!-- Tab: DELAYS -->
    <div v-else-if="activeTab === 'delays'" class="animate-fade-in">
        <div class="glass overflow-hidden">
            <div class="p-4 border-b border-white/5 flex justify-between items-center">
                <h3 class="font-bold text-white flex items-center gap-2">
                    <AlertTriangle class="w-5 h-5 text-yellow-500" />
                    Rötar Yapan Uçuşlar
                </h3>
            </div>
            <table class="w-full text-left text-sm text-slate-300">
                <thead class="bg-white/5 text-white font-medium uppercase text-xs">
                    <tr>
                        <th class="p-4">Uçuş No</th>
                        <th class="p-4">Havayolu</th>
                        <th class="p-4">Güzergah</th>
                        <th class="p-4">Planlanan</th>
                        <th class="p-4">Durum</th>
                    </tr>
                </thead>
                <tbody class="divide-y divide-white/5">
                    <tr v-for="f in delayedFlights" :key="f.id" class="hover:bg-white/5 transition-colors">
                        <td class="p-4 font-bold text-white">{{ f.flightNumber }}</td>
                        <td class="p-4">{{ f.airlineCode }}</td>
                        <td class="p-4">{{ f.originAirport }} -> {{ f.destinationAirport }}</td>
                        <td class="p-4">{{ formatDate(f.departureTime) }}</td>
                        <td class="p-4">
                            <span class="px-2 py-1 rounded text-xs font-bold bg-yellow-500/20 text-yellow-400 border border-yellow-500/30">GECİKMELİ</span>
                        </td>
                    </tr>
                    <tr v-if="delayedFlights.length === 0">
                        <td colspan="5" class="p-8 text-center text-slate-500">Kayıtlı rötar bulunmuyor.</td>
                    </tr>
                </tbody>
            </table>
        </div>
    </div>

    <!-- Tab: CANCELLATIONS -->
    <div v-else-if="activeTab === 'cancellations'" class="animate-fade-in">
        <div class="glass overflow-hidden">
             <div class="p-4 border-b border-white/5 flex justify-between items-center">
                <h3 class="font-bold text-white flex items-center gap-2">
                    <XCircle class="w-5 h-5 text-red-500" />
                    İptal Edilen Uçuşlar
                </h3>
            </div>
            <table class="w-full text-left text-sm text-slate-300">
                <thead class="bg-white/5 text-white font-medium uppercase text-xs">
                    <tr>
                        <th class="p-4">Uçuş No</th>
                        <th class="p-4">Havayolu</th>
                        <th class="p-4">Güzergah</th>
                        <th class="p-4">Planlanan</th>
                        <th class="p-4">Durum</th>
                    </tr>
                </thead>
                <tbody class="divide-y divide-white/5">
                    <tr v-for="f in cancelledFlights" :key="f.id" class="hover:bg-white/5 transition-colors">
                        <td class="p-4 font-bold text-white">{{ f.flightNumber }}</td>
                        <td class="p-4">{{ f.airlineCode }}</td>
                        <td class="p-4">{{ f.originAirport }} -> {{ f.destinationAirport }}</td>
                        <td class="p-4">{{ formatDate(f.departureTime) }}</td>
                        <td class="p-4">
                            <span class="px-2 py-1 rounded text-xs font-bold bg-red-500/20 text-red-400 border border-red-500/30">İPTAL</span>
                        </td>
                    </tr>
                     <tr v-if="cancelledFlights.length === 0">
                        <td colspan="5" class="p-8 text-center text-slate-500">İptal edilen uçuş bulunmuyor.</td>
                    </tr>
                </tbody>
            </table>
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
</style>
