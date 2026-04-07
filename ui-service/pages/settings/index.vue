<script setup lang="ts">
import { ref, onMounted, watch } from 'vue';
import { useDaisyUiModal } from '~/composables/useDaisyUiModal';
import type { User } from '~/model/types/User';
import { userService } from '~/services/userService';
import { warVictimsService } from '~/services/warVictimsService';

// Modals pour filtres
const { modalRef, openModal, closeModal } = useDaisyUiModal();
// États pour la recherche
const searchQuery = ref('');
const filterPeriod = ref<'daily' | 'weekly' | 'monthly' | 'all'>('all');

// Calcul des statistiques en fonction de la période sélectionnée
const calculateUserStatistics = () => {
  const stats: Record<string, number> = {};
  const now = new Date();

  filterProfiles.value.forEach(profile => {
    if (profile.username && profile.dateOfRecord) {
      const dateOfRecord = new Date(profile.dateOfRecord);

      // Appliquer le filtrage basé sur la période
      let isInPeriod = false;
      switch (filterPeriod.value) {
        case 'daily':
          isInPeriod =
            dateOfRecord.toDateString() === now.toDateString();
          break;
        case 'weekly':
          const startOfWeek = new Date(now.setDate(now.getDate() - now.getDay()));
          isInPeriod = dateOfRecord >= startOfWeek && dateOfRecord <= now;
          break;
        case 'monthly':
          isInPeriod =
            dateOfRecord.getMonth() === now.getMonth() &&
            dateOfRecord.getFullYear() === now.getFullYear();
          break;
        default: // 'all'
          isInPeriod = true;
      }

      if (isInPeriod) {
        stats[profile.username] = (stats[profile.username] || 0) + 1;
      }
    }
  });

  userStatistics.value = stats;
};

// Appeler `calculateUserStatistics` lors de la modification de la période
watch(
  () => filterPeriod.value,
  calculateUserStatistics
);

const filteredUsers = computed(() => {
  if (!searchQuery.value.trim()) return loadedUsers.value; // Retourne tous les utilisateurs si la recherche est vide
  return loadedUsers.value.filter(user =>
    `${user.firstName} ${user.lastName}`.toLowerCase().includes(searchQuery.value.toLowerCase())
  );
});

// Méthode pour filtrer les utilisateurs
const filterUsers = () => {
  // Validation simple
  if (!searchQuery.value.trim()) return;
  filteredUsers.value; // Computed fait le filtrage automatiquement
};

// Références et états
const rejectionDialogRef = ref<HTMLDialogElement | null>(null);
const rejectObservation = ref<string>(''); // Observations pour le rejet
const profileToReject = ref<number | null>(null); // ID du profil à rejeter
const errorMessage = ref<string | null>(null);
const successMessage = ref<string | null>(null);
const isFilterMenuOpen = ref(false);
const loadedUsers = ref<User[]>([]);
const selectedUser = ref<User | null>(null);
const filterProfiles = ref([]);
const selectedProfiles = ref<Set<number>>(new Set());
const loading = ref(false);
const currentPage = ref(0);
const totalPages = ref(0);
const pageSize = ref(5);

// Données pour filtres
const searchFormDatas = ref({
  search: '',
  type: '',
  deathDate: '',
  dateOfRecord: '',
  gender: '',
  residenceOrigin: '',
  residenceRegion: '',
});

// Liens pour breadcrumb
const links = ref([
  { path: '/dashboard', label: 'Accueil', class: 'bg-black text-white px-3 py-1' },
  { path: '/dashboard/settings', label: 'VALIDATIONS', class: 'bg-default text-white font-medium px-3 py-1' },
]);

// Méthode pour déterminer l'abréviation en fonction de `recordType`
function getAbbreviation(recordType: string): string {
  switch (recordType) {
    case 'VICTIME_DE_GUERRE':
      return 'war-victims';
    case 'ANCIEN_COMBATTANT':
      return 'veterans';
    case 'MORT_EN_OPERATIONS':
      return 'death-in-operations';
    default:
      return 'DD';
  }
}


// Charger les utilisateurs
const loadUsers = async (): Promise<void> => {
  try {
    loadedUsers.value = await userService.getUsers();
    if (loadedUsers.value.length > 0) {
      selectedUser.value = loadedUsers.value[0];
      await fetchProfiles(); // Charger les profils pour le premier utilisateur
    } else {
      errorMessage.value = 'Aucun utilisateur trouvé.';
    }
  } catch (err) {
    console.error('Erreur lors du chargement des utilisateurs:', err);
    errorMessage.value = 'Impossible de charger les utilisateurs.';
  }
};

// Gestion de la vue et des filtres
const toggleFilter = () => {
  isFilterMenuOpen.value = !isFilterMenuOpen.value;
};

