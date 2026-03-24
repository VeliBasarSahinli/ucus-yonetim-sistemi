import { ref } from 'vue';

export interface Toast {
  id: number;
  message: string;
  type: 'success' | 'error' | 'warning' | 'info';
  duration: number;
}

const toasts = ref<Toast[]>([]);
let nextId = 0;

export function useToast() {
  function showToast(message: string, type: Toast['type'] = 'info', duration = 4000) {
    const id = nextId++;
    const toast: Toast = { id, message, type, duration };
    toasts.value.push(toast);
    setTimeout(() => removeToast(id), duration);
    return id;
  }

  function removeToast(id: number) {
    toasts.value = toasts.value.filter(t => t.id !== id);
  }

  function showSuccess(message: string) {
    return showToast(message, 'success');
  }

  function showError(message: string) {
    return showToast(message, 'error', 6000);
  }

  function showWarning(message: string) {
    return showToast(message, 'warning', 5000);
  }

  return {
    toasts,
    showToast,
    removeToast,
    showSuccess,
    showError,
    showWarning
  };
}
