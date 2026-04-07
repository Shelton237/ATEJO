<script setup lang="ts">
import { ref, computed, watch, onMounted } from 'vue';
import type { Profile } from '~/model/types/Profile';

const props = defineProps<{
  profiles: Profile[];
  loading: boolean;
  title: string;
  url: string;
  loadLatestWarVictims: () => Promise<void>;
}>();

const activeTab = ref<'REJECTEE' | 'EN ATTENTE'>('REJECTEE');
const refreshing = ref(false);
const searchQuery = ref('');

// Animated counters logic
const animatedStats = ref({ total: 0, rejected: 0, pending: 0 });
const stats = computed(() => ({
  total: props.profiles.length,
  rejected: props.profiles.filter(p => !!p.rejectionObservation).length,
  pending: props.profiles.filter(p => !p.rejectionObservation).length,
}));

watch(stats, (newVal) => {
  // Simple animation effect
  const duration = 1000;
  const start = performance.now();
  const initial = { ...animatedStats.value };
  
  const animate = (time: number) => {
    const progress = Math.min((time - start) / duration, 1);
    animatedStats.value.total = Math.floor(initial.total + (newVal.total - initial.total) * progress);
    animatedStats.value.rejected = Math.floor(initial.rejected + (newVal.rejected - initial.rejected) * progress);
    animatedStats.value.pending = Math.floor(initial.pending + (newVal.pending - initial.pending) * progress);
    if (progress < 1) requestAnimationFrame(animate);
  };
  requestAnimationFrame(animate);
}, { deep: true, immediate: true });

const filteredProfiles = computed(() => {
  const source = activeTab.value === 'REJECTEE' 
    ? props.profiles.filter(p => !!p.rejectionObservation)
    : props.profiles.filter(p => !p.rejectionObservation);
    
  return source.filter(p => 
    p.fullname.toLowerCase().includes(searchQuery.value.toLowerCase()) ||
    (p.profession && p.profession.toLowerCase().includes(searchQuery.value.toLowerCase()))
  );
});

const isVisible = computed(() => props.profiles.length > 0 || props.loading);

async function refreshList() {
  if (refreshing.value) return;
  try {
    refreshing.value = true;
    await props.loadLatestWarVictims();
  } finally {
    refreshing.value = false;
  }
}

function formatDate(dateString: string): string {
  if (!dateString) return 'Date inconnue';
  const date = new Date(dateString);
  return date.toLocaleDateString('fr-FR');
}
</script>

