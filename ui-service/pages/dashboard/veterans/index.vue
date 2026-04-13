<script setup lang="ts">
import type { Profile } from '~/model/types/Profile';
import { useDaisyUiModal } from '~/composables/useDaisyUiModal';
import { ref, onMounted, watch } from 'vue';
import { warVictimsService } from '../../../services/warVictimsService';

const { modalRef } = useDaisyUiModal();
const isFilterMenuOpen = ref(false);
const searchFormDatas = ref({
  search: '',
  type: '',
  deathDate: '',
  dateOfRecord: '',
  gender: '',
  residenceOrigin: '',
  residenceRegion: '',
});
const links = ref<Link[]>([
  { path: '/dashboard', label: 'Accueil', class: 'bg-black text-white px-3 py-1' },
  { path: '/dashboard/veterans', label: 'Anciens Combattants', class: 'bg-default text-white font-medium px-3 py-1' },
]);

const filterProfiles = ref<Profile[]>([]);
const role = ref('');
const currentPage = ref(0);
const totalPages = ref(0);
const totalElements = ref(0);
const pageSize = ref(10);
const loading = ref(false);
const error = ref<string | null>(null);
const currentView = ref('grid');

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
  { label: 'Date de décès', key: 'deathDate' },
  { label: 'Région d\'Origine', key: 'residenceOrigin' },
  { label: 'Région de résidence', key: 'residenceRegion' },
];

const fetchProfiles = async () => {
  loading.value = true;
  error.value = null;
  try {
    const data = await warVictimsService.getWarVictims(currentPage.value, pageSize.value, "ANCIEN_COMBATTANT");
    // Apply filters after data retrieval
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
    currentPage.value = data.currentPage;
  } catch (err) {
    console.error("Erreur lors de la récupération des Anciens Combattants :", err);
    error.value = "Une erreur est survenue lors de la récupération des données.";
  } finally {
    loading.value = false;
  }
};

const handlePageChange = (page: number) => {
  if (page >= 0 && page < totalPages.value) {
    currentPage.value = page;
    fetchProfiles();
  }
};

const handlePageSizeChange = (newSize: number) => {
  pageSize.value = newSize;
  currentPage.value = 0; // Reset to the first page
  fetchProfiles();
};

const handleSearch = () => {
  currentPage.value = 0; // Reset current page during search
  fetchProfiles();
};

const exportWarVictims = async () => {
  try {
    await warVictimsService.exportWarVictimsToExcel("ANCIEN_COMBATTANT");
  } catch (err) {
    console.error("Erreur lors de l'exportation des anciens combattants de guerre :", err);
    error.value = "Une erreur est survenue lors de l'exportation des données.";
  }
};


onMounted(() => {
  const currentUser = JSON.parse(localStorage.getItem("CURRENT_USER") || '{}');
  role.value = currentUser.role || '';
  // Call fetchProfiles function
  try {
    fetchProfiles();
  } catch (error) {
    console.error("Error fetching profiles:", error);
  }
});

watch(
  () => searchFormDatas.value,
  fetchProfiles,
  { deep: true }
);
</script>