const changeView = (view: 'table' | 'grid') => {
  currentView.value = view;
};

const headers = [
  { label: 'Noms et prénoms', key: 'fullname' },
  { label: 'N° Matricule d\'Incorporation', key: 'matricule' },
  { label: 'Genre', key: 'gender' },
  { label: 'Type', key: 'type' },
  { label: 'Date d\'enregistrement', key: 'dateOfRecord' },
  { label: 'Date de décès', key: 'deathDate' },
  { label: 'Région d\'Origine', key: 'residenceOrigin' },
  { label: 'Région de résidence', key: 'residenceRegion' },
];

const handleSelectUser = (user: User) => {
  resetMessages(); // Réinitialiser les messages (succès et erreur)
  if (selectedUser.value?.id !== user.id) {
    selectedUser.value = user;
    fetchProfiles();
  }
};

const totalElements = ref(0);
const error = ref<string | null>(null);
const currentView = ref<'table' | 'grid'>('grid');

const fetchProfiles = async () => {
  if (!selectedUser.value) return;
  loading.value = true;
  error.value = null;
  try {
    const data = await warVictimsService.getWarVictimsByUsername(
      selectedUser.value.username,
      currentPage.value,
      pageSize.value
    );
    filterProfiles.value = data.warVictims.filter((profile) => {
      const searchMatch =
        !searchFormDatas.value.search ||
        profile.fullname.toLowerCase().includes(searchFormDatas.value.search.toLowerCase()) ||
        profile.matricule?.toLowerCase().includes(searchFormDatas.value.search.toLowerCase());

      const typeMatch =
        !searchFormDatas.value.type || profile.type === searchFormDatas.value.type;

      const deathDateMatch =
        !searchFormDatas.value.deathDate ||
        (profile.deathDate && profile.deathDate.startsWith(searchFormDatas.value.deathDate));

      const dateOfRecordMatch =
        !searchFormDatas.value.dateOfRecord ||
        (profile.dateOfRecord && profile.dateOfRecord.startsWith(searchFormDatas.value.dateOfRecord));

      const genderMatch =
        !searchFormDatas.value.gender || profile.gender === searchFormDatas.value.gender;

      const residenceOriginMatch =
        !searchFormDatas.value.residenceOrigin || profile.residenceOrigin === searchFormDatas.value.residenceOrigin;

      const residenceRegionMatch =
        !searchFormDatas.value.residenceRegion || profile.residenceRegion === searchFormDatas.value.residenceRegion;

      return (
        searchMatch &&
        typeMatch &&
        deathDateMatch &&
        dateOfRecordMatch &&
        genderMatch &&
        residenceOriginMatch &&
        residenceRegionMatch
      );
    });

    totalPages.value = data.totalPages;
    totalElements.value = data.totalElements;
  } catch (err) {
    console.error('Erreur lors de la récupération des données:', err);
    error.value = 'Impossible de charger les données. Veuillez réessayer.';
  } finally {
    loading.value = false;
  }
};

const handlePageSizeChange = (newPageSize: number) => {
  // Mise à jour de la taille des pages et réinitialisation de la page actuelle
  pageSize.value = newPageSize;
  currentPage.value = 0;

  // Recharger les profils avec les nouveaux paramètres
  fetchProfiles();
};

const handlePagination = (page: number, size?: number) => {
  if (size) pageSize.value = size;
  if (page >= 0 && page < totalPages.value) {
    currentPage.value = page;
    fetchProfiles();
  }
};

const handleSearch = () => {
  currentPage.value = 0;
  fetchProfiles();
};

// Gestion de la sélection des profils
const toggleProfileSelection = (profileId: number) => {
  if (selectedProfiles.value.has(profileId)) {
    selectedProfiles.value.delete(profileId);
  } else {
    selectedProfiles.value.add(profileId);
  }
};

// Ouvrir et fermer le dialogue de rejet
const openRejectDialog = (profileId: number) => {
  profileToReject.value = profileId;
  rejectObservation.value = '';
  rejectionDialogRef.value?.showModal();
};

const closeRejectDialog = () => {
  rejectionDialogRef.value?.close();
  profileToReject.value = null;
};

// Soumettre le rejet
const handleRejectProfile = async () => {
  console.log(profileToReject.value);
  if (!profileToReject.value || !rejectObservation.value.trim()) {
    errorMessage.value = 'Veuillez fournir une observation.';
    return;
  }
  try {
    loading.value = true;
    await warVictimsService.rejectProfile(profileToReject.value, rejectObservation.value);
    successMessage.value = 'Le profil a été rejeté avec succès.';
    closeRejectDialog();
    await fetchProfiles();
  } catch (err) {
    console.error('Erreur lors du rejet du profil:', err);
    errorMessage.value = 'Impossible de rejeter le profil.';
  } finally {
    loading.value = false;
  }
};

