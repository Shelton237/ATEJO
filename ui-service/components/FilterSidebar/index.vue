<!-- File: components/FilterSidebar.vue -->
<template>
    <transition name="slide-right">
    <div v-if="isFilterMenuOpen">
      <!-- Overlay clic-dehors -->
      <div
        class="fixed inset-0 top-[80px] z-40 bg-black/20 backdrop-blur-[1px]"
        @click="$emit('close')"
      ></div>
      <div
        class="bg-white shadow-2xl px-10 py-5 fixed top-[80px] right-0 h-full transition-transform duration-300 z-50"
        :class="{
          'translate-x-full': !isFilterMenuOpen,
          'translate-x-0': isFilterMenuOpen,
        }"
        style="width: 32.2rem;"
      >
        <div class="flex items-center justify-between mb-6">
          <h3 class="font-genesize text-4xl">Options de filtrage</h3>
          <button
            @click="$emit('close')"
            class="w-9 h-9 flex items-center justify-center rounded-xl border border-slate-200 text-slate-400 hover:border-slate-400 hover:text-slate-700 transition-all"
            title="Fermer"
          >
            <i class="fas fa-times text-sm"></i>
          </button>
        </div>
  
        <!-- FormKit form with multiple filters -->
        <FormKit type="form" :actions="false" @submit="handleSearch">
          <!-- Search Field -->
          <FormKit
            type="text"
            id="search"
            name="search"
            prefix-icon="search"
            placeholder="Rechercher un nom ou un matricule"
            v-model="searchFormDatas.search"
            @input="$emit('update:searchFormDatas', searchFormDatas)"
            :classes="{outer:'mb-6',wrapper:'flex gap-10 items-center', inner:'flex-1', input:'pl-11'}"
          />
          
          <!-- Type de personne (Radio Buttons) -->
          <div class="flex items-center gap-10 mb-3">
                    <div class="flex-[1] font-semibold">Type de personne</div>
                    <div class="flex-[2] flex items-center gap-2 font-semibold">
                      <div class="entry-radio flex-1 flex">
                        <input type="radio" id="civil" name="type" value="Civil" class="w-0"
                               v-model="searchFormDatas.type" @change="$emit('update:searchFormDatas', searchFormDatas)">
                        <label for="civil"
                               class="flex items-center cursor-pointer justify-center gap-2 w-full rounded border p-1.5">
                          <img src="~/assets/images/civil.svg" alt="Civil badge" class="w-7">
                          <span>Civil</span>
                        </label>
                      </div>
                      <div class="entry-radio relative flex-1 flex">
                        <input type="radio" id="soldat" name="type" value="Soldat" class="w-0"
                               v-model="searchFormDatas.type" @change="$emit('update:searchFormDatas', searchFormDatas)">
                        <label for="soldat"
                               class="flex items-center peer-checked:!bg-red-900 justify-center cursor-pointer gap-2 w-full rounded border p-1.5">
                          <img src="~/assets/images/soldat.svg" alt="Soldat badge" class="w-7">
                          <span>Soldat</span>
                        </label>
                      </div>
                    </div>
                  </div>
                  <!-- Date de création -->
          <FormKit
            type="date"
            name="dateOfRecord"
            label="Date de création"
            v-model="searchFormDatas.dateOfRecord"
            @input="$emit('update:searchFormDatas', searchFormDatas)"
            :classes="{wrapper:'flex gap-10 items-center', inner:'flex-[2]', label:'flex-[1]'}"
          />
          <!-- Date de décès -->
          <FormKit
            type="date"
            name="deathDate"
            label="Date de décès"
            v-model="searchFormDatas.deathDate"
            @input="$emit('update:searchFormDatas', searchFormDatas)"
            :classes="{wrapper:'flex gap-10 items-center', inner:'flex-[2]', label:'flex-[1]'}"
          />
  
          <!-- Genre -->
          <FormKit
            type="select"
            label="Genre"
            name="gender"
            v-model="searchFormDatas.gender"
            @input="$emit('update:searchFormDatas', searchFormDatas)"
            :options="[{ label: 'Tous', value: '' }, { label: 'Masculin', value: 'Masculin' }, { label: 'Féminin', value: 'Feminin' }]"
            select-icon="arrow-down"
            :classes="{wrapper:'flex gap-10 items-center', inner:'flex-[2]', label:'flex-[1]'}"
          />
  
          <!-- Région Résidentielle -->
          <FormKit
            type="select"
            label="Région Résid."
            name="residenceRegion"
            v-model="searchFormDatas.residenceRegion"
            @input="$emit('update:searchFormDatas', searchFormDatas)"
            :options="['', 'Adamaoua', 'Centre', 'Est', 'Extrême-Nord', 'Littoral', 'Nord', 'Nord-Ouest', 'Ouest', 'Sud', 'Sud-Ouest']"
            select-icon="arrow-down"
            :classes="{wrapper:'flex gap-10 items-center', inner:'flex-[2]', label:'flex-[1]'}"
          />
  
          <!-- Région d'Origine -->
          <FormKit
            type="select"
            label="Région Orig."
            name="residenceOrigin"
            v-model="searchFormDatas.residenceOrigin"
            @input="$emit('update:searchFormDatas', searchFormDatas)"
            :options="['', 'Adamaoua', 'Centre', 'Est', 'Extrême-Nord', 'Littoral', 'Nord', 'Nord-Ouest', 'Ouest', 'Sud', 'Sud-Ouest']"
            select-icon="arrow-down"
            :classes="{wrapper:'flex gap-10 items-center', inner:'flex-[2]', label:'flex-[1]'}"
          />
  
          <!-- Reset Button -->
          <button class="btn bg-black/80 text-white hover:bg-black btn-block mt-6" @click.prevent="resetForm">
            <span>Actualiser</span>
          </button>
        </FormKit>
      </div>
    </div>
    </transition>
  </template>
  
  <script setup lang="ts">
  import { FormKit } from '@formkit/vue';

  const emit = defineEmits(['update:searchFormDatas', 'close']);

  // Props for data binding and functions
  const props = defineProps({
    isFilterMenuOpen: Boolean,
    searchFormDatas: Object,
    handleSearch: Function,
  });
  
  // Reset form to initial values
  const resetForm = () => {
    // Reset each field to its initial empty value
    props.searchFormDatas.search = '';
    props.searchFormDatas.type = '';
    props.searchFormDatas.dateOfRecord = '';
    props.searchFormDatas.deathDate = '';
    props.searchFormDatas.deathType = '';
    props.searchFormDatas.gender = '';
    props.searchFormDatas.residenceRegion = '';
    props.searchFormDatas.residenceOrigin = '';
    
    // Emit updated searchFormDatas to notify parent
    props.handleSearch(); // This will trigger the search in the parent component
  };
  </script>
  
  <style scoped lang="postcss">
  .slide-right-enter-active, .slide-right-leave-active {
    transition: transform 0.3s ease-in-out;
  }
  .slide-right-enter-from {
    transform: translateX(100%);
  }
  .slide-right-enter-to {
    transform: translateX(0);
  }
  .slide-right-leave-from {
    transform: translateX(0);
  }
  .slide-right-leave-to {
    transform: translateX(100%);
  }
.entry-radio {
  input:checked + label {
    @apply bg-default text-white;
  }
}
</style>