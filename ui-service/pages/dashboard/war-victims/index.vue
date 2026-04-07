<script setup lang="ts">
import type { Profile } from '~/model/types/Profile';
import { useDaisyUiModal } from '~/composables/useDaisyUiModal';
import { ref, onMounted, watch } from 'vue';
import { warVictimsService } from '../../../services/warVictimsService';

const { modalRef } = useDaisyUiModal();
const isFilterMenuOpen = ref(false);
const role = ref('');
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
  { path: '/dashboard/war-victims', label: 'VICTIMES DE GUERRE', class: 'bg-default text-white font-medium px-3 py-1' },
]);

const filterProfiles = ref<Profile[]>([]);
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
    const data = await warVictimsService.getWarVictims(currentPage.value, pageSize.value, "VICTIME_DE_GUERRE");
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
    console.error("Erreur lors de la récupération des victimes de guerre :", err);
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
    await warVictimsService.exportWarVictimsToExcel("VICTIME_DE_GUERRE");
  } catch (err) {
    console.error("Erreur lors de l'exportation des victimes de guerre :", err);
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
  <div class="min-h-screen lg:h-screen relative transition-all">
    <Header title="VICTIMES DE GUERRE" />

    <div class="h-screen pt-[96px] flex relative container">
      <!-- Using the FilterSidebar component -->
      <FilterSidebar
        :isFilterMenuOpen="isFilterMenuOpen"
        :searchFormDatas="searchFormDatas"
        :handleSearch="handleSearch"
        @update:searchFormDatas="(newSearchData) => { searchFormDatas.value = newSearchData; handleSearch(); }"
      />

      <!-- Rest of the main template -->
      <div :class="{'mr-96': isFilterMenuOpen}" class="content-area flex-1 px-4 py-10">
        <div class="flex flex-col gap-5 mx-auto">
          <div class="flex items-center justify-between">
            <Breadcrumb title="VICTIMES DE GUERRE" :links="links" type="war-victims" />
            
            <div class="button-group flex justify-end mb-4">
              <!-- Change View Buttons (table/grid) - available to all roles -->
              <button 
                @click="changeView('table')" 
                :class="{'mr-2 btn btn-sm text-black btn-primary': currentView === 'table', 'mr-2 btn btn-sm text-black btn-secondary': currentView !== 'table'}">
                <IconList class="icon-filter" />
              </button>

              <button 
                @click="changeView('grid')" 
                :class="{'mr-2 btn btn-sm text-black btn-primary': currentView === 'grid', 'mr-2 btn btn-sm text-black btn-secondary': currentView !== 'grid'}">
                <IconGrid class="icon-filter" />
              </button>

              <!-- Filter Button - accessible to operator and admin only -->
              <button 
                v-if="role === 'operator' || role === 'admin'" 
                @click="toggleFilter" 
                class="mr-2 btn btn-sm text-black bg-white">
                <span>Filtrer</span>
                <IconFilter class="icon-filter" />
              </button>

              <!-- Add Button - accessible to admin only -->
              <NuxtLink 
                v-if="role === 'operator' || role === 'admin'" 
                to="/dashboard/war-victims/form/add" 
                class="mr-2 btn btn-sm text-black bg-white">
                <span>Ajouter</span>
                <IconAdd class="icon-add" />
              </NuxtLink>

              <!-- Dropdown for Importing and Exporting - accessible to admin only -->
              <div v-if="role === 'admin'" class="dropdown dropdown-bottom">
                <div tabindex="0" role="button" class="mr-2 btn btn-sm text-black bg-white">
                  <span>Actions</span>
                  <IconAction />
                </div>
                <ul tabindex="0" class="dropdown-content menu bg-base-100 rounded-box z-[1] w-52 p-2 shadow">
                  <!-- Import - accessible to admin only -->
                  <ExcelImporter 
                    v-if="role === 'admin'" 
                    @importSuccess="fetchProfiles" 
                    :recordType="'VICTIME_DE_GUERRE'" 
                  />

                  <!-- Export - accessible to admin only -->
                  <li v-if="role === 'admin'">
                    <button @click="exportWarVictims" class="btn btn-sm text-black bg-white">
                      <span>Exporter</span>
                      <IconExport /> <!-- Replace with appropriate export icon -->
                    </button>
                  </li>
                </ul>
              </div>
            </div>
          </div>


          <div v-if="error" role="alert" class="alert alert-error">
            <svg
              xmlns="http://www.w3.org/2000/svg"
              class="h-6 w-6 shrink-0 stroke-current"
              fill="none"
              viewBox="0 0 24 24">
              <path
                stroke-linecap="round"
                stroke-linejoin="round"
                stroke-width="2"
                d="M10 14l2-2m0 0l2-2m-2 2l-2-2m2 2l2 2m7-2a9 9 0 11-18 0 9 9 0 0118 0z" />
            </svg>
            <span>{{ error }}</span>
          </div>
          <div v-if="loading" class="loading loading-bars loading-lg mx-auto">Chargement...</div>
          <div v-if="filterProfiles.length === 0 && !loading" class="no-data-message">
            <p>Aucune donnée à afficher. Veuillez modifier vos critères de recherche.</p>
          </div>

          <div v-if="currentView === 'grid'" class="grid grid-cols-4 gap-3 flex-1 overflow-scroll">
            <Profile v-for="profile in filterProfiles" :key="profile.id" :profile="profile" @profileDeleted="fetchProfiles" :edit-link="`/dashboard/war-victims/form/edit/${profile.id}`" />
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
            v-if="totalPages > 1"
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


