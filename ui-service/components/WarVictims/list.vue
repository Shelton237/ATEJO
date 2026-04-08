<script setup lang="ts">
import { ref, computed, watch } from 'vue';
import type { Profile } from '~/model/types/Profile';

const props = defineProps<{
  profiles: Profile[];
  loading: boolean;
  title: string;
  url: string;
  loadLatestWarVictims: () => Promise<void>;
}>();

type Tab = 'REJECTEE' | 'EN_ATTENTE';

const activeTab = ref<Tab>('EN_ATTENTE');
const refreshing = ref(false);
const searchQuery = ref('');

// Animated counters
const animatedStats = ref({ total: 0, rejected: 0, pending: 0 });
const stats = computed(() => ({
  total: props.profiles.length,
  rejected: props.profiles.filter((p: any) => !!p.rejectionObservation).length,
  pending: props.profiles.filter((p: any) => !p.rejectionObservation).length,
}));

watch(stats, (newVal) => {
  const duration = 700;
  const start = performance.now();
  const initial = { ...animatedStats.value };
  const animate = (time: number) => {
    const t = Math.min((time - start) / duration, 1);
    const ease = 1 - Math.pow(1 - t, 3);
    animatedStats.value.total    = Math.floor(initial.total    + (newVal.total    - initial.total)    * ease);
    animatedStats.value.rejected = Math.floor(initial.rejected + (newVal.rejected - initial.rejected) * ease);
    animatedStats.value.pending  = Math.floor(initial.pending  + (newVal.pending  - initial.pending)  * ease);
    if (t < 1) requestAnimationFrame(animate);
  };
  requestAnimationFrame(animate);
}, { deep: true, immediate: true });

const filteredProfiles = computed(() => {
  const source = activeTab.value === 'REJECTEE'
    ? props.profiles.filter((p: any) => !!p.rejectionObservation)
    : props.profiles.filter((p: any) => !p.rejectionObservation);
  if (!searchQuery.value.trim()) return source;
  const q = searchQuery.value.toLowerCase();
  return source.filter(p =>
    p.fullname.toLowerCase().includes(q) ||
    (p.profession && p.profession.toLowerCase().includes(q)) ||
    (p.grade && p.grade.toLowerCase().includes(q)) ||
    (p.matricule && p.matricule.toLowerCase().includes(q))
  );
});

async function refreshList() {
  if (refreshing.value) return;
  try {
    refreshing.value = true;
    await props.loadLatestWarVictims();
  } finally {
    refreshing.value = false;
  }
}

function getInitials(name: string): string {
  return name.split(' ').map(p => p.charAt(0)).join('').slice(0, 2).toUpperCase();
}
</script>

