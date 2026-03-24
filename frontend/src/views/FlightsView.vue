<script setup lang="ts">
import { ref, onMounted, computed } from 'vue';
import { useFlightStore } from '../stores/flight';
import { useReferenceStore } from '../stores/reference';
import { useAuthStore } from '../stores/auth';
import { storeToRefs } from 'pinia';
import { Plus, Upload, Plane, AlertCircle, Check, X, Trash2, ArrowRight, Calendar } from 'lucide-vue-next';
import { useToast } from '../composables/useToast';

const authStore = useAuthStore();
const canWrite = computed(() => authStore.hasRole('ADMIN') || authStore.hasRole('MANAGER'));
const canDelete = computed(() => authStore.hasRole('ADMIN'));

const flightStore = useFlightStore();
const refStore = useReferenceStore();
const { flights, loading } = storeToRefs(flightStore);
const { airlines, stations, aircraft, flightTypes } = storeToRefs(refStore);
const { showSuccess, showError } = useToast();

const showModal = ref(false);
const modalMode = ref<'create' | 'upload' | 'edit'>('create');
const currentEditingId = ref<number | null>(null);
const uploadFile = ref<File | null>(null);
const uploadStatus = ref<'idle' | 'uploading' | 'success' | 'error'>('idle');

// Form Data for Manual Entry
const formData = ref({
  flightNumber: '',
  airlineCode: '',
  originAirport: '',
  destinationAirport: '',
  departureTime: '',
  arrivalTime: '',
  flightDate: '',
  flightType: '',
  aircraftType: '',
  status: 'SCHEDULED'
});

const formDates = ref({
  depDate: '', depTime: '',
  arrDate: '', arrTime: ''
});

const handleFlightNumberInput = (e: Event) => {
    const input = e.target as HTMLInputElement;
    let val = input.value.toUpperCase().replace(/[^A-Z0-9]/g, '');
    formData.value.flightNumber = val;
    input.value = val;
};

// Validations
const errors = ref<Record<string, string>>({});

const validateForm = () => {
    errors.value = {};
    let isValid = true;

    // Flight Number
    if (!formData.value.flightNumber) {
        errors.value.flightNumber = 'Uçuş numarası zorunlu';
        isValid = false;
    } else if (!/^[A-Z]{2}\d{1,4}$/.test(formData.value.flightNumber)) {
        errors.value.flightNumber = 'Geçersiz format (Örn: TK1234)';
        isValid = false;
    }

    // Required dropdowns
    if (!formData.value.airlineCode) {
        errors.value.airlineCode = 'Havayolu seçimi zorunlu';
        isValid = false;
    }
    if (!formData.value.originAirport) {
        errors.value.originAirport = 'Kalkış meydanı zorunlu';
        isValid = false;
    }
    if (!formData.value.destinationAirport) {
        errors.value.destinationAirport = 'Varış meydanı zorunlu';
        isValid = false;
    }
    if (!formData.value.aircraftType) {
        errors.value.aircraftType = 'Uçak tipi zorunlu';
        isValid = false;
    }

    // Combine Date/Times
    if (!formDates.value.depDate || !formDates.value.depTime) {
        errors.value.departureTime = 'Tarih ve saat zorunlu';
        isValid = false;
    } else {
        formData.value.departureTime = `${formDates.value.depDate}T${formDates.value.depTime}:00Z`;
        formData.value.flightDate = formDates.value.depDate;
    }

    if (!formDates.value.arrDate || !formDates.value.arrTime) {
        errors.value.arrivalTime = 'Tarih ve saat zorunlu';
        isValid = false;
    } else {
        formData.value.arrivalTime = `${formDates.value.arrDate}T${formDates.value.arrTime}:00Z`;
    }
    
    // Cross-field checks
    if (formData.value.originAirport && formData.value.destinationAirport && formData.value.originAirport === formData.value.destinationAirport) {
        errors.value.destinationAirport = 'Kalkış ve Varış meydanı aynı olamaz.';
        isValid = false;
    }

    if (isValid && new Date(formData.value.arrivalTime) <= new Date(formData.value.departureTime)) {
        errors.value.arrivalTime = 'Varış saati, kalkıştan sonra olmalıdır.';
        isValid = false;
    }

    return isValid;
}

