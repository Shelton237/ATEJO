<script setup lang="ts">
import { ref, computed } from 'vue';
import type { Profile } from '~/model/types/Profile';

function formatDate(dateString: string): string {
  if (!dateString) return 'Date inconnue';
  const date = new Date(dateString);
  if (isNaN(date.getTime())) return 'Date invalide';
  const day = String(date.getDate()).padStart(2, '0');
  const month = String(date.getMonth() + 1).padStart(2, '0');
  const year = date.getFullYear();
  return `${day}-${month}-${year}`;
}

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

const rejectedProfiles = computed(() =>
  props.profiles
    .filter((profile) => !!profile.rejectionObservation)
    .filter((profile) =>
      profile.fullname.toLowerCase().includes(searchQuery.value.toLowerCase()) ||
      profile.profession?.toLowerCase().includes(searchQuery.value.toLowerCase())
    )
);

const pendingProfiles = computed(() =>
  props.profiles
    .filter((profile) => !profile.rejectionObservation)
    .filter((profile) =>
      profile.fullname.toLowerCase().includes(searchQuery.value.toLowerCase()) ||
      profile.profession?.toLowerCase().includes(searchQuery.value.toLowerCase())
    )
);

const stats = computed(() => ({
  total: props.profiles.length,
  rejected: rejectedProfiles.value.length,
  pending: pendingProfiles.value.length,
}));

const hasNoData = computed(() => !props.loading && props.profiles.length === 0);

async function refreshList() {
  if (refreshing.value) return;
  try {
    refreshing.value = true;
    await props.loadLatestWarVictims();
  } finally {
    refreshing.value = false;
  }
}
</script>

<template>
  <div class="flex h-full w-full flex-col rounded-2xl border border-slate-100 bg-white/95 p-6 shadow-lg backdrop-blur">
    <header class="space-y-3 border-b border-slate-100 pb-4">
      <div class="flex flex-wrap items-start justify-between gap-3">
        <div>
          <p class="text-[0.65rem] uppercase tracking-[0.4em] text-slate-400">Pilotage</p>
          <h3 class="text-2xl font-semibold text-slate-900">{{ title }}</h3>
          <p class="text-sm text-slate-500">Aperçu instantané des profils récemment créés ou rejetés.</p>
        </div>
        <div class="flex items-center gap-2">
          <NuxtLink to="/help" class="btn btn-sm btn-ghost text-slate-500 hover:text-default">
            <IconHelp class="h-4 w-4" />
            Aide
          </NuxtLink>
          <button
            class="btn btn-sm btn-primary"
            :disabled="refreshing || loading"
            @click="refreshList"
          >
            <span v-if="refreshing || loading" class="loading loading-spinner loading-xs mr-1"></span>
            Actualiser
          </button>
        </div>
      </div>
      <div class="flex flex-wrap gap-3 text-xs font-semibold text-slate-600">
        <span class="stat-chip">
          Total
          <strong>{{ stats.total }}</strong>
        </span>
        <span class="stat-chip stat-chip--success">
          Validation en cours
          <strong>{{ stats.pending }}</strong>
        </span>
        <span class="stat-chip stat-chip--danger">
          Rejetées
          <strong>{{ stats.rejected }}</strong>
        </span>
      </div>
    </header>

    <div class="mt-4">
      <label class="text-xs uppercase tracking-[0.3em] text-slate-400">Rechercher</label>
      <div class="mt-2 relative">
        <input
          type="text"
          v-model="searchQuery"
          placeholder="Nom, corps, grade..."
          class="search-input"
        />
        <span class="pointer-events-none absolute right-3 top-1/2 -translate-y-1/2 text-slate-400">
          <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
            <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="m21 21-4.35-4.35M10 18a8 8 0 1 1 0-16 8 8 0 0 1 0 16Z" />
          </svg>
        </span>
      </div>
    </div>

    <div class="mt-4 flex flex-wrap gap-2">
      <button
        class="pill-button"
        :class="{ 'pill-button--active': activeTab === 'REJECTEE' }"
        @click="activeTab = 'REJECTEE'"
      >
        Rejetées ({{ rejectedProfiles.length }})
      </button>
      <button
        class="pill-button"
        :class="{ 'pill-button--active': activeTab === 'EN ATTENTE' }"
        @click="activeTab = 'EN ATTENTE'"
      >
        Validation en cours ({{ pendingProfiles.length }})
      </button>
    </div>

    <div class="mt-5 flex-1">
      <div v-if="loading" class="flex h-48 items-center justify-center text-slate-400">
        <span class="loading loading-bars loading-lg mr-3"></span> Chargement des profils...
      </div>

      <div v-else-if="hasNoData" class="flex h-48 flex-col items-center justify-center text-center text-slate-400">
        <p class="text-base font-medium">Aucun dossier enregistré pour le moment.</p>
        <p class="text-sm">Les derniers ajouts s’afficheront automatiquement ici après création.</p>
      </div>

      <div
        v-else
        class="slim-scrollbar space-y-4 overflow-y-auto pr-1 max-h-[28rem]"
      >
        <article
          v-for="(profile, index) in activeTab === 'REJECTEE' ? rejectedProfiles : pendingProfiles"
          :key="profile.id || index"
          class="rounded-2xl border border-slate-100 bg-slate-50/60 p-4 shadow-sm transition hover:border-default/50 hover:bg-white"
        >
          <div class="flex flex-wrap items-center gap-3">
            <div class="flex h-12 w-12 items-center justify-center rounded-full bg-white text-base font-semibold text-default uppercase">
              {{ (profile.fullname ?? '').split(' ').map(part => part.charAt(0)).join('').slice(0, 2) }}
            </div>
            <div class="flex-1 min-w-[180px]">
              <p class="text-base font-semibold text-slate-900 truncate">{{ profile.fullname }}</p>
              <p class="text-sm text-slate-500">
                {{ profile.profession || 'Corps non renseigné' }}
                <span class="mx-2 text-slate-300">•</span>
                {{ formatDate(profile.birthDate) || 'Date inconnue' }}
              </p>
              <p v-if="profile.phoneNumber" class="text-xs text-slate-400">
                {{ profile.phoneNumber }}
              </p>
            </div>
            <span
              class="rounded-full px-3 py-1 text-xs font-semibold"
              :class="activeTab === 'REJECTEE' ? 'bg-rose-100 text-rose-600' : 'bg-emerald-100 text-emerald-600'"
            >
              {{ activeTab === 'REJECTEE' ? 'Rejetée' : 'En validation' }}
            </span>
            <NuxtLink
              :to="`${url}${profile.id}`"
              class="btn btn-sm btn-outline border-default/40 text-default hover:bg-default hover:text-white"
            >
              Modifier
            </NuxtLink>
          </div>
          <p class="mt-3 text-sm text-slate-600 break-words">
            <strong>Note :</strong>
            {{ profile.rejectionObservation || 'Pas d’observation renseignée.' }}
          </p>
        </article>
      </div>
    </div>
  </div>
