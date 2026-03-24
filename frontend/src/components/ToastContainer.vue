<script setup lang="ts">
import { useToast } from '../composables/useToast';
import { CheckCircle, AlertTriangle, Info, XCircle, X } from 'lucide-vue-next';

const { toasts, removeToast } = useToast();

const getIcon = (type: string) => {
  switch (type) {
    case 'success': return CheckCircle;
    case 'error': return XCircle;
    case 'warning': return AlertTriangle;
    default: return Info;
  }
};

const getStyle = (type: string) => {
  switch (type) {
    case 'success': return 'border-green-500/30 bg-green-500/10 text-green-400';
    case 'error': return 'border-red-500/30 bg-red-500/10 text-red-400';
    case 'warning': return 'border-yellow-500/30 bg-yellow-500/10 text-yellow-400';
    default: return 'border-blue-500/30 bg-blue-500/10 text-blue-400';
  }
};
</script>

<template>
  <Teleport to="body">
    <div class="fixed top-6 right-6 z-[9999] flex flex-col gap-3 pointer-events-none max-w-sm w-full">
      <TransitionGroup
        enter-active-class="transition-all duration-300 ease-out"
        enter-from-class="opacity-0 translate-x-8 scale-95"
        enter-to-class="opacity-100 translate-x-0 scale-100"
        leave-active-class="transition-all duration-200 ease-in"
        leave-from-class="opacity-100 translate-x-0"
        leave-to-class="opacity-0 translate-x-8 scale-95"
      >
        <div
          v-for="toast in toasts"
          :key="toast.id"
          class="pointer-events-auto backdrop-blur-md border rounded-xl px-4 py-3 flex items-start gap-3 shadow-2xl"
          :class="getStyle(toast.type)"
        >
          <component :is="getIcon(toast.type)" class="w-5 h-5 shrink-0 mt-0.5" />
          <span class="text-sm font-medium flex-1 text-white">{{ toast.message }}</span>
          <button
            @click="removeToast(toast.id)"
            class="shrink-0 opacity-50 hover:opacity-100 transition-opacity"
          >
            <X class="w-4 h-4" />
          </button>
        </div>
      </TransitionGroup>
    </div>
  </Teleport>
</template>
