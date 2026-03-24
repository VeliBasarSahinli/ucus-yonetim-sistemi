<script setup lang="ts">
import { ref, onMounted, computed, reactive } from 'vue';
import { useReferenceStore } from '../stores/reference';
import { useAuthStore } from '../stores/auth';
import { storeToRefs } from 'pinia';
import { Plus, Search, Trash2, Edit2, Plane, MapPin, Box, X, Tag } from 'lucide-vue-next';
import type { Airline, Station, Aircraft, FlightType } from '../types';
import { useToast } from '../composables/useToast';

const { showSuccess, showError } = useToast();

const refStore = useReferenceStore();
const { airlines, stations, aircraft, flightTypes, routes, loadingStates } = storeToRefs(refStore);

const authStore = useAuthStore();
const canWrite = computed(() => authStore.hasRole('ADMIN') || authStore.hasRole('MANAGER'));

const activeTab = ref<'airline' | 'station' | 'aircraft' | 'flightType'>('airline');
const searchQuery = ref('');

// Computed loading per active tab — 1.4 FIX
const isLoading = computed(() => {
  const map: Record<string, boolean> = {
    airline: loadingStates.value.airlines,
    station: loadingStates.value.stations,
    aircraft: loadingStates.value.aircraft,
    flightType: loadingStates.value.flightTypes
  };
  return map[activeTab.value] || false;
});

// Modal State
const showModal = ref(false);
const isEditing = ref(false);
const editingId = ref<number | null>(null);

// Dynamic Form Data
const formData = reactive<any>({});
const errors = reactive<any>({});

onMounted(() => {
  if (airlines.value.length === 0) refStore.fetchAirlines().catch(() => {});
  if (stations.value.length === 0) refStore.fetchStations().catch(() => {});
  if (aircraft.value.length === 0) refStore.fetchAircraft().catch(() => {});
  if (flightTypes.value.length === 0) refStore.fetchFlightTypes().catch(() => {});
  if (routes.value.length === 0) refStore.fetchRoutes().catch(() => {});
});

const resetForm = () => {
    // Clear all keys
    Object.keys(formData).forEach(key => delete formData[key]);
    
    // Set default keys based on tab
    if (activeTab.value === 'airline') {
        Object.assign(formData, { iata: '', name: '', icao: '', country: '', isActive: true });
    } else if (activeTab.value === 'station') {
        Object.assign(formData, { iata: '', name: '', city: '', country: '', latitude: 0, longitude: 0, icao: '', isActive: true });
    } else if (activeTab.value === 'aircraft') {
        Object.assign(formData, { typeCode: '', manufacturer: '', model: '', capacity: 0, isActive: true });
    } else if (activeTab.value === 'flightType') {
        Object.assign(formData, { code: '', description: '' });
    }
    // Clear errors
    Object.keys(errors).forEach(key => delete errors[key]);
};

const openCreateModal = () => {
    isEditing.value = false;
    editingId.value = null;
    resetForm();
    showModal.value = true;
};

const openEditModal = (item: any) => {
    isEditing.value = true;
    editingId.value = item.id;
    Object.assign(formData, item);
    // Clear errors
    Object.keys(errors).forEach(key => delete errors[key]);
    showModal.value = true;
};

const validateForm = () => {
    Object.keys(errors).forEach(key => delete errors[key]);
    let isValid = true;

    if (activeTab.value === 'airline') {
        if (!formData.iata || formData.iata.length !== 2) { errors.iata = 'IATA 2 karakter olmalı'; isValid = false; }
        if (!formData.icao || formData.icao.length !== 3) { errors.icao = 'ICAO 3 karakter olmalı'; isValid = false; }
        if (!formData.name) { errors.name = 'İsim gerekli'; isValid = false; }
        if (!formData.country) { errors.country = 'Ülke gerekli'; isValid = false; }
    } else if (activeTab.value === 'station') {
        if (!formData.iata || formData.iata.length !== 3) { errors.iata = 'IATA 3 karakter olmalı'; isValid = false; }
        if (formData.icao && formData.icao.length !== 4) { errors.icao = 'ICAO 4 karakter olmalı'; isValid = false; }
        if (!formData.name) { errors.name = 'İsim gerekli'; isValid = false; }
        if (!formData.city) { errors.city = 'Şehir gerekli'; isValid = false; }
        if (!formData.country) { errors.country = 'Ülke gerekli'; isValid = false; }
    } else if (activeTab.value === 'aircraft') {
        if (!formData.typeCode) { errors.typeCode = 'Tip Kodu gerekli'; isValid = false; }
        if (!formData.model) { errors.model = 'Model gerekli'; isValid = false; }
        if (!formData.manufacturer) { errors.manufacturer = 'Üretici gerekli'; isValid = false; }
        if (!formData.capacity || formData.capacity <= 0) { errors.capacity = 'Geçerli kapasite giriniz'; isValid = false; }
    } else if (activeTab.value === 'flightType') {
        if (!formData.code || formData.code.length > 2) { errors.code = 'Kod 1-2 karakter olmalı'; isValid = false; }
        if (!formData.description) { errors.description = 'Açıklama gerekli'; isValid = false; }
    }
    return isValid;
};