<template>
  <transition
    enter-active-class="transition duration-500 ease-out"
    enter-from-class="transform translate-x-10 opacity-0"
    enter-to-class="transform translate-x-0 opacity-100"
    leave-active-class="transition duration-300 ease-in"
    leave-from-class="transform translate-x-0 opacity-100"
    leave-to-class="transform translate-x-10 opacity-0"
  >
    <div v-if="isVisible" class="flex flex-col h-full rounded-2xl border border-slate-200 bg-white shadow-xl overflow-hidden font-sans">
      <header class="bg-slate-50 p-5 border-b border-slate-200">
        <div class="flex items-center justify-between mb-4">
          <h3 class="text-lg font-bold text-[#1a2d4a]">{{ title }}</h3>
          <button 
            @click="refreshList" 
            :disabled="refreshing || loading"
            class="btn btn-xs btn-outline border-slate-300 text-slate-600 hover:bg-[#1a2d4a] hover:text-white"
          >
            <span v-if="refreshing || loading" class="loading loading-spinner loading-xs"></span>
            <i v-else class="fas fa-sync-alt mr-1"></i>
            Actualiser
          </button>
        </div>
        
        <div class="grid grid-cols-3 gap-2">
          <div class="bg-white p-2 rounded-lg border border-slate-200 text-center shadow-sm">
            <p class="text-[10px] uppercase text-slate-400 font-bold">Total</p>
            <p class="text-xl font-bold text-[#1a2d4a] transition-all">{{ animatedStats.total }}</p>
          </div>
          <div class="bg-emerald-50 p-2 rounded-lg border border-emerald-100 text-center shadow-sm">
            <p class="text-[10px] uppercase text-emerald-500 font-bold">En cours</p>
            <p class="text-xl font-bold text-emerald-600">{{ animatedStats.pending }}</p>
          </div>
          <div class="bg-rose-50 p-2 rounded-lg border border-rose-100 text-center shadow-sm">
            <p class="text-[10px] uppercase text-rose-500 font-bold">Rejetés</p>
            <p class="text-xl font-bold text-rose-600">{{ animatedStats.rejected }}</p>
          </div>
        </div>
      </header>

      <div class="p-4 flex-1 flex flex-col space-y-4">
        <div class="relative">
          <input 
            type="text" 
            v-model="searchQuery" 
            placeholder="Rechercher un dossier..." 
            class="w-full pl-9 pr-4 py-2 bg-slate-100 border-none rounded-xl text-sm focus:ring-2 focus:ring-[#1a2d4a]/20 transition-all font-medium"
          />
          <i class="fas fa-search absolute left-3 top-1/2 -translate-y-1/2 text-slate-400 text-xs"></i>
        </div>

        <div class="flex p-1 bg-slate-100 rounded-xl">
          <button 
            v-for="tab in ['REJECTEE', 'EN ATTENTE']" 
            :key="tab"
            @click="activeTab = tab"
            class="flex-1 py-1.5 text-xs font-bold rounded-lg transition-all"
            :class="activeTab === tab ? 'bg-white text-[#1a2d4a] shadow-sm' : 'text-slate-500 hover:text-slate-700'"
          >
            {{ tab === 'REJECTEE' ? 'Rejetés' : 'En attente' }}
          </button>
        </div>

        <div class="flex-1 overflow-y-auto pr-1 space-y-3 slim-scrollbar max-h-[400px]">
          <div v-if="loading" class="py-10 text-center">
            <span class="loading loading-spinner text-[#1a2d4a]"></span>
          </div>
          
          <template v-else>
            <transition-group name="list" tag="div" class="space-y-3">
              <div 
                v-for="profile in filteredProfiles" 
                :key="profile.id"
                class="group p-3 rounded-xl border border-slate-100 bg-slate-50 hover:bg-white hover:border-[#1a2d4a]/30 hover:shadow-md transition-all cursor-pointer"
                @click="$router.push(`${url}${profile.id}`)"
              >
                <div class="flex items-center gap-3">
                  <div class="w-10 h-10 rounded-full bg-[#1a2d4a] text-white flex items-center justify-center text-xs font-bold">
                    {{ profile.fullname.charAt(0) }}
                  </div>
                  <div class="flex-1 min-w-0">
                    <p class="text-sm font-bold text-slate-800 truncate">{{ profile.fullname }}</p>
                    <p class="text-[11px] text-slate-500 font-medium italic">{{ formatDate(profile.birthDate) }}</p>
                  </div>
                  <i class="fas fa-chevron-right text-slate-300 group-hover:text-[#1a2d4a] transition-colors"></i>
                </div>
                <div v-if="activeTab === 'REJECTEE' && profile.rejectionObservation" class="mt-2 p-2 bg-rose-50 rounded-lg text-[10px] text-rose-700 border border-rose-100 line-clamp-2">
                  {{ profile.rejectionObservation }}
                </div>
              </div>
            </transition-group>
            
            <div v-if="filteredProfiles.length === 0" class="py-10 text-center text-slate-400 flex flex-col items-center">
              <i class="fas fa-folder-open text-3xl mb-2 opacity-20"></i>
              <p class="text-xs font-medium">Aucun résultat trouvé</p>
            </div>
          </template>
        </div>
      </div>
    </div>
  </transition>
</template>

<style scoped>
.slim-scrollbar::-webkit-scrollbar { width: 4px; }
.slim-scrollbar::-webkit-scrollbar-thumb { background: #cbd5e1; border-radius: 10px; }

.list-enter-active, .list-leave-active { transition: all 0.3s ease; }
.list-enter-from, .list-leave-to { opacity: 0; transform: translateY(10px); }
</style>