const resetForm = () => {
    formData.value = { 
        flightNumber: '', airlineCode: '', originAirport: '', destinationAirport: '', 
        departureTime: '', arrivalTime: '', flightDate: '', flightType: 'J', aircraftType: '',
        status: 'SCHEDULED'
    };
    formDates.value = { depDate: '', depTime: '', arrDate: '', arrTime: '' };
    errors.value = {};
    currentEditingId.value = null;
};

const handleSubmit = async () => {
  if (!validateForm()) return;

  try {
    if (modalMode.value === 'edit' && currentEditingId.value) {
        await flightStore.updateFlight(currentEditingId.value, formData.value as any);
        showSuccess('Uçuş başarıyla güncellendi.');
    } else {
        await flightStore.createFlight(formData.value as any);
        showSuccess('Uçuş başarıyla oluşturuldu.');
    }
    
    showModal.value = false;
    resetForm();
  } catch (e: any) {
    // BUG-14 FIX: Replace alert() with toast
    const msg = e.response?.data?.detail || e.response?.data?.message || e.userMessage || e.message || 'Bir hata oluştu';
    showError(msg);
  }
};

const openCreateModal = () => {
    modalMode.value = 'create';
    resetForm();
    showModal.value = true;
};

const editFlight = (flight: any) => {
    modalMode.value = 'edit';
    currentEditingId.value = flight.id;
    
    formData.value = {
        flightNumber: flight.flightNumber,
        airlineCode: flight.airlineCode,
        originAirport: flight.originAirport,
        destinationAirport: flight.destinationAirport,
        departureTime: flight.departureTime,
        arrivalTime: flight.arrivalTime,
        flightDate: flight.flightDate,
        flightType: flight.flightType,
        aircraftType: flight.aircraftType,
        status: flight.status
    };
    
    if (flight.departureTime && flight.arrivalTime) {
        const dep = new Date(flight.departureTime);
        const arr = new Date(flight.arrivalTime);
        
        if (!isNaN(dep.getTime()) && !isNaN(arr.getTime())) {
            const depParts = dep.toISOString().split('T');
            const arrParts = arr.toISOString().split('T');
            
            formDates.value = {
                depDate: depParts[0] || '',
                depTime: (depParts[1] || '').slice(0, 5),
                arrDate: arrParts[0] || '',
                arrTime: (arrParts[1] || '').slice(0, 5)
            };
        }
    }
    
    showModal.value = true;
};

const handleFileUpload = async () => {
    if (!uploadFile.value) return;
    uploadStatus.value = 'uploading';
    try {
        await flightStore.uploadBulkFlights(uploadFile.value);
        uploadStatus.value = 'success';
        showSuccess('Uçuşlar başarıyla yüklendi.');
        setTimeout(() => { showModal.value = false; uploadStatus.value = 'idle'; }, 2000);
    } catch (e) {
        uploadStatus.value = 'error';
        showError('Toplu yükleme sırasında hata oluştu.');
    }
}

const onFileChange = (e: Event) => {
    const target = e.target as HTMLInputElement;
    if (target.files && target.files.length > 0) {
        const file = target.files[0];
        if (file) {
            uploadFile.value = file;
             handleFileUpload();
        }
    }
}


onMounted(() => {
  flightStore.fetchFlights();
  if (airlines.value.length === 0) refStore.fetchAirlines();
  if (stations.value.length === 0) refStore.fetchStations();
  if (aircraft.value.length === 0) refStore.fetchAircraft();
  if (flightTypes.value.length === 0) refStore.fetchFlightTypes();
});

// FEAT-01: Delete confirmation state
const deleteConfirm = ref<{ show: boolean; flightId: number | null; flightNumber: string }>({ show: false, flightId: null, flightNumber: '' });