const handleSubmit = async () => {
    if (!validateForm()) return;

    try {
        if (activeTab.value === 'airline') {
            if (isEditing.value && editingId.value) await refStore.updateAirline(editingId.value, formData as Airline);
            else await refStore.createAirline(formData as Airline);
        } else if (activeTab.value === 'station') {
            if (isEditing.value && editingId.value) await refStore.updateStation(editingId.value, formData as Station);
            else await refStore.createStation(formData as Station);
        } else if (activeTab.value === 'aircraft') {
            if (isEditing.value && editingId.value) await refStore.updateAircraft(editingId.value, formData as Aircraft);
            else await refStore.createAircraft(formData as Aircraft);
        } else if (activeTab.value === 'flightType') {
            if (isEditing.value && editingId.value) await refStore.updateFlightType(editingId.value, formData as FlightType);
            else await refStore.createFlightType(formData as FlightType);
        }
        showModal.value = false;
        resetForm();
        showSuccess(isEditing.value ? 'Kayıt güncellendi.' : 'Yeni kayıt eklendi.');
    } catch (e: any) {
        // 1.3 FIX: Show error via toast system
        showError(e.response?.data?.message || e.message || 'Hata oluştu');
    }
};

// UX-01: Delete confirmation state
const deleteConfirm = ref<{ show: boolean; id: number | null; name: string }>({ show: false, id: null, name: '' });

const showDeleteConfirm = (id: number, name: string) => {
    deleteConfirm.value = { show: true, id, name };
};

const confirmDelete = async () => {
    if (!deleteConfirm.value.id) return;
    try {
        if (activeTab.value === 'airline') await refStore.deleteAirline(deleteConfirm.value.id);
        else if (activeTab.value === 'station') await refStore.deleteStation(deleteConfirm.value.id);
        else if (activeTab.value === 'aircraft') await refStore.deleteAircraft(deleteConfirm.value.id);
        else if (activeTab.value === 'flightType') await refStore.deleteFlightType(deleteConfirm.value.id);
        showSuccess('Kayıt silindi.');
    } catch (e: any) {
        showError(e.response?.data?.message || e.message || 'Silinemedi');
    } finally {
        deleteConfirm.value = { show: false, id: null, name: '' };
    }
};

// Filtered Lists (Separate for Type Safety)
const filteredAirlines = computed(() => {
    if (activeTab.value !== 'airline') return [];
    const q = searchQuery.value.toLowerCase();
    return airlines.value.filter(x => (x.name || '').toLowerCase().includes(q) || (x.iata || '').toLowerCase().includes(q));
});

const filteredStations = computed(() => {
     if (activeTab.value !== 'station') return [];
    const q = searchQuery.value.toLowerCase();
    return stations.value.filter(x => (x.city || '').toLowerCase().includes(q) || (x.iata || '').toLowerCase().includes(q));
});

const filteredAircraft = computed(() => {
     if (activeTab.value !== 'aircraft') return [];
    const q = searchQuery.value.toLowerCase();
    return aircraft.value.filter(x => (x.model || '').toLowerCase().includes(q) || (x.typeCode || '').toLowerCase().includes(q));
});

const filteredFlightTypes = computed(() => {
    if (activeTab.value !== 'flightType') return [];
    const q = searchQuery.value.toLowerCase();
    return flightTypes.value.filter(x => (x.code || '').toLowerCase().includes(q) || (x.description || '').toLowerCase().includes(q));
});

