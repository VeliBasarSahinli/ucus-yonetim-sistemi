<script setup lang="ts">
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import { useAuthStore } from '../stores/auth';
import { Plane, Lock, User, ArrowRight, Mail } from 'lucide-vue-next';
import api from '../services/api';

const username = ref('');
const password = ref('');
const email = ref('');
const isRegister = ref(false);
const isLoading = ref(false);
const errorMsg = ref('');
const successMsg = ref('');

const router = useRouter();
const authStore = useAuthStore();

const toggleMode = () => {
  isRegister.value = !isRegister.value;
  errorMsg.value = '';
  successMsg.value = '';
};

const handleSubmit = async () => {
  isLoading.value = true;
  errorMsg.value = '';

  try {
    if (isRegister.value) {
      // Register Flow
      await api.post('/auth/register', {
        username: username.value,
        email: email.value,
        password: password.value
      });
      
      // Auto login or switch to login mode
      isRegister.value = false;
      successMsg.value = 'Kayıt başarılı! Lütfen giriş yapın.';
      errorMsg.value = '';
      // Optionally auto-login here if API returns token on register
    } else {
      // Login Flow
      const response = await api.post('/auth/login', {
        username: username.value,
        password: password.value
      });

      if (response.data && response.data.token) {
        authStore.setToken(response.data.token);
        router.push('/');
      }
    }
  } catch (error: any) {
    if (isRegister.value) {
        errorMsg.value = error.userMessage || 'Kayıt yapılamadı. Kullanıcı adı alınmış olabilir.';
    } else {
        errorMsg.value = error.userMessage || 'Giriş yapılamadı. Bilgilerinizi kontrol edin.';
    }
  } finally {
    isLoading.value = false;
  }
};
</script>

