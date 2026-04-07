<script setup lang="ts">
import { ref, onMounted, computed } from 'vue';
import type { Profile } from '~/model/types/Profile';
import type { Link } from '~/model/Link';
import { warVictimsService } from '../../../../services/warVictimsService';

const profiles = ref<Profile[]>([]);
const links = ref<Link[]>([
  { path: '/dashboard', label: 'Accueil', class: 'bg-black text-white px-3 py-1' },
  { path: '/dashboard/veterans', label: 'ANCIEN COMBATTANT', class: 'bg-default text-white font-medium px-3 py-1' },
  { path: '#', label: 'CREATION', class: 'bg-gray-default text-black font-medium px-3 py-1' },
]);

const currentUser = ref<{ username: string; userFullname: string } | null>(null);

// Initialisation d'un profil vide pour la réinitialisation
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
  recordType: 'ANCIEN_COMBATTANT',
  isDeath: false,
  grade: '',
  phoneNumber: '',
  documents: [],
};

const loading = ref(false);
const currentProfile = ref<Profile>({ ...initialProfile });
const errorMessage = ref<string | null>(null);
const successMessage = ref<string | null>(null);
const formRef = ref<InstanceType<typeof WarVictimsForm> | null>(null);
const lastSync = ref<Date | null>(null);
const photoInputRef = ref<HTMLInputElement | null>(null);

let isMounted = false; // Empêche les appels multiples

// Gestion stricte de la récupération de l'utilisateur
onMounted(async () => {
  if (isMounted) return; // Empêche les appels multiples à cause de remounts
  isMounted = true;

  try {
    const storedUser = localStorage.getItem('CURRENT_USER');
    if (!storedUser) {
      throw new Error('Aucun utilisateur trouvé dans localStorage.');
    }

    const parsedUser = JSON.parse(storedUser);

    if (!parsedUser.username) {
      throw new Error('Le nom d\'utilisateur est introuvable dans les données enregistrées.');
    }

    currentUser.value = parsedUser;

    // Met à jour le profil initial et charge les anciens combattants
    initialProfile.username = parsedUser.username;
    currentProfile.value = { ...initialProfile };
    await loadLatestWarVictims();
  } catch (error) {
    handleError(error instanceof Error ? error.message : 'Une erreur s\'est produite lors de l\'initialisation.');
  }
});


// Charger les profils des dernières anciens combattants
async function loadLatestWarVictims() {
  if (!currentUser.value || !currentUser.value.username) {
    handleError('Impossible de charger les victimes : nom d\'utilisateur introuvable.');
    return;
  }

  if (loading.value) return; // Empêche les appels simultanés

  try {
    loading.value = true;

    // Appel au service pour récupérer les dernières victimes
    const warVictims = await warVictimsService.getLatestWarVictims(
      'ANCIEN_COMBATTANT',
      currentUser.value.username
    );

    // Met à jour les profils avec les données récupérées
    profiles.value = warVictims;
    lastSync.value = new Date();
  } catch (error) {
    console.error('Erreur lors du chargement des dernières anciens combattants :', error);
    handleError('Erreur lors du chargement des dernières anciens combattants.');
  } finally {
    loading.value = false;
  }
}


// Crée un nouveau profil de ancien combattant
async function createWarVictim(isEditing: boolean, profile: Profile) {

  if (!profile) {
    handleError('Aucun profil fourni pour la création.');
    return;
  }
  
  resetMessages();

  if (loading.value) return; // Empêche les appels simultanés

  try {
    loading.value = true;
    await warVictimsService.createWarVictim(profile);
    successMessage.value = 'La ancien combattant a été enregistrée avec succès.';
    resetForm();
    await loadLatestWarVictims();
  } catch (err: any) {
    const status = err?.statusCode || err?.response?.status || err?.status;
    if (status === 409) {
      try {
        const existing = await warVictimsService.findExistingWarVictim({
          username: currentUser.value?.username,
          fullname: profile.fullname,
          matricule: profile.matricule,
          recordType: profile.recordType,
        });
        if (existing?.id) {
          await warVictimsService.updateWarVictim(String(existing.id), { ...profile, id: existing.id });
          successMessage.value = 'Profil existant mis à jour avec succès.';
          resetForm();
          await loadLatestWarVictims();
          return;
        }
        errorMessage.value = 'Données déjà enregistrées';
      } catch (updateErr) {
        console.error(updateErr);
        errorMessage.value = 'Données déjà enregistrées';
      }
    } else {
      errorMessage.value = err instanceof Error ? err.message : 'Une erreur est survenue lors de la création de la ancien combattant.';
    }
  } finally {
    loading.value = false;
  }
}