</script>

<template>
  <div class="space-y-6 animate-fade-in pb-20">
    <!-- Header & Controls -->
    <div class="flex flex-col md:flex-row justify-between items-start md:items-center gap-4">
      
      <!-- Tabs -->
      <div class="flex p-1 bg-aviation-panel/50 backdrop-blur-sm rounded-xl border border-white/5 relative z-10 flex-wrap">
        <button 
          @click="activeTab = 'airline'; searchQuery = ''"
          class="flex items-center gap-2 px-5 py-2.5 rounded-lg text-sm font-medium transition-all duration-300"
          :class="activeTab === 'airline' ? 'bg-aviation-primary text-white shadow-lg shadow-aviation-primary/20' : 'text-slate-400 hover:text-white hover:bg-white/5'"
        >
          <Plane class="w-4 h-4" />
          Havayolları
        </button>
        <button 
          @click="activeTab = 'station'; searchQuery = ''"
          class="flex items-center gap-2 px-5 py-2.5 rounded-lg text-sm font-medium transition-all duration-300"
          :class="activeTab === 'station' ? 'bg-aviation-primary text-white shadow-lg shadow-aviation-primary/20' : 'text-slate-400 hover:text-white hover:bg-white/5'"
        >
          <MapPin class="w-4 h-4" />
          İstasyonlar
        </button>
        <button 
          @click="activeTab = 'aircraft'; searchQuery = ''"
          class="flex items-center gap-2 px-5 py-2.5 rounded-lg text-sm font-medium transition-all duration-300"
          :class="activeTab === 'aircraft' ? 'bg-aviation-primary text-white shadow-lg shadow-aviation-primary/20' : 'text-slate-400 hover:text-white hover:bg-white/5'"
        >
          <Box class="w-4 h-4" />
          Uçak Tipleri
        </button>
        <button 
          @click="activeTab = 'flightType'; searchQuery = ''"
          class="flex items-center gap-2 px-5 py-2.5 rounded-lg text-sm font-medium transition-all duration-300"
          :class="activeTab === 'flightType' ? 'bg-aviation-primary text-white shadow-lg shadow-aviation-primary/20' : 'text-slate-400 hover:text-white hover:bg-white/5'"
        >
          <Tag class="w-4 h-4" />
          Uçuş Tipleri
        </button>
      </div>

      <!-- Actions -->
      <div class="flex items-center gap-3 w-full md:w-auto">
        <div class="relative flex-1 md:flex-none md:w-64 group">
          <Search class="absolute left-3 top-1/2 -translate-y-1/2 text-slate-500 w-4 h-4 group-focus-within:text-aviation-primary transition-colors" />
          <input 
            v-model="searchQuery"
            type="text" 
            placeholder="Ara..." 
            class="w-full bg-aviation-panel/50 border border-white/10 rounded-xl py-2.5 pl-10 pr-4 text-sm text-white focus:outline-none focus:border-aviation-primary/50 transition-all"
          >
        </div>
        <button v-if="canWrite" @click="openCreateModal" class="bg-aviation-primary hover:bg-aviation-primary-hover text-white px-4 py-2.5 rounded-xl text-sm font-medium flex items-center gap-2 transition-all shadow-lg shadow-aviation-primary/20">
          <Plus class="w-4 h-4" />
          <span>Yeni Ekle</span>
        </button>
      </div>
    </div>

    <!-- Content Area -->
    <div class="glass min-h-[500px] relative overflow-hidden">
      
      <!-- Loading State — 1.4 FIX: Uses per-entity loading -->
      <div v-if="isLoading" class="absolute inset-0 flex items-center justify-center bg-black/50 z-10 backdrop-blur-sm">
        <div class="animate-spin w-10 h-10 border-4 border-aviation-primary border-t-transparent rounded-full"></div>
      </div>

      <!-- Airlines Table -->
      <div v-if="activeTab === 'airline'" class="overflow-x-auto">
        <table class="w-full text-left border-collapse">
          <thead>
            <tr class="text-slate-400 text-xs uppercase tracking-wider border-b border-white/10">
              <th class="p-6 font-medium">IATA / ICAO</th>
              <th class="p-6 font-medium">Havayolu İsmi</th>
               <th class="p-6 font-medium text-right">İşlemler</th>
            </tr>
          </thead>
          <tbody class="divide-y divide-white/5">
            <tr v-for="airline in filteredAirlines" :key="airline.id" class="group hover:bg-white/5 transition-colors">
              <td class="p-6 text-white font-bold">{{ airline.iata }} / <span class="text-slate-500 font-normal">{{ airline.icao }}</span></td>
              <td class="p-6 text-white font-medium">{{ airline.name }}</td>
              <td class="p-6 text-right flex justify-end gap-2">
                 <button v-if="canWrite" @click="openEditModal(airline)" class="p-2 hover:bg-white/10 rounded-lg text-slate-400 hover:text-blue-400">
                    <Edit2 class="w-4 h-4" />
                 </button>
                 <button v-if="canWrite" @click="showDeleteConfirm(airline.id!, airline.name)" class="p-2 hover:bg-white/10 rounded-lg text-slate-400 hover:text-red-400">
                    <Trash2 class="w-4 h-4" />
                 </button>
              </td>
            </tr>
          </tbody>
        </table>
        <div v-if="filteredAirlines.length === 0" class="p-8 text-center text-slate-500">Sonuç bulunamadı.</div>
      </div>

      <!-- Stations Table -->
      <div v-if="activeTab === 'station'" class="overflow-x-auto">
        <table class="w-full text-left border-collapse">
          <thead>
            <tr class="text-slate-400 text-xs uppercase tracking-wider border-b border-white/10">
              <th class="p-6 font-medium">IATA</th>
              <th class="p-6 font-medium">Havalimanı</th>
              <th class="p-6 font-medium">Şehir / Ülke</th>
              <th class="p-6 font-medium text-right">İşlemler</th>
            </tr>
          </thead>
          <tbody class="divide-y divide-white/5">
            <tr v-for="station in filteredStations" :key="station.id" class="group hover:bg-white/5 transition-colors">
              <td class="p-6 text-white font-bold font-mono">{{ station.iata }}</td>
              <td class="p-6 text-white font-medium">{{ station.name }}</td>
              <td class="p-6 text-slate-300">{{ station.city }}, {{ station.country }}</td>
               <td class="p-6 text-right flex justify-end gap-2">
                 <button v-if="canWrite" @click="openEditModal(station)" class="p-2 hover:bg-white/10 rounded-lg text-slate-400 hover:text-blue-400">
                    <Edit2 class="w-4 h-4" />
                 </button>
                 <button v-if="canWrite" @click="showDeleteConfirm(station.id!, station.name)" class="p-2 hover:bg-white/10 rounded-lg text-slate-400 hover:text-red-400">
                    <Trash2 class="w-4 h-4" />
                 </button>
              </td>
            </tr>
          </tbody>
        </table>
        <div v-if="filteredStations.length === 0" class="p-8 text-center text-slate-500">Sonuç bulunamadı.</div>
      </div>

      <!-- Aircraft Table -->
       <div v-if="activeTab === 'aircraft'" class="overflow-x-auto">
        <table class="w-full text-left border-collapse">
          <thead>
            <tr class="text-slate-400 text-xs uppercase tracking-wider border-b border-white/10">
              <th class="p-6 font-medium">Tip Kodu</th>
              <th class="p-6 font-medium">Model</th>
              <th class="p-6 font-medium">Üretici</th>
              <th class="p-6 font-medium">Kapasite</th>
              <th class="p-6 font-medium text-right">İşlemler</th>
            </tr>
          </thead>
          <tbody class="divide-y divide-white/5">
            <tr v-for="ac in filteredAircraft" :key="ac.id" class="group hover:bg-white/5 transition-colors">
              <td class="p-6 text-aviation-primary font-bold font-mono">{{ ac.typeCode }}</td>
              <td class="p-6 text-white font-medium">{{ ac.model || '-' }}</td>
              <td class="p-6 text-slate-300">{{ ac.manufacturer }}</td>
              <td class="p-6 text-slate-300">{{ ac.capacity }} Koltuk</td>
               <td class="p-6 text-right flex justify-end gap-2">
                 <button v-if="canWrite" @click="openEditModal(ac)" class="p-2 hover:bg-white/10 rounded-lg text-slate-400 hover:text-blue-400">
                    <Edit2 class="w-4 h-4" />
                 </button>
                 <button v-if="canWrite" @click="showDeleteConfirm(ac.id!, ac.model || ac.typeCode)" class="p-2 hover:bg-white/10 rounded-lg text-slate-400 hover:text-red-400">
                    <Trash2 class="w-4 h-4" />
                 </button>
              </td>
            </tr>
          </tbody>
        </table>
        <div v-if="filteredAircraft.length === 0" class="p-8 text-center text-slate-500">Sonuç bulunamadı.</div>
      </div>

      <!-- Flight Types Table — NEW 1.1 -->
      <div v-if="activeTab === 'flightType'" class="overflow-x-auto">
        <table class="w-full text-left border-collapse">
          <thead>
            <tr class="text-slate-400 text-xs uppercase tracking-wider border-b border-white/10">
              <th class="p-6 font-medium">Kod</th>
              <th class="p-6 font-medium">Açıklama</th>
              <th class="p-6 font-medium text-right">İşlemler</th>
            </tr>
          </thead>
          <tbody class="divide-y divide-white/5">
            <tr v-for="ft in filteredFlightTypes" :key="ft.id" class="group hover:bg-white/5 transition-colors">
              <td class="p-6 text-aviation-primary font-bold font-mono text-lg">{{ ft.code }}</td>
              <td class="p-6 text-white font-medium">{{ ft.description }}</td>
              <td class="p-6 text-right flex justify-end gap-2">
                 <button v-if="canWrite" @click="openEditModal(ft)" class="p-2 hover:bg-white/10 rounded-lg text-slate-400 hover:text-blue-400">
                    <Edit2 class="w-4 h-4" />
                 </button>
                 <button v-if="canWrite" @click="showDeleteConfirm(ft.id!, ft.code + ' - ' + ft.description)" class="p-2 hover:bg-white/10 rounded-lg text-slate-400 hover:text-red-400">
                    <Trash2 class="w-4 h-4" />
                 </button>
              </td>
            </tr>
          </tbody>
        </table>
        <div v-if="filteredFlightTypes.length === 0" class="p-8 text-center text-slate-500">Sonuç bulunamadı.</div>
      </div>

    </div>
    
    <!-- Dynamic Modal -->
    <div v-if="showModal" class="fixed inset-0 z-50 flex items-center justify-center p-4">
        <div class="absolute inset-0 bg-black/60 backdrop-blur-sm" @click="showModal = false"></div>
        <div class="glass w-full max-w-lg relative z-10 animate-fade-in p-8">
            <button @click="showModal = false" class="absolute right-4 top-4 text-slate-400 hover:text-white">
                <X class="w-6 h-6" />
            </button>
            <h3 class="text-xl font-bold text-white mb-6">
                {{ isEditing ? 'Kaydı Düzenle' : 'Yeni Kayıt Ekle' }}
            </h3>
            
            <form @submit.prevent="handleSubmit" class="space-y-4">
                <!-- Airline Fields -->
                <div v-if="activeTab === 'airline'" class="space-y-4">
                    <div class="grid grid-cols-2 gap-4">
                        <div>
                            <label class="text-xs text-slate-400 block mb-1">IATA Kodu</label>
                            <input v-model="formData.iata" type="text" maxlength="2" class="bg-black/20 border border-white/10 rounded-xl py-2 px-3 text-white focus:border-aviation-primary/50 focus:outline-none transition-colors w-full uppercase" :class="{'border-red-500': errors.iata}">
                            <span v-if="errors.iata" class="text-red-400 text-xs">{{ errors.iata }}</span>
                        </div>
                        <div>
                            <label class="text-xs text-slate-400 block mb-1">ICAO Kodu</label>
                            <input v-model="formData.icao" type="text" maxlength="3" class="bg-black/20 border border-white/10 rounded-xl py-2 px-3 text-white focus:border-aviation-primary/50 focus:outline-none transition-colors w-full uppercase" :class="{'border-red-500': errors.icao}">
                            <span v-if="errors.icao" class="text-red-400 text-xs">{{ errors.icao }}</span>
                        </div>
                    </div>
                     <div>
                        <label class="text-xs text-slate-400 block mb-1">Havayolu İsmi</label>
                        <input v-model="formData.name" type="text" class="bg-black/20 border border-white/10 rounded-xl py-2 px-3 text-white focus:border-aviation-primary/50 focus:outline-none transition-colors w-full" :class="{'border-red-500': errors.name}">
                        <span v-if="errors.name" class="text-red-400 text-xs">{{ errors.name }}</span>
                    </div>
                     <div>
                        <label class="text-xs text-slate-400 block mb-1">Ülke</label>
                        <input v-model="formData.country" type="text" class="bg-black/20 border border-white/10 rounded-xl py-2 px-3 text-white focus:border-aviation-primary/50 focus:outline-none transition-colors w-full" :class="{'border-red-500': errors.country}">
                         <span v-if="errors.country" class="text-red-400 text-xs">{{ errors.country }}</span>
                    </div>
                </div>

                <!-- Station Fields -->
                 <div v-if="activeTab === 'station'" class="space-y-4">
                    <div class="grid grid-cols-2 gap-4">
                        <div>
                            <label class="text-xs text-slate-400 block mb-1">IATA Kodu</label>
                            <input v-model="formData.iata" type="text" maxlength="3" class="bg-black/20 border border-white/10 rounded-xl py-2 px-3 text-white focus:border-aviation-primary/50 focus:outline-none transition-colors w-full uppercase" :class="{'border-red-500': errors.iata}">
                             <span v-if="errors.iata" class="text-red-400 text-xs">{{ errors.iata }}</span>
                        </div>
                         <div>
                            <label class="text-xs text-slate-400 block mb-1">ICAO Kodu</label>
                            <input v-model="formData.icao" type="text" maxlength="4" class="bg-black/20 border border-white/10 rounded-xl py-2 px-3 text-white focus:border-aviation-primary/50 focus:outline-none transition-colors w-full uppercase" :class="{'border-red-500': errors.icao}">
                             <span v-if="errors.icao" class="text-red-400 text-xs">{{ errors.icao }}</span>
                        </div>
                    </div>
                     <div>
                        <label class="text-xs text-slate-400 block mb-1">İstasyon İsmi</label>
                        <input v-model="formData.name" type="text" class="bg-black/20 border border-white/10 rounded-xl py-2 px-3 text-white focus:border-aviation-primary/50 focus:outline-none transition-colors w-full" :class="{'border-red-500': errors.name}">
                         <span v-if="errors.name" class="text-red-400 text-xs">{{ errors.name }}</span>
                    </div>
                    <div class="grid grid-cols-2 gap-4">
                         <div>
                            <label class="text-xs text-slate-400 block mb-1">Şehir</label>
                            <input v-model="formData.city" type="text" class="bg-black/20 border border-white/10 rounded-xl py-2 px-3 text-white focus:border-aviation-primary/50 focus:outline-none transition-colors w-full" :class="{'border-red-500': errors.city}">
                             <span v-if="errors.city" class="text-red-400 text-xs">{{ errors.city }}</span>
                        </div>
                         <div>
                            <label class="text-xs text-slate-400 block mb-1">Ülke</label>
                            <input v-model="formData.country" type="text" class="bg-black/20 border border-white/10 rounded-xl py-2 px-3 text-white focus:border-aviation-primary/50 focus:outline-none transition-colors w-full" :class="{'border-red-500': errors.country}">
                             <span v-if="errors.country" class="text-red-400 text-xs">{{ errors.country }}</span>
                        </div>
                    </div>
                </div>

                <!-- Aircraft Fields -->
                <div v-if="activeTab === 'aircraft'" class="space-y-4">
                     <div>
                        <label class="text-xs text-slate-400 block mb-1">Tip Kodu</label>
                        <input v-model="formData.typeCode" type="text" class="bg-black/20 border border-white/10 rounded-xl py-2 px-3 text-white focus:border-aviation-primary/50 focus:outline-none transition-colors w-full uppercase" :class="{'border-red-500': errors.typeCode}">
                         <span v-if="errors.typeCode" class="text-red-400 text-xs">{{ errors.typeCode }}</span>
                    </div>
                     <div>
                        <label class="text-xs text-slate-400 block mb-1">Model</label>
                        <input v-model="formData.model" type="text" class="bg-black/20 border border-white/10 rounded-xl py-2 px-3 text-white focus:border-aviation-primary/50 focus:outline-none transition-colors w-full" :class="{'border-red-500': errors.model}">
                         <span v-if="errors.model" class="text-red-400 text-xs">{{ errors.model }}</span>
                    </div>
                    <div>
                        <label class="text-xs text-slate-400 block mb-1">Üretici</label>
                        <input v-model="formData.manufacturer" type="text" class="bg-black/20 border border-white/10 rounded-xl py-2 px-3 text-white focus:border-aviation-primary/50 focus:outline-none transition-colors w-full" :class="{'border-red-500': errors.manufacturer}">
                         <span v-if="errors.manufacturer" class="text-red-400 text-xs">{{ errors.manufacturer }}</span>
                    </div>
                     <div>
                        <label class="text-xs text-slate-400 block mb-1">Kapasite</label>
                        <input v-model="formData.capacity" type="number" class="bg-black/20 border border-white/10 rounded-xl py-2 px-3 text-white focus:border-aviation-primary/50 focus:outline-none transition-colors w-full" :class="{'border-red-500': errors.capacity}">
                         <span v-if="errors.capacity" class="text-red-400 text-xs">{{ errors.capacity }}</span>
                    </div>
                </div>

                <!-- Flight Type Fields — NEW 1.1 -->
                <div v-if="activeTab === 'flightType'" class="space-y-4">
                    <div>
                        <label class="text-xs text-slate-400 block mb-1">Tip Kodu (1-2 karakter)</label>
                        <input v-model="formData.code" type="text" maxlength="2" class="bg-black/20 border border-white/10 rounded-xl py-2 px-3 text-white focus:border-aviation-primary/50 focus:outline-none transition-colors w-full uppercase" :class="{'border-red-500': errors.code}">
                        <span v-if="errors.code" class="text-red-400 text-xs">{{ errors.code }}</span>
                    </div>
                    <div>
                        <label class="text-xs text-slate-400 block mb-1">Açıklama</label>
                        <input v-model="formData.description" type="text" placeholder="Ör: Tarifeli Sefer, Kargo, Charter" class="bg-black/20 border border-white/10 rounded-xl py-2 px-3 text-white focus:border-aviation-primary/50 focus:outline-none transition-colors w-full" :class="{'border-red-500': errors.description}">
                        <span v-if="errors.description" class="text-red-400 text-xs">{{ errors.description }}</span>
                    </div>
                </div>

                <div class="pt-4 flex justify-end gap-3">
                    <button type="button" @click="showModal = false" class="px-4 py-2 text-slate-300 hover:bg-white/5 rounded-lg">İptal</button>
                    <button type="submit" class="bg-aviation-primary text-white px-6 py-2 rounded-lg font-medium hover:bg-aviation-primary-hover shadow-lg">
                        {{ isEditing ? 'Güncelle' : 'Kaydet' }}
                    </button>
                </div>
            </form>
        </div>
    </div>
    <!-- UX-01: Delete Confirmation Dialog -->
    <div v-if="deleteConfirm.show" class="fixed inset-0 z-[60] flex items-center justify-center p-4">
        <div class="absolute inset-0 bg-black/70 backdrop-blur-sm" @click="deleteConfirm.show = false"></div>
        <div class="glass w-full max-w-sm relative z-10 animate-fade-in p-6 text-center">
            <div class="w-14 h-14 rounded-full bg-red-500/20 flex items-center justify-center mx-auto mb-4">
                <Trash2 class="w-7 h-7 text-red-400" />
            </div>
            <h3 class="text-lg font-bold text-white mb-2">Kaydı Sil</h3>
            <p class="text-slate-400 text-sm mb-6">
                <span class="text-white font-bold">{{ deleteConfirm.name }}</span> kaydını silmek istediğinize emin misiniz?
            </p>
            <div class="flex gap-3 justify-center">
                <button @click="deleteConfirm.show = false" class="px-5 py-2 rounded-xl text-slate-300 hover:bg-white/5 border border-white/10 transition-colors">İptal</button>
                <button @click="confirmDelete" class="px-5 py-2 rounded-xl bg-red-500 hover:bg-red-600 text-white font-medium shadow-lg shadow-red-500/20 transition-all">Evet, Sil</button>
            </div>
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
