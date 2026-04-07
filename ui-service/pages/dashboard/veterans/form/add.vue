<script setup lang="ts">
import { ref, onMounted, computed } from 'vue';
import type { Profile } from '~/model/types/Profile';
import type { Link } from '~/model/Link';
import { warVictimsService } from '../../../../services/warVictimsService';
import Wizard from '~/components/WarVictims/Wizard.vue';

const profiles = ref<Profile[]>([]);
const links = ref<Link[]>([
  { path: '/dashboard', label: 'Accueil' },
  { path: '/dashboard/veterans', label: 'ANCIEN COMBATTANT' },
  { path: '#', label: 'CRÉATION' },
]);

const currentUser = ref<{ username: string; userFullname: string } | null>(null);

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
  type: 'Soldat',
  recordType: 'ANCIEN_COMBATTANT',
  isDeath: false,
  grade: '',
  phoneNumber: '',
  documents: [],
};

const loading = ref(false);
const currentProfile = ref<Profile>({ ...initialProfile });
const errorMessage = ref<string | null>(null);
const showResetModal = ref(false);

onMounted(async () => {
  try {
    const storedUser = localStorage.getItem('CURRENT_USER');
    if (storedUser) {
      currentUser.value = JSON.parse(storedUser);
      initialProfile.username = currentUser.value?.username || '';
      currentProfile.value = { ...initialProfile };
    }
    await loadLatestWarVictims();
  } catch (error) {
    console.error(error);
  }
});

async function loadLatestWarVictims() {
  if (!currentUser.value?.username) return;
  try {
    loading.value = true;
    profiles.value = await warVictimsService.getLatestWarVictims('ANCIEN_COMBATTANT', currentUser.value.username);
  } catch (error) {
    console.error(error);
  } finally {
    loading.value = false;
  }
}

async function handleStepSubmit(profile: Profile) {
  try {
    loading.value = true;
    errorMessage.value = null;
    const result = await warVictimsService.createWarVictim(profile);
    // Redirection vers succès
    navigateTo({
      path: '/dashboard/veterans/form/success',
      query: { id: result.id, name: profile.fullname }
    });
  } catch (err: any) {
    errorMessage.value = "Erreur lors de l'enregistrement. Veuillez vérifier les données.";
  } finally {
    loading.value = false;
  }
}

function confirmReset() {
  currentProfile.value = { ...initialProfile };
  showResetModal.value = false;
  // Note: useFormDraft logic handles local storage reset if we call its reset method, 
  // but here we just reset the local state. The Wizard will sync.
}

const stats = computed(() => ({
  total: profiles.value.length,
  rejected: profiles.value.filter(p => !!p.rejectionObservation).length,
  pending: profiles.value.filter(p => !p.rejectionObservation).length
}));
</script>

<template>
  <div class="relative min-h-screen bg-white font-sans overflow-x-hidden">
    <!-- Background Silhouettes with very low opacity -->
    <div class="fixed inset-0 pointer-events-none -z-10 bg-slate-50">
        <img src="~/assets/images/dead.png" alt="" class="absolute left-[-5%] bottom-0 h-[60vh] opacity-[0.03] select-none" />
        <img src="~/assets/images/victim.png" alt="" class="absolute right-[-5%] bottom-0 h-[60vh] opacity-[0.03] select-none" />
    </div>

    <Header title="ANCIEN COMBATTANT" />

    <!-- Discreet Agent Banner -->
    <div class="bg-[#1a2d4a]/5 border-b border-[#1a2d4a]/10 py-2 px-10">
      <div class="max-w-7xl mx-auto flex justify-between items-center text-[10px] uppercase font-bold tracking-widest text-[#1a2d4a]/70">
        <div class="flex items-center gap-4">
          <span><i class="fas fa-user-circle mr-1"></i> Agent : {{ currentUser?.userFullname }}</span>
          <span class="opacity-30">|</span>
          <span>ID : {{ currentUser?.username }}</span>
        </div>
        <div class="flex items-center gap-6">
          <span class="text-emerald-600"><i class="fas fa-check-circle mr-1"></i> {{ stats.pending }} En cours</span>
          <span class="text-rose-600"><i class="fas fa-times-circle mr-1"></i> {{ stats.rejected }} Rejetés</span>
        </div>
      </div>
    </div>

    <main class="max-w-7xl mx-auto py-8 px-6 lg:px-10">
      <div class="grid lg:grid-cols-12 gap-10">
        
        <!-- Main Form Area -->
        <div class="lg:col-span-8 space-y-6">
          <Breadcrumb title="Création d'un dossier" :links="links" type="veterans" />
          
          <Alert v-if="errorMessage" type="error" :message="errorMessage" />
          
          <div class="relative">
            <Wizard 
              :initial="initialProfile" 
              @submit="handleStepSubmit" 
            />
            
            <button 
              @click="showResetModal = true"
              class="absolute top-0 right-0 btn btn-sm btn-ghost text-rose-500 hover:bg-rose-50 px-4"
            >
              <i class="fas fa-undo-alt mr-2"></i> Réinitialiser
            </button>
          </div>
        </div>

        <!-- Unified Sidebar -->
        <aside class="lg:col-span-4 transition-all" v-if="profiles.length > 0">
           <WarVictimsList 
             :profiles="profiles" 
             :loading="loading" 
             title="Dossiers récents"
             url="/dashboard/veterans/form/edit/"
             :loadLatestWarVictims="loadLatestWarVictims"
           />
        </aside>
      </div>
    </main>

    <!-- Confirmation Reset Modal -->
    <dialog class="modal" :class="{ 'modal-open': showResetModal }">
      <div class="modal-box rounded-3xl border border-slate-100 shadow-2xl">
        <h3 class="font-bold text-xl text-[#1a2d4a]">Confirmer la réinitialisation ?</h3>
        <p class="py-4 text-slate-500 font-medium">Toutes les données saisies dans ce formulaire (hors brouillon automatique) seront effacées. Cette action est irréversible.</p>
        <div class="modal-action">
          <button class="btn btn-ghost rounded-xl" @click="showResetModal = false">Annuler</button>
          <button class="btn bg-rose-600 text-white border-none rounded-xl hover:bg-rose-700" @click="confirmReset">Réinitialiser le formulaire</button>
        </div>
      </div>
    </dialog>

    <footer class="max-w-7xl mx-auto py-10 px-10 text-center opacity-40">
       <p class="text-[10px] font-bold uppercase tracking-widest text-[#1a2d4a]">© Ministère de la Défense du Cameroun — SED/CAVG · Plateforme ATEJO</p>
    </footer>
  </div>
</template>

<style scoped>
.btn { text-transform: none; }
</style>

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
