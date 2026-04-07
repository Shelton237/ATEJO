<script setup lang="ts">
import { ref, onMounted, computed, watch } from 'vue';
import type { Link } from '~/model/Link';
import { warVictimsService } from '~/services/warVictimsService';
import { userService } from '~/services/userService';

// Variables réactives
const role = ref('');
const globalStats = ref<Record<string, any> | null>(null);
const userStats = ref<Record<string, any> | null>(null);
const users = ref<Array<{ id: string; firstName?: string; lastName?: string; username: string }>>([]);
const selectedUser = ref<string | null>(null);

const startDate = ref<string | null>(null); // Date de début pour le filtre
const endDate = ref<string | null>(null);   // Date de fin pour le filtre
const activeRange = ref<number | null>(null);
const quickRanges = [
  { label: '7 jours', days: 7 },
  { label: '30 jours', days: 30 },
  { label: '90 jours', days: 90 },
];

const isLoadingGlobalStats = ref(false);
const isLoadingUserStats = ref(false);
const errorMessage = ref<string | null>(null);

const links = ref<Link[]>([
  { path: '/dashboard', label: 'Accueil', class: 'bg-black text-white px-3 py-1 rounded' },
  { path: '/dashboard/statistique', label: 'STATISTIQUE', class: 'bg-default text-white font-medium px-3 py-1 rounded' },
]);

// Définition de la mise en page
definePageMeta({
  layout: 'home-dashboard',
});

// Gestion de la déconnexion
const handleLogout = async () => {
  await useAuthStore().logout();
};

// Charger les utilisateurs
const loadUsers = async (): Promise<void> => {
  try {
    const response = await userService.getUsers();
    users.value = response?.map((user: any) => ({
      id: user.id || user.userId || user.username,
      username: user.username,
      firstName: user.firstName || user.firstname,
      lastName: user.lastName || user.lastname,
    })) || [];
    if (users.value.length > 0) {
      selectedUser.value = users.value[0].username;
    } else {
      errorMessage.value = 'Aucun utilisateur trouvé.';
    }
  } catch (err) {
    console.error('Erreur lors du chargement des utilisateurs:', err);
    errorMessage.value = 'Impossible de charger les utilisateurs.';
  }
};

watch(selectedUser, (value) => {
  if (value) {
    fetchUserStatistics(value);
  }
});

const applyQuickRange = async (days: number) => {
  const end = new Date();
  const start = new Date();
  start.setDate(end.getDate() - days + 1);
  startDate.value = start.toISOString().slice(0, 10);
  endDate.value = end.toISOString().slice(0, 10);
  activeRange.value = days;
  await refreshAllStatistics();
};

const refreshAllStatistics = async () => {
  await fetchGlobalStatistics();
  if (selectedUser.value) {
    await fetchUserStatistics(selectedUser.value);
  }
};

// Chargement des statistiques globales avec filtre
const fetchGlobalStatistics = async () => {
  try {
    isLoadingGlobalStats.value = true;
    const data = await warVictimsService.getStatistics(startDate.value, endDate.value);
    globalStats.value = data;
    errorMessage.value = null;
  } catch (err) {
    console.error('Erreur lors du chargement des statistiques globales:', err);
    errorMessage.value = 'Impossible de charger les statistiques globales.';
  } finally {
    isLoadingGlobalStats.value = false;
  }
};

// Chargement des statistiques utilisateur avec filtre
const fetchUserStatistics = async (username: string) => {
  try {
    isLoadingUserStats.value = true;
    const data = await warVictimsService.getStatisticsByUsername(username, startDate.value, endDate.value);
    userStats.value = data;
    errorMessage.value = null;
  } catch (err) {
    console.error('Erreur lors du chargement des statistiques utilisateur:', err);
    errorMessage.value = `Impossible de charger les statistiques pour l'utilisateur ${username}.`;
  } finally {
    isLoadingUserStats.value = false;
  }
};

// Réinitialiser les dates et recharger les statistiques
const resetFilters = async () => {
  activeRange.value = null;
  startDate.value = null;
  endDate.value = null;
  await refreshAllStatistics();
};