const showDeleteConfirm = (flight: any) => {
    deleteConfirm.value = { show: true, flightId: flight.id, flightNumber: flight.flightNumber };
};

const confirmDeleteFlight = async () => {
    if (!deleteConfirm.value.flightId) return;
    try {
        await flightStore.deleteFlight(deleteConfirm.value.flightId);
        showSuccess(`${deleteConfirm.value.flightNumber} uçuşu iptal edildi.`);
    } catch (e: any) {
        const msg = e.response?.data?.message || e.userMessage || 'Silme işlemi başarısız.';
        showError(msg);
    } finally {
        deleteConfirm.value = { show: false, flightId: null, flightNumber: '' };
    }
};

const getStatusColor = (status: string) => {
    switch(status) {
        case 'SCHEDULED': return 'bg-blue-500/20 text-blue-400 border-blue-500/30';
        case 'DEPARTED': return 'bg-yellow-500/20 text-yellow-400 border-yellow-500/30';
        case 'ARRIVED': return 'bg-green-500/20 text-green-400 border-green-500/30';
        case 'CANCELLED': return 'bg-red-500/20 text-red-400 border-red-500/30';
        case 'DELAYED': return 'bg-orange-500/20 text-orange-400 border-orange-500/30';
        default: return 'bg-slate-500/20 text-slate-400';
    }
}
</script>