// Valider un profil
const handleValidateProfile = async (profileId: number) => {
  try {
    loading.value = true;
    await warVictimsService.validateProfile(profileId);
    successMessage.value = 'Le profil a été validé avec succès.';
    await fetchProfiles();
  } catch (err) {
    console.error('Erreur lors de la validation du profil:', err);
    errorMessage.value = 'Impossible de valider le profil.';
  } finally {
    loading.value = false;
  }
};

// Réinitialiser les messages d'erreur et de succès
function resetMessages() {
  errorMessage.value = null;
  successMessage.value = null;
}

// Fonction pour sauvegarder les profils sélectionnés
const saveSelectedProfiles = async () => {
  resetMessages(); // Réinitialiser les messages (succès et erreur)
  try {
    loading.value = true;

    // Vérifier s'il y a des profils sélectionnés avant de continuer
    const profilesToSave = Array.from(selectedProfiles.value);
    if (profilesToSave.length === 0) {
      alert('Aucun profil sélectionné pour la sauvegarde.');
      return; // Sortir de la fonction si aucun profil n'est sélectionné
    }

    // Sauvegarder les profils sélectionnés
    const { data, error } = await warVictimsService.saveSelectedProfiles(profilesToSave);

    if (error) {
      console.error('Erreur API :', error);

      // Gérer les erreurs selon le code de statut de l'API
      const statusCode = error?.statusCode || 500;
      const message = error?.message;

      switch (statusCode) {
        case 409:
          errorMessage.value = 'Le profil existe déjà pour un autre enregistrement.';
          break;
        case 400:
          errorMessage.value = 'Des données invalides ont été fournies. Veuillez vérifier les informations saisies.';
          break;
        case 500:
          errorMessage.value = 'Erreur interne du serveur. Veuillez réessayer plus tard.';
          break;
        default:
          errorMessage.value = message || 'Une erreur inconnue est survenue lors de la sauvegarde des profils.';
          break;
      }
    } else if (data) {
      successMessage.value = 'Les profils sélectionnés ont été sauvegardés avec succès.';
      selectedProfiles.value.clear(); // Réinitialiser la sélection après la sauvegarde
    }

  } catch (err) {
    errorMessage.value = err.message || 'Une erreur est survenue lors de la sauvegarde des profils.';
    console.error('Erreur lors de la sauvegarde des profils (try/catch):', err);
  } finally {
    loading.value = false;
  }
};

const userStatistics = computed(() => {
  const stats: Record<string, number> = {}; // Map username to the count of items
  filterProfiles.value.forEach(profile => {
    if (profile.username) {
      stats[profile.username] = (stats[profile.username] || 0) + 1;
    }
  });
  return stats;
});

// Charger les utilisateurs et les profils au montage
onMounted(() => {
  loadUsers().then(fetchProfiles);
});

watch(
  () => searchFormDatas.value,
  handleSearch,
  { deep: true }
);
</script>