const selectedUserLabel = computed(() => {
  const user = users.value.find((u) => u.username === selectedUser.value);
  if (!user) return 'Utilisateur';
  const label = [user.firstName, user.lastName].filter(Boolean).join(' ').trim();
  return label || user.username;
});

const validatedCases = computed(() => {
  if (!globalStats.value) return 0;
  return Math.max(globalStats.value.totalVictims - globalStats.value.rejectedVictims, 0);
});

const recordSortMode = ref<'count-desc' | 'count-asc' | 'alpha'>('count-desc');

const globalHighlights = computed(() => {
  if (!globalStats.value) return [];
  const total = globalStats.value.totalVictims || 0;
  const validated = validatedCases.value;
  const acceptance = total ? Math.round((validated / total) * 100) : 0;
  const rejection = total ? Math.round((globalStats.value.rejectedVictims / total) * 100) : 0;
  const deceasedRatio = total ? Math.round((globalStats.value.deceasedVictims / total) * 100) : 0;
  return [
    { label: 'Dossiers enregistrés', value: total, hint: 'Tous statuts confondus', accent: 'bg-blue-500' },
    { label: 'Acceptés', value: validated, hint: `${acceptance}% des dossiers`, accent: 'bg-emerald-500' },
    { label: 'Rejetés', value: globalStats.value.rejectedVictims, hint: `${rejection}% du total`, accent: 'bg-amber-500' },
    { label: 'Décès déclarés', value: globalStats.value.deceasedVictims, hint: `${deceasedRatio}% signalés`, accent: 'bg-rose-500' },
  ];
});

const recordTypeBreakdown = computed(() => {
  if (!globalStats.value?.victimsByRecordType) return [];
  const total = globalStats.value.totalVictims || 1;
  return Object.entries(globalStats.value.victimsByRecordType)
    .map(([label, count]) => ({
      label,
      count: count as number,
      percentage: Math.round(((count as number) / total) * 100),
    }))
    .sort((a, b) => b.count - a.count);
});

const genderBreakdown = computed(() => {
  if (!globalStats.value?.victimsByGender) return [];
  const total = globalStats.value.totalVictims || 1;
  return Object.entries(globalStats.value.victimsByGender).map(([gender, count]) => ({
    label: gender,
    count: count as number,
    percentage: Math.round(((count as number) / total) * 100),
  }));
});

const regionLeaders = computed(() => {
  if (!globalStats.value?.victimsByResidenceRegion) return [];
  return Object.entries(globalStats.value.victimsByResidenceRegion)
    .map(([region, count]) => ({ region: region || 'Non spécifiée', count: count as number }))
    .sort((a, b) => b.count - a.count)
    .slice(0, 5);
});

const userContributionBreakdown = computed(() => {
  if (!userStats.value?.victimsByRecordType) return [];
  const total = userStats.value.totalVictims || 1;
  return Object.entries(userStats.value.victimsByRecordType).map(([label, count]) => ({
    label,
    count: count as number,
    percentage: Math.round(((count as number) / total) * 100),
  }));
});

// Initialisation
onMounted(() => {
  const currentUser = JSON.parse(localStorage.getItem('CURRENT_USER') || '{}');
  role.value = currentUser.role || '';
  fetchGlobalStatistics();
  loadUsers();
});
</script>