<template>
  <div class="space-y-6 animate-fade-in relative">
    
    <!-- Header -->
    <div class="flex items-center justify-between">
        <div>
            <h2 class="text-2xl font-bold text-white">Uçuş Yönetimi</h2>
            <p class="text-slate-400">Tüm uçuş trafiğini tek merkezden yönetin</p>
        </div>
        <div class="flex gap-4">
            <button v-if="canWrite" @click="modalMode = 'upload'; showModal = true" class="btn-secondary">
                <Upload class="w-4 h-4 mr-2" />
                Toplu Yükle
            </button>
            <button v-if="canWrite" @click="openCreateModal" class="btn-primary">
                <Plus class="w-4 h-4 mr-2" />
                Uçuş Oluştur
            </button>
        </div>
    </div>

    <!-- Flight List -->
    <div class="grid grid-cols-1 gap-4">
        <div v-for="flight in flights" :key="flight.id" class="glass p-5 hover:bg-aviation-panel/80 transition-colors group">
            <div class="flex flex-col md:flex-row justify-between items-start md:items-center gap-4">
                
                <!-- Flight Info -->
                <div class="flex items-center gap-4">
                    <div class="w-12 h-12 rounded-xl bg-white/5 flex items-center justify-center font-bold text-lg text-white border border-white/10">
                        {{ flight.airlineCode }}
                    </div>
                    <div>
                        <div class="flex items-center gap-2">
                            <h3 class="text-lg font-bold text-white tracking-wide">{{ flight.flightNumber }}</h3>
                        </div>
                        <div class="flex items-center gap-2 text-sm text-slate-400 mt-1">
                            <Plane class="w-3 h-3" />
                            <span>{{ flight.aircraftType }}</span>
                        </div>
                    </div>
                </div>

                <!-- Route (Compact & Date) -->
                <div class="flex flex-col items-center justify-center gap-1 mx-8 min-w-[140px]">
                    <!-- Date -->
                    <div class="flex items-center gap-1.5 text-xs text-slate-400 font-medium bg-white/5 px-2 py-0.5 rounded-full mb-1">
                        <Calendar class="w-3 h-3" />
                         <span>{{ new Date(flight.flightDate).toLocaleDateString('tr-TR', { day: 'numeric', month: 'short' }) }}</span>
                    </div>

                    <div class="flex items-center gap-3">
                        <div class="text-right">
                            <div class="text-xl font-bold text-white leading-none">{{ flight.originAirport }}</div>
                            <div class="text-[10px] text-slate-500 font-mono mt-0.5">{{ new Date(flight.departureTime).toLocaleTimeString([], {hour: '2-digit', minute:'2-digit'}) }}</div>
                        </div>
                        
                        <div class="flex items-center text-slate-600">
                             <ArrowRight class="w-4 h-4" />
                        </div>

                        <div class="text-left">
                            <div class="text-xl font-bold text-white leading-none">{{ flight.destinationAirport }}</div>
                            <div class="text-[10px] text-slate-500 font-mono mt-0.5">{{ new Date(flight.arrivalTime).toLocaleTimeString([], {hour: '2-digit', minute:'2-digit'}) }}</div>
                        </div>
                    </div>
                </div>

                <!-- Date & Actions -->
                 <div class="flex flex-col items-center gap-2">
                    <span class="px-3 py-1 rounded-full text-[10px] font-bold border uppercase tracking-widest" :class="getStatusColor(flight.status)">
                        {{ flight.status }}
                    </span>
                    <div class="flex items-center gap-2 mt-1">
                        <button 
                            v-if="canWrite && new Date(flight.flightDate) >= new Date(new Date().setHours(0,0,0,0))"
                            @click="editFlight(flight)" 
                            class="text-aviation-primary hover:text-white transition-colors text-xs underline underline-offset-4"
                        >
                            Düzenle
                        </button>
                        <span v-else-if="!canWrite" class="text-xs text-slate-600 cursor-not-allowed" title="Bu işlem için yetkiniz yok">
                            Düzenle
                        </span>
                        <span v-else class="text-xs text-slate-600 cursor-not-allowed" title="Geçmiş uçuşlar düzenlenemez">
                            Düzenle
                        </span>
                        <button 
                            v-if="canDelete && flight.status !== 'CANCELLED'"
                            @click="showDeleteConfirm(flight)" 
                            class="text-red-400/60 hover:text-red-400 transition-colors"
                            title="Uçuşu İptal Et"
                        >
                            <Trash2 class="w-3.5 h-3.5" />
                        </button>
                    </div>
                </div>

            </div>
        </div>
        
    </div>
        
    <!-- Empty State -->
    <div v-if="!loading && flights.length === 0" class="flex flex-col items-center justify-center py-20 text-slate-500">
        <Plane class="w-12 h-12 mb-4 opacity-20" />
        <p>Henüz planlanmış uçuş bulunmuyor.</p>
    </div>

    <!-- Pagination Controls -->
    <div v-if="flights.length > 0" class="flex justify-between items-center bg-black/20 p-4 rounded-xl border border-white/5">
        <div class="text-sm text-slate-400">
            Toplam <span class="text-white font-bold">{{ flightStore.totalElements }}</span> uçuş, 
            Sayfa <span class="text-white font-bold">{{ flightStore.page + 1 }}</span> / {{ flightStore.totalPages }}
        </div>
        <div class="flex gap-2">
            <button 
                @click="flightStore.setPage(flightStore.page - 1)" 
                :disabled="flightStore.page === 0"
                class="px-4 py-2 rounded-lg bg-white/5 text-white disabled:opacity-50 disabled:cursor-not-allowed hover:bg-white/10 transition-colors"
            >
                Önceki
            </button>
            <button 
                @click="flightStore.setPage(flightStore.page + 1)" 
                :disabled="flightStore.page >= flightStore.totalPages - 1"
                class="px-4 py-2 rounded-lg bg-white/5 text-white disabled:opacity-50 disabled:cursor-not-allowed hover:bg-white/10 transition-colors"
            >
                Sonraki
            </button>
        </div>
    </div>


    <!-- Modal (Create / Upload) -->
    <div v-if="showModal" class="fixed inset-0 z-50 flex items-center justify-center p-4">
        <!-- Backdrop -->
        <div class="absolute inset-0 bg-black/60 backdrop-blur-sm" @click="showModal = false"></div>

        <!-- Modal Content -->
        <div class="glass w-full max-w-2xl relative z-10 animate-scale-up p-8">
            <button @click="showModal = false" class="absolute right-4 top-4 text-slate-400 hover:text-white transition-colors">
                <X class="w-6 h-6" />
            </button>

            <!-- Mode: Create Flight -->
            <div v-if="modalMode === 'create' || modalMode === 'edit'">
                <h3 class="text-xl font-bold text-white mb-4">
                {{ modalMode === 'create' ? 'Yeni Uçuş Oluştur' : 'Uçuşu Düzenle' }}
            </h3>
                <form @submit.prevent="handleSubmit" class="space-y-4">
                    <div class="grid grid-cols-2 gap-4">
                        <div class="space-y-2">
                             <label class="text-sm font-medium text-slate-300">Uçuş No (Örn: TK1234)</label>
                             <input 
                                :value="formData.flightNumber" 
                                @input="handleFlightNumberInput"
                                type="text" 
                                placeholder="AA9999" 
                                maxlength="6"
                                class="w-full bg-black/20 border rounded-xl py-2 px-4 text-white focus:border-aviation-primary/50 focus:outline-none uppercase placeholder:normal-case font-mono tracking-wider"
                                :class="errors.flightNumber ? 'border-red-500/50' : 'border-white/10'"
                            >
                            <span v-if="errors.flightNumber" class="text-xs text-red-400">{{ errors.flightNumber }}</span>
                        </div>
                         <div class="space-y-2">
                             <label class="text-sm font-medium text-slate-300">Havayolu</label>
                             <select v-model="formData.airlineCode" class="w-full bg-black/20 border rounded-xl py-2 px-4 text-white focus:border-aviation-primary/50 focus:outline-none" :class="errors.airlineCode ? 'border-red-500/50' : 'border-white/10'">
                                <option value="" disabled>Seçiniz...</option>
                                <option v-for="a in airlines" :key="a.id" :value="a.iata">{{ a.name }} ({{ a.iata }})</option>
                             </select>
                             <span v-if="errors.airlineCode" class="text-xs text-red-400">{{ errors.airlineCode }}</span>
                        </div>
                    </div>

                    <div class="grid grid-cols-2 gap-4">
                        <div class="space-y-2">
                            <label class="text-sm font-medium text-slate-300">Uçak Tipi</label>
                            <select v-model="formData.aircraftType" class="w-full bg-black/20 border rounded-xl py-2 px-4 text-white focus:border-aviation-primary/50 focus:outline-none" :class="errors.aircraftType ? 'border-red-500/50' : 'border-white/10'">
                            <option value="" disabled>Seçiniz...</option>
                            <option v-for="ac in aircraft" :key="ac.id" :value="ac.typeCode">{{ ac.model }} ({{ ac.typeCode }})</option>
                            </select>
                            <span v-if="errors.aircraftType" class="text-xs text-red-400">{{ errors.aircraftType }}</span>
                    </div>
                        <div class="space-y-2">
                             <label class="text-sm font-medium text-slate-300">Kalkış (Origin)</label>
                             <select v-model="formData.originAirport" class="w-full bg-black/20 border rounded-xl py-2 px-4 text-white focus:border-aviation-primary/50 focus:outline-none" :class="errors.originAirport ? 'border-red-500/50' : 'border-white/10'">
                                 <option value="" disabled>Seçiniz...</option>
                                 <option v-for="s in stations" :key="s.id" :value="s.iata">{{ s.city }} - {{ s.iata }}</option>
                             </select>
                             <span v-if="errors.originAirport" class="text-xs text-red-400">{{ errors.originAirport }}</span>
                        </div>
                    </div>
                    
                    <div class="grid grid-cols-2 gap-4">
                         <div class="space-y-2">
                             <label class="text-sm font-medium text-slate-300">Varış (Destination)</label>
                             <select v-model="formData.destinationAirport" class="w-full bg-black/20 border rounded-xl py-2 px-4 text-white focus:border-aviation-primary/50 focus:outline-none" :class="errors.destinationAirport ? 'border-red-500/50' : 'border-white/10'">
                                 <option value="" disabled>Seçiniz...</option>
                                 <option v-for="s in stations" :key="s.id" :value="s.iata">{{ s.city }} - {{ s.iata }}</option>
                             </select>
                             <span v-if="errors.destinationAirport" class="text-xs text-red-400">{{ errors.destinationAirport }}</span>
                        </div>
                    </div>

                    <!-- Split Date/Time Inputs -->
                    <div class="grid grid-cols-2 gap-4">
                        <div class="space-y-2">
                             <label class="text-sm font-medium text-slate-300">Kalkış (Tarih & Saat)</label>
                             <div class="flex gap-2">
                                <input v-model="formDates.depDate" type="date" class="w-full bg-black/20 border border-white/10 rounded-xl py-2 px-2 text-white text-sm focus:border-aviation-primary/50 focus:outline-none">
                                <input v-model="formDates.depTime" type="time" class="w-24 bg-black/20 border border-white/10 rounded-xl py-2 px-2 text-white text-sm focus:border-aviation-primary/50 focus:outline-none">
                             </div>
                             <span v-if="errors.departureTime" class="text-xs text-red-400">{{ errors.departureTime }}</span>
                        </div>
                         <div class="space-y-2">
                             <label class="text-sm font-medium text-slate-300">Varış (Tarih & Saat)</label>
                             <div class="flex gap-2">
                                <input v-model="formDates.arrDate" type="date" class="w-full bg-black/20 border border-white/10 rounded-xl py-2 px-2 text-white text-sm focus:border-aviation-primary/50 focus:outline-none">
                                <input v-model="formDates.arrTime" type="time" class="w-24 bg-black/20 border border-white/10 rounded-xl py-2 px-2 text-white text-sm focus:border-aviation-primary/50 focus:outline-none">
                             </div>
                             <span v-if="errors.arrivalTime" class="text-xs text-red-400">{{ errors.arrivalTime }}</span>
                        </div>
                    </div>

                    <div class="grid grid-cols-2 gap-4">
                        <div class="space-y-2">
                             <label class="text-sm font-medium text-slate-300">Uçuş Tipi</label>
                             <select v-model="formData.flightType" class="w-full bg-black/20 border border-white/10 rounded-xl py-2 px-4 text-white focus:border-aviation-primary/50 focus:outline-none">
                                <option value="" disabled>Seçiniz...</option>
                                <option v-for="ft in flightTypes" :key="ft.id" :value="ft.code">{{ ft.description }} ({{ ft.code }})</option>
                             </select>
                        </div>
                        <div class="space-y-2">
                             <label class="text-sm font-medium text-slate-300">Durum (Status)</label>
                             <select v-model="formData.status" class="w-full bg-black/20 border border-white/10 rounded-xl py-2 px-4 text-white focus:border-aviation-primary/50 focus:outline-none">
                                <option value="SCHEDULED">SCHEDULED</option>
                                <option value="BOARDING">BOARDING</option>
                                <option value="DEPARTED">DEPARTED</option>
                                <option value="ARRIVED">ARRIVED</option>
                                <option value="CANCELLED">CANCELLED</option>
                                <option value="DELAYED">DELAYED</option>
                             </select>
                        </div>
                    </div>

                    <div class="pt-4 flex justify-end gap-3">
                        <button type="button" @click="showModal = false" class="px-6 py-2 rounded-xl text-slate-300 hover:bg-white/5 transition-colors">İptal</button>
                        <button type="submit" class="bg-aviation-primary text-white px-6 py-2 rounded-xl font-medium hover:bg-aviation-primary-hover shadow-lg shadow-aviation-primary/20 transition-all">
                            <span v-if="loading">Kaydediliyor...</span>
                            <span v-else>Kaydet ve Yayınla</span>
                        </button>
                    </div>
                </form>
            </div>

            <!-- Mode: Bulk Upload -->
            <div v-else class="flex flex-col items-center justify-center py-10">
                <div v-if="uploadStatus === 'idle'" class="w-full flex flex-col items-center">
                    <div class="w-20 h-20 rounded-full bg-white/5 flex items-center justify-center mb-6">
                        <Upload class="w-10 h-10 text-slate-400" />
                    </div>
                    <h3 class="text-xl font-bold text-white mb-2">Dosya Yükle</h3>
                    <p class="text-slate-400 text-center mb-8 max-w-sm">CSV veya Excel formatındaki uçuş planlarını sürükleyip bırakın veya seçin.</p>
                    
                    <label class="cursor-pointer bg-aviation-primary hover:bg-aviation-primary-hover text-white px-6 py-3 rounded-xl font-medium transition-all shadow-lg shadow-aviation-primary/20">
                        <span>Dosya Seç</span>
                        <input type="file" @change="onFileChange" accept=".csv,.xlsx" class="hidden">
                    </label>
                </div>
                
                <div v-if="uploadStatus === 'uploading'" class="flex flex-col items-center">
                    <div class="animate-spin w-12 h-12 border-4 border-aviation-primary border-t-transparent rounded-full mb-4"></div>
                    <p class="text-slate-300">Yükleniyor ve işleniyor...</p>
                </div>

                <div v-if="uploadStatus === 'success'" class="flex flex-col items-center">
                     <Check class="w-16 h-16 text-green-400 mb-4" />
                     <h3 class="text-xl font-bold text-white">Başarılı!</h3>
                     <p class="text-slate-400">Uçuşlar sisteme aktarıldı.</p>
                </div>
                
                <div v-if="uploadStatus === 'error'" class="flex flex-col items-center">
                     <AlertCircle class="w-16 h-16 text-red-400 mb-4" />
                     <h3 class="text-xl font-bold text-white">Hata Oluştu</h3>
                     <p class="text-slate-400">Yükleme sırasında bir sorun oldu.</p>
                     <button @click="uploadStatus = 'idle'" class="mt-6 text-aviation-primary hover:underline">Tekrar Dene</button>
                </div>
            </div>

        </div>
    </div>

    <!-- FEAT-01: Delete Confirmation Dialog -->
    <div v-if="deleteConfirm.show" class="fixed inset-0 z-[60] flex items-center justify-center p-4">
        <div class="absolute inset-0 bg-black/70 backdrop-blur-sm" @click="deleteConfirm.show = false"></div>
        <div class="glass w-full max-w-sm relative z-10 animate-scale-up p-6 text-center">
            <div class="w-14 h-14 rounded-full bg-red-500/20 flex items-center justify-center mx-auto mb-4">
                <Trash2 class="w-7 h-7 text-red-400" />
            </div>
            <h3 class="text-lg font-bold text-white mb-2">Uçuşu İptal Et</h3>
            <p class="text-slate-400 text-sm mb-6">
                <span class="text-white font-bold">{{ deleteConfirm.flightNumber }}</span> numaralı uçuşu iptal etmek istediğinize emin misiniz? Bu işlem geri alınamaz.
            </p>
            <div class="flex gap-3 justify-center">
                <button @click="deleteConfirm.show = false" class="px-5 py-2 rounded-xl text-slate-300 hover:bg-white/5 border border-white/10 transition-colors">İptal</button>
                <button @click="confirmDeleteFlight" class="px-5 py-2 rounded-xl bg-red-500 hover:bg-red-600 text-white font-medium shadow-lg shadow-red-500/20 transition-all">Evet, İptal Et</button>
            </div>
        </div>
    </div>

  </div>
</template>

<style scoped>
.animate-scale-up {
  animation: scaleUp 0.3s cubic-bezier(0.16, 1, 0.3, 1);
}
@keyframes scaleUp {
  from { opacity: 0; transform: scale(0.95); }
  to { opacity: 1; transform: scale(1); }
}

.animate-fade-in {
  animation: fadeIn 0.5s ease-out;
}
@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}
</style>