<template>
  <div class="min-h-screen relative">
    <Header title="VALIDATIONS" />

    <div class="h-screen flex relative pt-[96px]">
      <!-- Section principale -->
      <div class="px-4 py-10 relative mr-96 flex-1 transition-all duration-300">
      <div v-if="errorMessage || successMessage" class="fixed top-20 left-1/2 transform -translate-x-1/2 z-50">
        <Alert v-if="errorMessage" type="error" :message="errorMessage" />
        <Alert v-if="successMessage" type="success" :message="successMessage" />
      </div>
        <div class="flex flex-col gap-5">
          <div class="flex items-center justify-between">
            <Breadcrumb title="VALIDATIONS DES RESSOURCES ATEJO" :links="links" />
            <div class="flex space-x-2">
              <button
                @click="changeView('table')"
                :class="currentView === 'table' ? 'btn-primary' : 'btn-secondary'"
                class="btn btn-sm"
              >
                <IconList />
              </button>
              <button
                @click="changeView('grid')"
                :class="currentView === 'grid' ? 'btn-primary' : 'btn-secondary'"
                class="btn btn-sm"
              >
                <IconGrid />
              </button>
              <button @click="toggleFilter" class="btn btn-sm btn-white">
                <span>Filtrer</span>
                <IconFilter />
              </button>
            </div>
          </div>

          <!-- Affichage des messages d'erreur et de succès -->
            <div v-if="loading" class="loading loading-bars loading-lg mx-auto">Chargement...</div>
          <div v-else-if="filterProfiles.length === 0 && currentView === 'grid'" class="text-center py-8 text-gray-500">
            Aucune donnée disponible. Modifiez vos critères de recherche.
          </div>

          <div v-if="currentView === 'grid'" class="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-3 gap-6">
          <div
            v-for="profile in filterProfiles"
            :key="profile.id"
            class="relative p-4 border rounded-lg shadow-md bg-white"
          >
            <Profile :profile="profile" :edit-link="`/dashboard/${getAbbreviation(profile.recordType)}/form/edit/${profile.id}`"/>

            <div class="flex space-x-2 mt-4">
              <button :disabled="profile.isSelected" @click="handleValidateProfile(profile.id)" class="btn btn-sm btn-success">Valider</button>
              <button @click="openRejectDialog(profile.id)" class="btn btn-sm btn-error">Rejeter</button>
            </div>
          </div>
        </div>

        <!-- Dialogue pour rejet -->
      <dialog ref="rejectionDialogRef" class="rounded-lg p-4 bg-white shadow-md border">
        <h3 class="text-lg font-bold mb-4">Rejeter le profil</h3>
        <textarea
          v-model="rejectObservation"
          rows="4"
          placeholder="Entrez vos observations ici..."
          class="textarea textarea-bordered w-full mb-4"
        ></textarea>
        <div class="flex justify-end gap-2">
          <button class="btn btn-sm btn-secondary" @click="closeRejectDialog">Annuler</button>
          <button
            class="btn btn-sm btn-danger"
            @click="handleRejectProfile()"
            :disabled="!rejectObservation"
          >
            Confirmer le rejet
          </button>
        </div>
      </dialog>

          <DynamicTable
            v-if="currentView === 'table' && !loading"
            :headers="headers"
            :data="filterProfiles"
          />

          <PaginationControls
              v-if="totalPages > 0"
              :currentPage="currentPage"
              :totalPages="totalPages"
              :pageSize="pageSize"
              @changePage="handlePagination"
              @updatePageSize="handlePageSizeChange"
            />
        </div>
      </div>

        <!-- Using the FilterSidebar component -->
      <FilterSidebar
        class="bg-white shadow-2xl w-96 px-6 py-4 overflow-y-auto"
        :isFilterMenuOpen="isFilterMenuOpen"
        :searchFormDatas="searchFormDatas"
        :handleSearch="handleSearch"
        @update:searchFormDatas="(newSearchData) => { searchFormDatas.value = newSearchData; handleSearch(); }"
      />

      <!-- Barre latérale -->
      <transition name="slide-right">
    <aside
      v-if="!isFilterMenuOpen"
      class="fixed top-30 right-0 bg-white shadow-2xl w-96 px-6 py-4 h-screen overflow-y-auto z-50"
    >
      <div class="flex items-center justify-between mb-6">
        <h3 class="font-semibold text-2xl text-gray-800">Utilisateurs</h3>
        <img src="~/assets/images/logo-2-black.svg" alt="Logo ATEJO" class="h-8" />
      </div>

      <!-- Barre de recherche -->
      <div class="relative mb-4">
        <input
          type="text"
          v-model="searchQuery"
          @input="filterUsers"
          placeholder="Rechercher un utilisateur..."
          class="w-full px-4 py-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-primary focus:border-transparent"
        />
        <span class="absolute right-3 top-2.5 text-gray-400">
          <IconSearch />
        </span>
      </div>

      <!-- Liste des utilisateurs -->
      <div class="flex flex-col gap-4">
        <div
          v-for="user in filteredUsers"
          :key="user.id"
          class="flex items-center gap-4 px-4 py-3 rounded-md transition-all cursor-pointer border bg-gray-100 hover:bg-gray-200 hover:shadow-sm"
          :class="{ 'bg-primary text-white': selectedUser?.id === user.id }"
          @click="handleSelectUser(user)"
        >
          <div class="flex-shrink-0">
            <IconUser class="text-gray-600" />
          </div>
          <div class="flex-1">
            <p class="font-medium">{{ user.firstName }} {{ user.lastName }}</p>
            <p class="text-sm text-gray-600">{{ user.email }}</p>
            <!-- Statistiques des utilisateurs -->
            <p class="text-sm text-gray-500" v-if="userStatistics[user.username]">
              {{ userStatistics[user.username] || 0 }} item(s) associé(s)
            </p>
          </div>
          <div v-if="selectedUser?.id === user.id" class="text-sm font-semibold text-white">
            Sélectionné
          </div>
        </div>
      </div>
    </aside>
  </transition>


    </div>
  </div>
</template>

<style scoped lang="postcss">
.content-area {
  flex: 1;
  transition: margin-right 0.3s ease-in-out;
}

.loading,
.text-center {
  text-align: center;
}
.no-data-message {
  font-size: 1.25rem;
  color: #6b7280;
}
</style>