<template>
  <div class="min-h-screen relative bg-slate-50 transition-all">
    <Header title="Anciens Combattants" />
    <div class="min-h-screen pt-[96px] flex relative container">
      <!-- Using the FilterSidebar component -->
      <FilterSidebar
        :isFilterMenuOpen="isFilterMenuOpen"
        :searchFormDatas="searchFormDatas"
        :handleSearch="handleSearch"
        @update:searchFormDatas="(newSearchData) => { searchFormDatas.value = newSearchData; handleSearch(); }"
        @close="isFilterMenuOpen = false"
      />

      <!-- Rest of the main template -->
      <div :class="{'mr-96': isFilterMenuOpen}" class="content-area flex-1 px-4 py-10">
        <div class="flex flex-col gap-5 mx-auto">
          <div class="flex items-center justify-between">
            <Breadcrumb title="Anciens Combattants" :links="links" type="veterans" />
            <!-- Toolbar -->
            <div class="flex items-center gap-2">
              <!-- Vue grille / liste -->
              <div class="flex items-center p-0.5 bg-slate-100 rounded-xl">
                <button
                  @click="changeView('grid')"
                  class="flex items-center justify-center w-8 h-8 rounded-lg transition-all"
                  :class="currentView === 'grid' ? 'bg-white shadow-sm text-[#1a2d4a]' : 'text-slate-400 hover:text-slate-600'"
                  title="Vue grille"
                >
                  <IconGrid class="w-4 h-4" />
                </button>
                <button
                  @click="changeView('table')"
                  class="flex items-center justify-center w-8 h-8 rounded-lg transition-all"
                  :class="currentView === 'table' ? 'bg-white shadow-sm text-[#1a2d4a]' : 'text-slate-400 hover:text-slate-600'"
                  title="Vue liste"
                >
                  <IconList class="w-4 h-4" />
                </button>
              </div>

              <!-- Filtrer -->
              <button
                @click="toggleFilter"
                class="flex items-center gap-1.5 px-3 h-9 rounded-xl border text-sm font-semibold transition-all"
                :class="isFilterMenuOpen
                  ? 'border-[#1a2d4a] bg-[#1a2d4a]/5 text-[#1a2d4a]'
                  : 'border-slate-200 bg-white text-slate-600 hover:border-[#4D6079]'"
              >
                <IconFilter class="w-3.5 h-3.5" />
                Filtrer
              </button>

              <!-- Ajouter -->
              <NuxtLink
                to="/dashboard/veterans/form/add"
                class="flex items-center gap-1.5 px-3 h-9 rounded-xl bg-[#1a2d4a] text-white text-sm font-semibold hover:bg-[#2a3d5a] shadow-sm shadow-[#1a2d4a]/20 transition-all"
              >
                <IconAdd class="w-3.5 h-3.5" />
                Ajouter
              </NuxtLink>

              <!-- Actions admin -->
              <div v-if="role === 'admin'" class="dropdown dropdown-bottom dropdown-end">
                <div tabindex="0" role="button" class="flex items-center gap-1.5 px-3 h-9 rounded-xl border border-slate-200 bg-white text-slate-600 text-sm font-semibold hover:border-[#4D6079] transition-all cursor-pointer">
                  <IconAction class="w-3.5 h-3.5" />
                  Actions
                </div>
                <ul tabindex="0" class="dropdown-content menu bg-base-100 rounded-2xl z-[1] w-52 p-2 shadow-lg border border-slate-100 mt-1">
                  <ExcelImporter
                    v-if="role === 'admin'"
                    @importSuccess="fetchProfiles"
                    :recordType="'ANCIEN_COMBATTANT'"
                  />
                  <li v-if="role === 'admin'">
                    <button @click="exportWarVictims" class="flex items-center gap-2 text-sm text-slate-700 hover:bg-slate-50 rounded-xl px-3 py-2 w-full">
                      <IconExport class="w-4 h-4" />
                      Exporter
                    </button>
                  </li>
                </ul>
              </div>
            </div>
          </div>

          <!-- Erreur -->
          <Alert v-if="error" type="error" :message="error" />

          <!-- Chargement -->
          <div v-if="loading" class="flex flex-col items-center justify-center py-20 gap-3 text-slate-400">
            <span class="loading loading-spinner loading-md text-[#1a2d4a]"></span>
            <p class="text-sm font-medium">Chargement des dossiers...</p>
          </div>

          <!-- Empty state -->
          <div v-if="filterProfiles.length === 0 && !loading" class="flex flex-col items-center justify-center py-20 gap-4 text-center">
            <div class="w-16 h-16 rounded-2xl bg-slate-100 flex items-center justify-center">
              <i class="fas fa-folder-open text-2xl text-slate-300"></i>
            </div>
            <div>
              <p class="text-base font-semibold text-slate-600">Aucun dossier trouvé</p>
              <p class="text-sm text-slate-400 mt-1">Modifiez vos critères de recherche ou ajoutez un nouveau dossier.</p>
            </div>
            <NuxtLink to="/dashboard/veterans/form/add" class="btn btn-sm bg-[#1a2d4a] text-white hover:bg-[#2a3d5a] border-none">
              <i class="fas fa-plus mr-1.5"></i> Ajouter un dossier
            </NuxtLink>
          </div>

          <div v-if="currentView === 'grid'" class="grid grid-cols-4 gap-3 flex-1 overflow-scroll">
            <Profile v-for="profile in filterProfiles" :key="profile.id" :profile="profile" @profileDeleted="fetchProfiles" :edit-link="`/dashboard/veterans/form/edit/${profile.id}`" />
          </div>

          <!-- Using DynamicTable component -->
          <div class="flex-1" v-if="currentView === 'table'">
            <DynamicTable
              :headers="headers"
              :data="filterProfiles"
            />
          </div>

          <!-- Pagination Controls -->
          <PaginationControls
            v-if="totalPages > 0"
            :currentPage="currentPage"
            :totalPages="totalPages"
            :totalElements="totalElements"
            :pageSize="pageSize"
            @changePage="handlePageChange"
            @updatePageSize="handlePageSizeChange"
          />
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped lang="postcss">
.content-area {
  flex: 1;
  transition: margin-right 0.3s ease-in-out;
}

.no-data-message {
  text-align: center;
  padding: 1rem;
  font-size: 1.2rem;
  color: gray;
}

.btn {
  cursor: pointer;
}
</style>