<template>
  <div class="bg-gray-200 relative transition-all">
    <!-- Header -->
    <Header title="STATISTIQUES" />

    <!-- Main Layout -->
    <div class="container mx-auto flex flex-col md:flex-row gap-6 mt-8 px-4 pt-[96px]">
      <!-- Section principale -->
      <div class="flex-1">
        <div class="flex flex-col gap-5 mx-auto">
          <!-- Breadcrumb -->
          <div class="flex items-center justify-between">
            <Breadcrumb title="TABLEAU DE BORD" :links="links" type="war-victims" />
          </div>
          <!-- Filtrage des statistiques -->
          <div class="bg-white p-6 shadow-md rounded-xl space-y-4">
            <div class="flex flex-wrap items-center gap-3">
              <span class="text-sm font-semibold text-slate-600 mr-2">Plages rapides :</span>
              <button
                v-for="range in quickRanges"
                :key="range.days"
                class="px-4 py-2 rounded-full border border-slate-200 text-sm font-medium transition"
                :class="activeRange === range.days ? 'bg-default text-white border-default' : 'bg-white text-slate-700 hover:bg-slate-100'"
                @click="applyQuickRange(range.days)"
              >
                {{ range.label }}
              </button>
            </div>
            <div class="flex flex-wrap items-center gap-6">
              <div class="flex flex-col w-full sm:w-auto">
                <label for="startDate" class="block text-sm font-medium text-gray-700 mb-1">Date de début</label>
                <input
                  type="date"
                  id="startDate"
                  v-model="startDate"
                  class="border border-gray-200 rounded-lg px-4 py-2 focus:ring focus:ring-blue-300 focus:border-blue-500 transition-all"
                />
              </div>
              <div class="flex flex-col w-full sm:w-auto">
                <label for="endDate" class="block text-sm font-medium text-gray-700 mb-1">Date de fin</label>
                <input
                  type="date"
                  id="endDate"
                  v-model="endDate"
                  class="border border-gray-200 rounded-lg px-4 py-2 focus:ring focus:ring-blue-300 focus:border-blue-500 transition-all"
                />
              </div>
              <div class="ml-auto flex gap-3">
                <button class="btn btn-sm text-white bg-default" @click="refreshAllStatistics">
                  Actualiser
                </button>
                <button class="btn btn-sm text-black bg-white border border-slate-200" @click="resetFilters">
                  Réinitialiser
                </button>
              </div>
            </div>
          </div>

            <!-- Affichage des erreurs -->
          <div v-if="errorMessage" class="fixed top-20 left-1/2 transform -translate-x-1/2 z-50">
            <Alert v-if="errorMessage" type="error" :message="errorMessage" />
        </div>
          <!-- Statistiques globales -->
          <div v-if="!isLoadingGlobalStats && globalStats" class="space-y-6">
            <div class="grid grid-cols-1 md:grid-cols-2 xl:grid-cols-4 gap-4">
              <div
                v-for="card in globalHighlights"
                :key="card.label"
                class="rounded-2xl p-4 bg-white border border-slate-100 shadow-sm"
              >
                <p class="text-sm text-slate-500">{{ card.label }}</p>
                <p class="text-3xl font-semibold text-slate-900 mt-2">{{ card.value }}</p>
                <p class="text-xs text-slate-400 flex items-center gap-2 mt-2">
                  <span :class="['inline-block w-2 h-2 rounded-full', card.accent]"></span>
                  {{ card.hint }}
                </p>
              </div>
            </div>

            <div class="grid grid-cols-1 xl:grid-cols-3 gap-6">
              <div class="p-5 bg-white rounded-2xl border border-slate-100 shadow">
                <h3 class="text-lg font-semibold text-slate-800 mb-4">Répartition par type de dossier</h3>
                <div class="space-y-3">
                  <div v-for="item in recordTypeBreakdown" :key="item.label">
                    <div class="flex justify-between text-sm font-medium text-slate-600">
                      <span>{{ item.label }}</span>
                      <span>{{ item.count }}</span>
                    </div>
                    <div class="h-2 bg-slate-100 rounded-full overflow-hidden mt-1">
                      <div class="h-full bg-default rounded-full" :style="{ width: `${item.percentage}%` }"></div>
                    </div>
                  </div>
                </div>
              </div>

              <div class="p-5 bg-white rounded-2xl border border-slate-100 shadow">
                <h3 class="text-lg font-semibold text-slate-800 mb-4">Répartition par genre</h3>
                <div class="flex flex-wrap gap-3">
                  <div
                    v-for="gender in genderBreakdown"
                    :key="gender.label"
                    class="px-4 py-3 rounded-2xl border border-slate-200 flex flex-col"
                  >
                    <span class="text-sm font-semibold text-slate-700">{{ gender.label }}</span>
                    <span class="text-xl font-bold text-default">{{ gender.count }}</span>
                    <span class="text-xs text-slate-500">{{ gender.percentage }}% du total</span>
                  </div>
                </div>
              </div>

              <div class="p-5 bg-white rounded-2xl border border-slate-100 shadow">
                <h3 class="text-lg font-semibold text-slate-800 mb-4">Top régions actives</h3>
                <ul class="space-y-3">
                  <li
                    v-for="(region, index) in regionLeaders"
                    :key="region.region"
                    class="flex items-center justify-between text-sm"
                  >
                    <div class="flex items-center gap-3">
                      <span class="w-6 h-6 rounded-full bg-default/10 text-default font-semibold flex items-center justify-center">
                        {{ index + 1 }}
                      </span>
                      <span class="font-medium text-slate-700">{{ region.region }}</span>
                    </div>
                    <span class="font-semibold text-slate-900">{{ region.count }}</span>
                  </li>
                </ul>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- Barre latérale -->
      <aside class="w-96 bg-white shadow-2xl p-6 h-screen overflow-y-auto">
        <div class="flex flex-col gap-6">
          <div class="flex justify-between items-center">
            <h3 class="text-2xl font-bold text-gray-800">Statistiques de l'Utilisateur</h3>
            <img src="~/assets/images/logo-2-black.svg" alt="Logo ATEJO" class="h-8" />
          </div>

          <!-- Sélecteur utilisateur -->
          <div class="space-y-4">
            <label for="user-select" class="block text-gray-600 font-medium">Sélectionner un utilisateur</label>
            <FormKit
              type="select"
              id="user"
              v-model="selectedUser"
              :options="users.map(user => ({ label: `${user.firstName ?? ''} ${user.lastName ?? ''}`.trim() || user.username, value: user.username }))"
              class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:ring focus:ring-blue-200"
            />
          </div>

          <!-- Statistiques utilisateur -->
          <div v-if="!isLoadingUserStats && userStats" class="space-y-6">
            <div class="rounded-2xl border border-slate-100 p-4 bg-slate-50">
              <p class="text-xs uppercase tracking-[0.2em] text-slate-500">Synthèse</p>
              <p class="text-lg font-semibold text-slate-900">{{ selectedUserLabel }}</p>
            </div>
            <div class="grid grid-cols-2 gap-4">
              <div class="stat-card bg-gray-50 shadow rounded-lg p-4">
                <h4 class="text-gray-600 font-semibold">Total</h4>
                <p class="text-2xl font-bold text-blue-600">{{ userStats.totalVictims }}</p>
              </div>
              <div class="stat-card bg-gray-50 shadow rounded-lg p-4">
                <h4 class="text-gray-600 font-semibold">Validées</h4>
                <p class="text-2xl font-bold text-emerald-600">{{ userStats.totalVictims -  userStats.rejectedVictims }}</p>
              </div>
              <div class="stat-card bg-gray-50 shadow rounded-lg p-4">
                <h4 class="text-gray-600 font-semibold">Décès</h4>
                <p class="text-2xl font-bold text-red-600">{{ userStats.deceasedVictims }}</p>
              </div>
              <div class="stat-card bg-gray-50 shadow rounded-lg p-4">
                <h4 class="text-gray-600 font-semibold">Non Validées</h4>
                <p class="text-2xl font-bold text-amber-600">{{ userStats.rejectedVictims }}</p>
              </div>
            </div>
            <div v-if="userContributionBreakdown.length" class="space-y-3">
              <h4 class="text-sm font-semibold text-slate-600">Répartition par rubrique</h4>
              <div
                v-for="item in userContributionBreakdown"
                :key="item.label"
                class="bg-white border border-slate-100 rounded-xl p-3"
              >
                <div class="flex justify-between text-sm text-slate-600">
                  <span>{{ item.label }}</span>
                  <span>{{ item.count }}</span>
                </div>
                <div class="h-2 bg-slate-100 rounded-full mt-2 overflow-hidden">
                  <div class="h-full bg-default rounded-full" :style="{ width: `${item.percentage}%` }"></div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </aside>
    </div>
    <div class="font-bold text-center mt-8">copyright &copy; <span class="text-black/90">
      Ministère de la défense du Cameroun | SED/CAVG</span> by ZTechnologies
      </div>
  </div>
</template>