</template>

<style scoped>
.pill-button {
  border: 1px solid #e5e7eb;
  border-radius: 9999px;
  padding: 0.375rem 1rem;
  font-size: 0.875rem;
  font-weight: 600;
  color: #64748b;
  transition: all 0.2s ease;
}

.pill-button--active {
  border-color: rgba(77, 96, 121, 0.6);
  background-color: rgba(77, 96, 121, 0.1);
  color: #4d6079;
}

.stat-chip {
  display: inline-flex;
  align-items: center;
  gap: 0.5rem;
  border-radius: 9999px;
  border: 1px solid #e5e7eb;
  padding: 0.25rem 0.75rem;
}

.stat-chip--success {
  border-color: #a7f3d0;
  background-color: #ecfdf5;
  color: #047857;
}

.stat-chip--danger {
  border-color: #fecdd3;
  background-color: #fff1f2;
  color: #be123c;
}

.search-input {
  width: 100%;
  border-radius: 0.75rem;
  border: 1px solid #e5e7eb;
  background-color: rgba(255, 255, 255, 0.8);
  padding: 0.625rem 1rem;
  font-size: 0.875rem;
  color: #475569;
  transition: border-color 0.2s ease, box-shadow 0.2s ease;
}

.search-input:focus {
  border-color: #4d6079;
  outline: none;
  box-shadow: 0 0 0 2px rgba(77, 96, 121, 0.2);
}

.slim-scrollbar::-webkit-scrollbar {
  width: 6px;
}
.slim-scrollbar::-webkit-scrollbar-thumb {
  background: rgba(100, 116, 139, 0.4);
  border-radius: 999px;
}
.slim-scrollbar::-webkit-scrollbar-track {
  background: transparent;
}
</style>