<template>
  <div class="sticky top-[5.5rem] flex flex-col rounded-2xl border border-slate-100 bg-white shadow-lg overflow-hidden font-sans max-h-[calc(100vh-6.5rem)]">

    <!-- ── Header ── -->
    <header class="px-5 pt-5 pb-4 border-b border-slate-100 shrink-0">
      <div class="flex items-start justify-between mb-4">
        <div>
          <h3 class="text-base font-bold text-[#1a2d4a] leading-tight">Dossiers récents</h3>
          <p class="text-[11px] text-slate-400 mt-0.5">Créés par vous lors de cette session</p>
        </div>
        <button
          @click="refreshList"
          :disabled="refreshing || loading"
          class="h-8 w-8 shrink-0 flex items-center justify-center rounded-xl border border-slate-200 text-slate-400 hover:border-[#1a2d4a]/40 hover:text-[#1a2d4a] transition-all disabled:opacity-40"
          title="Actualiser la liste"
        >
          <i class="fas fa-sync-alt text-xs" :class="{ 'animate-spin': refreshing || loading }"></i>
        </button>
      </div>

      <!-- Stats compactes dans une seule bande -->
      <div class="flex items-stretch divide-x divide-slate-100 bg-slate-50 rounded-xl overflow-hidden">
        <div class="flex-1 flex flex-col items-center py-2.5 px-1 gap-0.5">
          <p class="text-[9px] font-bold uppercase tracking-widest text-slate-400">Total</p>
          <p class="text-xl font-bold text-slate-800 leading-none">{{ animatedStats.total }}</p>
        </div>
        <div class="flex-1 flex flex-col items-center py-2.5 px-1 gap-0.5 bg-emerald-50/60">
          <p class="text-[9px] font-bold uppercase tracking-widest text-emerald-500">En cours</p>
          <p class="text-xl font-bold text-emerald-600 leading-none">{{ animatedStats.pending }}</p>
        </div>
        <div class="flex-1 flex flex-col items-center py-2.5 px-1 gap-0.5 bg-rose-50/60">
          <p class="text-[9px] font-bold uppercase tracking-widest text-rose-400">Rejetés</p>
          <p class="text-xl font-bold text-rose-600 leading-none">{{ animatedStats.rejected }}</p>
        </div>
      </div>
    </header>

    <!-- ── Corps ── -->
    <div class="flex flex-col flex-1 overflow-hidden px-4 pt-3 pb-4 gap-3">

      <!-- Recherche (uniquement si des profils existent) -->
      <div v-if="profiles.length > 0" class="relative shrink-0">
        <input
          type="text"
          v-model="searchQuery"
          placeholder="Nom, matricule, grade..."
          class="w-full pl-9 pr-3 py-2 text-sm bg-slate-50 border border-slate-200 rounded-xl focus:outline-none focus:ring-2 focus:ring-[#1a2d4a]/15 focus:border-[#1a2d4a]/30 transition-all placeholder:text-slate-300"
        />
        <i class="fas fa-search absolute left-3 top-1/2 -translate-y-1/2 text-slate-300 text-xs pointer-events-none"></i>
        <button
          v-if="searchQuery"
          @click="searchQuery = ''"
          class="absolute right-3 top-1/2 -translate-y-1/2 text-slate-300 hover:text-slate-500 transition-colors"
        >
          <i class="fas fa-times text-xs"></i>
        </button>
      </div>

      <!-- Onglets (uniquement si des profils existent) -->
      <div v-if="profiles.length > 0" class="flex p-1 bg-slate-100 rounded-xl shrink-0">
        <button
          v-for="tab in [
            { key: 'EN_ATTENTE', label: 'En cours', count: stats.pending,  activeClass: 'text-emerald-700' },
            { key: 'REJECTEE',  label: 'Rejetés',  count: stats.rejected, activeClass: 'text-rose-600'    },
          ]"
          :key="tab.key"
          @click="activeTab = tab.key as Tab"
          class="flex-1 flex items-center justify-center gap-1.5 py-1.5 rounded-lg text-xs font-bold transition-all"
          :class="activeTab === tab.key
            ? 'bg-white shadow-sm ' + tab.activeClass
            : 'text-slate-400 hover:text-slate-600'"
        >
          {{ tab.label }}
          <span
            class="inline-flex items-center justify-center min-w-[18px] h-[18px] rounded-full px-1 text-[9px] font-bold leading-none transition-all"
            :class="activeTab === tab.key
              ? (tab.key === 'REJECTEE' ? 'bg-rose-100 text-rose-600' : 'bg-emerald-100 text-emerald-600')
              : 'bg-slate-200 text-slate-500'"
          >{{ tab.count }}</span>
        </button>
      </div>

      <!-- Liste scrollable -->
      <div class="flex-1 overflow-y-auto slim-scrollbar">

        <!-- Chargement -->
        <div v-if="loading" class="flex justify-center py-10">
          <span class="loading loading-spinner loading-sm text-[#1a2d4a]"></span>
        </div>

        <!-- Aucun dossier créé pour l'instant -->
        <div v-else-if="profiles.length === 0" class="flex flex-col items-center justify-center text-center px-4 py-10 gap-3">
          <div class="w-14 h-14 rounded-2xl bg-slate-50 border border-dashed border-slate-200 flex items-center justify-center">
            <i class="fas fa-folder-plus text-xl text-slate-300"></i>
          </div>
          <div>
            <p class="text-sm font-semibold text-slate-600">Aucun dossier enregistré</p>
            <p class="text-xs text-slate-400 mt-1 leading-relaxed">
              Remplissez le formulaire ci-contre.<br />
              Vos dossiers apparaîtront ici automatiquement.
            </p>
          </div>
        </div>

        <!-- Cartes profils -->
        <template v-else>
          <transition-group name="card" tag="div" class="space-y-2">
            <div
              v-for="profile in filteredProfiles"
              :key="profile.id"
              class="group flex flex-col gap-2 p-3 rounded-xl border border-slate-100 bg-slate-50/70 hover:bg-white hover:border-[#1a2d4a]/20 hover:shadow-md transition-all cursor-pointer"
              @click="$router.push(`${url}${profile.id}`)"
            >
              <!-- Ligne principale : avatar + nom + flèche -->
              <div class="flex items-center gap-2.5">
                <!-- Avatar initiales -->
                <div
                  class="w-9 h-9 shrink-0 rounded-xl text-white flex items-center justify-center text-xs font-bold"
                  :class="profile.type === 'Soldat' ? 'bg-[#1a2d4a]' : 'bg-[#4D6079]'"
                >
                  {{ getInitials(profile.fullname) }}
                </div>
                <!-- Nom + sous-infos -->
                <div class="flex-1 min-w-0">
                  <p class="text-sm font-bold text-slate-800 truncate leading-tight">{{ profile.fullname }}</p>
                  <p class="text-[11px] text-slate-400 truncate leading-tight mt-0.5">
                    <span v-if="profile.grade">{{ profile.grade }}&thinsp;·&thinsp;</span>
                    <span v-if="profile.profession">{{ profile.profession }}</span>
                    <span v-else>{{ profile.type === 'Soldat' ? 'Militaire' : 'Civil' }}</span>
                  </p>
                </div>
                <i class="fas fa-chevron-right text-slate-200 group-hover:text-[#4D6079] transition-colors text-xs shrink-0"></i>
              </div>

              <!-- Badges statut -->
              <div class="flex items-center gap-1.5 flex-wrap">
                <!-- Type -->
                <span
                  class="inline-flex items-center gap-1 px-1.5 py-0.5 rounded-md text-[9px] font-bold uppercase tracking-wide"
                  :class="profile.type === 'Soldat'
                    ? 'bg-[#1a2d4a]/10 text-[#1a2d4a]'
                    : 'bg-[#4D6079]/10 text-[#4D6079]'"
                >
                  <i class="fas" :class="profile.type === 'Soldat' ? 'fa-shield-halved' : 'fa-user'"></i>
                  {{ profile.type }}
                </span>

                <!-- Décédé -->
                <span v-if="profile.isDeath" class="inline-flex items-center gap-1 px-1.5 py-0.5 rounded-md text-[9px] font-bold bg-zinc-100 text-zinc-500">
                  <i class="fas fa-cross text-[8px]"></i> Décédé
                </span>

                <!-- Statut dossier -->
                <span
                  class="ml-auto inline-flex items-center gap-1 px-1.5 py-0.5 rounded-md text-[9px] font-bold"
                  :class="(profile as any).rejectionObservation
                    ? 'bg-rose-50 text-rose-600 border border-rose-100'
                    : 'bg-emerald-50 text-emerald-600 border border-emerald-100'"
                >
                  <span class="w-1.5 h-1.5 rounded-full" :class="(profile as any).rejectionObservation ? 'bg-rose-400' : 'bg-emerald-400'"></span>
                  {{ (profile as any).rejectionObservation ? 'Rejeté' : 'En cours' }}
                </span>
              </div>

              <!-- Motif rejet (onglet Rejetés seulement) -->
              <div
                v-if="activeTab === 'REJECTEE' && (profile as any).rejectionObservation"
                class="px-2.5 py-1.5 bg-rose-50 rounded-lg text-[10px] text-rose-700 border border-rose-100 line-clamp-2"
              >
                <i class="fas fa-triangle-exclamation mr-1"></i>{{ (profile as any).rejectionObservation }}
              </div>
            </div>
          </transition-group>

          <!-- Aucun résultat de recherche -->
          <div v-if="filteredProfiles.length === 0" class="flex flex-col items-center py-8 text-center text-slate-400 gap-1">
            <i class="fas fa-search text-2xl opacity-20 mb-1"></i>
            <p class="text-xs font-medium">Aucun résultat</p>
            <p class="text-[11px]">pour « {{ searchQuery }} »</p>
          </div>
        </template>
      </div>
    </div>
  </div>
</template>

<style scoped>
.slim-scrollbar::-webkit-scrollbar { width: 3px; }
.slim-scrollbar::-webkit-scrollbar-track { background: transparent; }
.slim-scrollbar::-webkit-scrollbar-thumb { background: #e2e8f0; border-radius: 10px; }
.slim-scrollbar::-webkit-scrollbar-thumb:hover { background: #cbd5e1; }

.card-enter-active, .card-leave-active { transition: all 0.25s ease; }
.card-enter-from, .card-leave-to { opacity: 0; transform: translateY(6px); }
.card-move { transition: transform 0.3s ease; }
</style>