<template>
  <div class="min-h-screen flex items-center justify-center bg-aviation-bg relative overflow-hidden">
    <!-- Background Elements -->
    <div class="absolute top-0 left-0 w-full h-full overflow-hidden z-0">
      <div class="absolute top-[-10%] left-[-10%] w-[500px] h-[500px] bg-aviation-primary/20 rounded-full blur-[120px]"></div>
      <div class="absolute bottom-[-10%] right-[-10%] w-[600px] h-[600px] bg-aviation-secondary/10 rounded-full blur-[120px]"></div>
    </div>

    <!-- Login/Register Card -->
    <div class="glass w-full max-w-md p-8 z-10 animate-fade-in-up transition-all duration-300">
      <div class="flex flex-col items-center mb-8">
        <div class="w-16 h-16 bg-gradient-to-tr from-aviation-primary to-cyan-400 rounded-2xl flex items-center justify-center shadow-lg shadow-aviation-primary/25 mb-4 transform rotate-3">
          <Plane class="w-8 h-8 text-white" />
        </div>
        <h1 class="text-3xl font-bold text-white tracking-tight">UYS <span class="text-aviation-primary">Portal</span></h1>
        <p class="text-slate-400 mt-2 text-center">{{ isRegister ? 'Yeni Hesap Oluştur' : 'Kurumsal Giriş' }}</p>
      </div>

      <form @submit.prevent="handleSubmit" class="space-y-6">
        
        <div class="space-y-2">
          <label class="text-sm font-medium text-slate-300 ml-1">Kullanıcı Adı</label>
          <div class="relative group">
            <User class="absolute left-4 top-1/2 -translate-y-1/2 text-slate-500 group-focus-within:text-aviation-primary transition-colors h-5 w-5" />
            <input 
              v-model="username"
              type="text" 
              placeholder="admin"
              class="w-full bg-black/20 border border-white/10 rounded-xl py-3.5 pl-12 pr-4 text-white placeholder-slate-600 focus:outline-none focus:border-aviation-primary/50 focus:ring-1 focus:ring-aviation-primary/50 transition-all"
            >
          </div>
        </div>

        <!-- Email Field (Only for Register) -->
        <div v-if="isRegister" class="space-y-2 animate-fade-in">
          <label class="text-sm font-medium text-slate-300 ml-1">E-Posta</label>
          <div class="relative group">
            <Mail class="absolute left-4 top-1/2 -translate-y-1/2 text-slate-500 group-focus-within:text-aviation-primary transition-colors h-5 w-5" />
            <input 
              v-model="email"
              type="email" 
              placeholder="ornek@sirket.com"
              class="w-full bg-black/20 border border-white/10 rounded-xl py-3.5 pl-12 pr-4 text-white placeholder-slate-600 focus:outline-none focus:border-aviation-primary/50 focus:ring-1 focus:ring-aviation-primary/50 transition-all"
            >
          </div>
        </div>



        <div class="space-y-2">
          <label class="text-sm font-medium text-slate-300 ml-1">Parola</label>
          <div class="relative group">
            <Lock class="absolute left-4 top-1/2 -translate-y-1/2 text-slate-500 group-focus-within:text-aviation-primary transition-colors h-5 w-5" />
            <input 
              v-model="password"
              type="password" 
              placeholder="••••••••"
              class="w-full bg-black/20 border border-white/10 rounded-xl py-3.5 pl-12 pr-4 text-white placeholder-slate-600 focus:outline-none focus:border-aviation-primary/50 focus:ring-1 focus:ring-aviation-primary/50 transition-all"
            >
          </div>
        </div>

        <!-- UX-06 FIX: Separate success and error message styling -->
        <div v-if="successMsg" class="p-4 rounded-xl bg-green-500/10 border border-green-500/20 text-green-400 text-sm flex items-center gap-2 animate-shake">
          <span>✅</span> {{ successMsg }}
        </div>

        <div v-if="errorMsg" class="p-4 rounded-xl bg-red-500/10 border border-red-500/20 text-red-400 text-sm flex items-center gap-2 animate-shake">
          <span>⚠️</span> {{ errorMsg }}
        </div>

        <button 
          type="submit" 
          :disabled="isLoading"
          class="w-full bg-gradient-to-r from-aviation-primary to-aviation-primary-hover hover:to-emerald-500 text-white font-semibold py-4 rounded-xl shadow-lg shadow-aviation-primary/20 hover:shadow-aviation-primary/40 transition-all duration-300 transform hover:-translate-y-1 flex items-center justify-center gap-2 disabled:opacity-70 disabled:cursor-not-allowed"
        >
          <span v-if="isLoading" class="animate-spin h-5 w-5 border-2 border-white border-t-transparent rounded-full"></span>
          <span v-else>{{ isRegister ? 'Kayıt Ol' : 'Giriş Yap' }}</span>
          <ArrowRight v-if="!isLoading" class="w-5 h-5" />
        </button>
      </form>

      <!-- Toggle Mode -->
      <div class="mt-6 text-center">
        <button 
          @click="toggleMode" 
          class="text-sm text-slate-400 hover:text-white transition-colors underline decoration-slate-600 hover:decoration-white"
        >
          {{ isRegister ? 'Zaten hesabınız var mı? Giriş Yapın' : 'Hesabınız yok mu? Kayıt Olun' }}
        </button>
      </div>

      <div class="mt-8 pt-6 border-t border-white/5 text-center">
        <p class="text-xs text-slate-600">v1.2.0-stable • Secure Connection</p>
      </div>
    </div>
  </div>
</template>

<style scoped>
.animate-fade-in-up {
  animation: fadeInUp 0.6s ease-out;
}

.animate-shake {
  animation: shake 0.4s cubic-bezier(.36,.07,.19,.97) both;
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@keyframes shake {
  10%, 90% { transform: translate3d(-1px, 0, 0); }
  20%, 80% { transform: translate3d(2px, 0, 0); }
  30%, 50%, 70% { transform: translate3d(-4px, 0, 0); }
  40%, 60% { transform: translate3d(4px, 0, 0); }
}
</style>
