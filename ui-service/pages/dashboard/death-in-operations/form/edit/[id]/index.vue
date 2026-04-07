<script setup lang="ts">
import { ref, onMounted, computed } from 'vue';
import type { Profile } from '~/model/types/Profile';
import type { Link } from '~/model/Link';
import { useRoute } from 'vue-router';
import { warVictimsService } from '../../../../../../services/warVictimsService';

const route = useRoute();

const profiles = ref<Profile[]>([]);
const links = ref<Link[]>([
  { path: '/dashboard', label: 'Accueil', class: 'bg-black text-white px-3 py-1' },
  { path: '/dashboard/death-in-operations', label: 'MORTS EN OPERATION', class: 'bg-default text-white font-medium px-3 py-1' },
  { path: '#', label: 'MODIFICATION', class: 'bg-gray-default text-black font-medium px-3 py-1' },
]);

const loading = ref(false);
const initialProfile: Profile = {
  id: 0,
  fullname: '',
  birthDate: '',
  birthPlace: '',
  gender: 'Masculin',
  profession: '',
  matricule: '',
  username: '',
  userFullname: '',
  residenceRegion: '',
  residenceOrigin: '',
  civilDiploma: '',
  militaryDiploma: '',
  campaignOrMilitaryOperation: '',
  retirementActNumber: '',
  occupationOrReconversionActivity: '',
  healthStatus: '',
  deathDate: '',
  type: 'Civil',
  recordType: 'MORT_EN_OPERATIONS',
  isDeath: true,
  grade: '',
  phoneNumber: '',
  documents: [],
};

const currentProfile = ref<Profile>({ ...initialProfile });
const errorMessage = ref<string | null>(null);
const successMessage = ref<string | null>(null);
const formRef = ref<InstanceType<typeof WarVictimsForm> | null>(null);
const currentUser = ref<{ username: string; userFullname?: string } | null>(null);
const lastSync = ref<Date | null>(null);

let isMounted = false;

onMounted(async () => {
  if (isMounted) return;
  isMounted = true;
  try {
    const storedUser = localStorage.getItem('CURRENT_USER');
    if (!storedUser) throw new Error('Aucun utilisateur trouve dans localStorage.');
    const parsedUser = JSON.parse(storedUser);
    if (!parsedUser.username) throw new Error("Nom d'utilisateur introuvable.");
    currentUser.value = parsedUser;
    initialProfile.username = parsedUser.username;
    currentProfile.value = { ...initialProfile };
    await loadLatestWarVictims();
    const profileId = route.params.id as string;
    if (profileId) {
      await loadProfile(profileId);
    }
  } catch (error) {
    handleError(error instanceof Error ? error.message : "Une erreur est survenue lors de l'initialisation.");
  }
});

async function loadProfile(id: string) {
  try {
    loading.value = true;
    const response = await warVictimsService.getWarVictimById(id);
    if (!response) throw new Error('Profil introuvable.');
    currentProfile.value = { ...initialProfile, ...response };
  } catch (error) {
    handleError('Erreur lors du chargement du profil.');
  } finally {
    loading.value = false;
  }
}

async function loadLatestWarVictims() {
  if (!currentUser.value?.username) {
    handleError('Utilisateur introuvable pour charger les dossiers.');
    return;
  }
  if (loading.value) return;
  try {
    loading.value = true;
    const warVictims = await warVictimsService.getLatestWarVictims('MORT_EN_OPERATIONS', currentUser.value.username);
    profiles.value = warVictims || [];
    lastSync.value = new Date();
  } catch (error) {
    handleError('Erreur lors du chargement des dossiers recents.');
  } finally {
    loading.value = false;
  }
}

async function updateWarVictim(isEditing: boolean, profile: Profile) {
  resetMessages();
  if (!profile?.id) {
    handleError('Profil invalide ou identifiant manquant.');
    return;
  }
  try {
    loading.value = true;
    await warVictimsService.updateWarVictim(String(profile.id), profile);
    successMessage.value = 'Profil mis a jour avec succes.';
    await loadLatestWarVictims();
  } catch (error) {
    handleError(error instanceof Error ? error.message : 'Une erreur est survenue lors de la mise a jour.');
  } finally {
    loading.value = false;
  }
}

function resetMessages() {
  errorMessage.value = null;
  successMessage.value = null;
}

function handleError(message: string) {
  console.error(message);
  errorMessage.value = message;
}

const stats = computed(() => {
  const rejected = profiles.value.filter((profile) => !!profile.rejectionObservation).length;
  const pending = profiles.value.length - rejected;
  return {
    total: profiles.value.length,
    rejected,
    pending: pending < 0 ? 0 : pending,
  };
});

const formattedLastSync = computed(() =>
  lastSync.value
    ? new Intl.DateTimeFormat('fr-FR', { dateStyle: 'medium', timeStyle: 'short' }).format(lastSync.value)
    : 'Aucune synchronisation',
);

const userDisplayName = computed(() => currentUser.value?.userFullname || 'Utilisateur connecte');
const userIdentifier = computed(() => currentUser.value?.username || '---');
const userInitials = computed(() => {
  const label = currentUser.value?.userFullname || currentUser.value?.username || 'MO';
  return label
    .split(' ')
    .map((part) => part.charAt(0))
    .join('')
    .slice(0, 2)
    .toUpperCase();
});
</script>