// Réinitialise le formulaire
function resetForm() {
  currentProfile.value = { ...initialProfile };
  if (formRef.value && typeof formRef.value.resetForm === 'function') {
    formRef.value.resetForm(initialProfile);
  }
}

// Réinitialise les messages
function resetMessages() {
  errorMessage.value = null;
  successMessage.value = null;
}

// Gère les erreurs générales
function handleError(message: string) {
  errorMessage.value = message;
}

function triggerPhotoUpload() {
  photoInputRef.value?.click();
}

function handlePhotoUpload(event: Event) {
  const input = event.target as HTMLInputElement;
  const file = input?.files?.[0];
  if (!file) return;

  const reader = new FileReader();
  reader.onload = () => {
    currentProfile.value.photoBase64 = reader.result as string;
  };
  reader.readAsDataURL(file);
}

function clearPhoto() {
  currentProfile.value.photoBase64 = '';
  if (photoInputRef.value) {
    photoInputRef.value.value = '';
  }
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
    ? new Intl.DateTimeFormat('fr-FR', {
        dateStyle: 'medium',
        timeStyle: 'short',
      }).format(lastSync.value)
    : 'Aucune synchronisation'
);

const userDisplayName = computed(() => currentUser.value?.userFullname || 'Utilisateur connecté');
const userIdentifier = computed(() => currentUser.value?.username || '---');
const userInitials = computed(() => {
  const label = currentUser.value?.userFullname || currentUser.value?.username || 'AC';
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
    <Header :title="'ANCIEN COMBATTANT'" />
    <main class="relative pt-[90px] pb-12 px-4 sm:px-6 lg:px-10">
      <div class="mx-auto max-w-6xl space-y-6">
        <Breadcrumb :title="'ANCIEN COMBATTANT'" :links="links" type="veterans" />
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
                      Profil ANCIEN COMBATTANT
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
                      <p class="text-xs text-rose-500">Rejetés</p>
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
                  :isEditing="false"
                  @submit="(isEditing, profile) => createWarVictim(isEditing, profile)"
                />
              </div>
              <p class="px-6 pb-6 text-center text-xs text-slate-400">
                © Ministère de la Défense du Cameroun — SED/CAVG · Plateforme ATEJO développée par ZTechnologies
              </p>
            </div>
          </div>

          <aside class="space-y-6 xl:col-span-4">
            <div class="rounded-2xl border border-slate-100 bg-white/90 p-5 shadow-md">
              <div class="flex items-start justify-between">
                <div>
                  <p class="text-xs uppercase tracking-[0.3em] text-slate-400">Synchronisation</p>
                  <p class="mt-1 text-lg font-semibold text-slate-900">Suivi des dossiers récents</p>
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
                  Dernière synchronisation&nbsp;: <span class="font-medium">{{ formattedLastSync }}</span>
                </p>
                <p class="flex items-center gap-2">
                  <span class="h-2 w-2 rounded-full bg-emerald-400"></span>
                  Ces indicateurs reflètent vos créations des dernières heures.
                </p>
              </div>
            </div>
            <WarVictimsList
              :profiles="profiles"
              :loading="loading"
              :url="'/dashboard/veterans/form/edit/'"
              :title="'Dossiers récents'"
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