<template>
  <div class="relative min-h-screen bg-slate-50">
    <div class="absolute inset-0 -z-10 bg-gradient-to-br from-slate-100 via-slate-50 to-slate-100">
      <div class="absolute inset-y-0 right-0 w-1/2 bg-[radial-gradient(circle_at_top,_rgba(57,130,255,0.08),_transparent_55%)]"></div>
      <div class="absolute inset-0 opacity-40 mix-blend-multiply">
        <img src="~/assets/images/dead.png" alt="" class="absolute left-0 bottom-0 max-w-xs pointer-events-none select-none" />
        <img src="~/assets/images/victim.png" alt="" class="absolute right-4 bottom-0 max-w-xs pointer-events-none select-none" />
      </div>
    </div>
    <Header :title="'MORTS EN OPERATION'" />
    <main class="relative pt-[90px] pb-12 px-4 sm:px-6 lg:px-10">
      <div class="mx-auto max-w-6xl space-y-6">
        <Breadcrumb :title="'MORTS EN OPERATION'" :links="links" type="war-victims" />
        <Alert v-if="errorMessage" type="error" :message="errorMessage" />
        <Alert v-if="successMessage" type="success" :message="successMessage" />

        <section class="grid gap-6 xl:grid-cols-12">
          <div class="space-y-6 xl:col-span-8">
            <div class="bg-white/95 backdrop-blur rounded-2xl shadow-xl border border-slate-100">
              <div class="flex flex-wrap items-center gap-6 border-b border-slate-100 p-6">
                <div class="flex-1 min-w-[220px] space-y-2">
                  <p class="text-xs uppercase tracking-[0.3em] text-slate-400">Agent en session</p>
                  <p class="text-2xl font-semibold text-slate-900">{{ userDisplayName }}</p>
                  <p class="text-sm text-slate-500">
                    Identifiant&nbsp;:
                    <span class="font-semibold text-default">{{ userIdentifier }}</span>
                  </p>
                  <div class="flex flex-wrap items-center gap-4 text-sm text-slate-500">
                    <span class="inline-flex items-center gap-2">
                      <span class="inline-flex h-10 w-10 items-center justify-center rounded-full bg-default/10 text-default font-semibold">
                        {{ userInitials }}
                      </span>
                      Edition d'un dossier MORT EN OPERATION
                    </span>
                    <span class="hidden sm:inline-flex items-center gap-2">
                      <span class="h-2 w-2 rounded-full bg-emerald-400 animate-pulse"></span>
                      {{ formattedLastSync }}
                    </span>
                  </div>
                </div>
                <div class="flex flex-col gap-2 text-sm text-slate-500">
                  <span class="text-xs uppercase tracking-[0.2em] text-slate-400">Statistiques</span>
                  <div class="flex gap-4">
                    <div class="rounded-xl bg-slate-100 px-4 py-2 text-center">
                      <p class="text-xs text-slate-500">Total</p>
                      <p class="text-xl font-semibold text-slate-900">{{ stats.total }}</p>
                    </div>
                    <div class="rounded-xl bg-emerald-50 px-4 py-2 text-center">
                      <p class="text-xs text-emerald-500">En cours</p>
                      <p class="text-xl font-semibold text-emerald-600">{{ stats.pending }}</p>
                    </div>
                    <div class="rounded-xl bg-rose-50 px-4 py-2 text-center">
                      <p class="text-xs text-rose-500">Rejetes</p>
                      <p class="text-xl font-semibold text-rose-600">{{ stats.rejected }}</p>
                    </div>
                  </div>
                </div>
              </div>
              <div class="p-6">
                <WarVictimsForm
                  ref="formRef"
                  :currentProfile="currentProfile"
                  :loading="loading"
                  :isEditing="true"
                  @submit="(isEditing, profile) => updateWarVictim(isEditing, profile)"
                />
              </div>
              <p class="px-6 pb-6 text-center text-xs text-slate-400">
                &copy; Ministere de la Defense du Cameroun &ndash; SED/CAVG &copy; Plateforme ATEJO developpee par ZTechnologies
              </p>
            </div>
          </div>

          <aside class="space-y-6 xl:col-span-4">
            <div class="rounded-2xl border border-slate-100 bg-white/90 p-5 shadow-md">
              <div class="flex items-start justify-between">
                <div>
                  <p class="text-xs uppercase tracking-[0.3em] text-slate-400">Synchronisation</p>
                  <p class="mt-1 text-lg font-semibold text-slate-900">Suivi des dossiers recents</p>
                </div>
                <button
                  class="btn btn-sm btn-outline border-default/30 text-default hover:bg-default hover:text-white"
                  :disabled="loading"
                  @click="loadLatestWarVictims"
                >
                  <span v-if="loading" class="loading loading-spinner loading-xs mr-1"></span>
                  Actualiser
                </button>
              </div>
              <div class="mt-4 space-y-3 text-sm text-slate-600">
                <p class="flex items-center gap-2">
                  <span class="h-2 w-2 rounded-full bg-default"></span>
                  Derniere synchronisation&nbsp;: <span class="font-medium">{{ formattedLastSync }}</span>
                </p>
                <p class="flex items-center gap-2">
                  <span class="h-2 w-2 rounded-full bg-emerald-400"></span>
                  Vos modifications apparaissent automatiquement dans la liste de droite.
                </p>
              </div>
            </div>
            <WarVictimsList
              :profiles="profiles"
              :loading="loading"
              :url="'/dashboard/death-in-operations/form/edit/'"
              :title="'Dossiers recents'"
              :loadLatestWarVictims="loadLatestWarVictims"
            />
          </aside>
        </section>
      </div>
    </main>
  </div>
</template>

<style scoped>
.btn-outline {
  border: 1px solid #e5e7eb;
  color: #475569;
  background-color: transparent;
  transition: color 0.2s ease, border-color 0.2s ease, background-color 0.2s ease;
}

.btn-outline:hover {
  border-color: #4d6079;
  color: #4d6079;
  background-color: rgba(77, 96, 121, 0.08);
}
</style>
