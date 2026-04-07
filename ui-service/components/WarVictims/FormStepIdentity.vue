<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import type { Profile } from '~/model/types/Profile'
import PhotoUploader from '~/components/common/PhotoUploader.vue'
import Combobox from '~/components/common/Combobox.vue'
import { BIRTH_PLACES } from '~/constants/places'
import { REGIONS } from '~/constants/regions'

const props = defineProps<{ modelValue: Profile }>()
const emit = defineEmits<{ (e:'update:modelValue', v: Profile): void }>()

const v = computed({
  get: () => props.modelValue,
  set: (val: Profile) => emit('update:modelValue', val)
})

const phoneError = ref('')
const cameroonPhoneRegex = /^(?:\+237|237)?(6[5-9][0-9]{7}|2[23][23][0-9]{6})$/

watch(() => v.value.phoneNumber, (newVal) => {
  if (!newVal) {
    phoneError.value = ''
    return
  }
  if (!cameroonPhoneRegex.test(newVal.replace(/\s/g, ''))) {
    phoneError.value = 'Format attendu : +237 6 XX XX XX XX'
  } else {
    phoneError.value = ''
  }
})
</script>

<template>
  <div class="space-y-6">
    <p class="text-sm text-slate-500 mb-4 italic">
      Les champs marqués d'une <span class="text-red-500 font-bold">*</span> sont obligatoires.
    </p>

    <div class="flex flex-col lg:flex-row gap-8 items-start">
      <!-- Section Photo -->
      <div class="w-full lg:w-48 shrink-0 space-y-2">
        <label class="block text-xs font-bold text-slate-400 uppercase tracking-widest text-center lg:text-left">Photo 4x4 <span class="text-red-500">*</span></label>
        <PhotoUploader v-model="v.photoBase64" class="shadow-md" />
      </div>

      <!-- Informations de base -->
      <div class="flex-1 w-full grid md:grid-cols-2 gap-6">
        <div class="md:col-span-2">
          <label class="block text-sm font-bold text-[#333] mb-1" for="fullname">Noms et prénoms <span class="text-red-500">*</span></label>
          <input 
            id="fullname"
            v-model="v.fullname"
            type="text" 
            class="input input-bordered w-full focus:ring-2 focus:ring-[#1a2d4a]/20 font-medium" 
            placeholder="Ex: NGUEMA Roland"
            aria-label="Noms et prénoms de l'ancien combattant"
            required
          />
        </div>

        <div>
          <label class="block text-sm font-bold text-[#333] mb-1" for="birthDate">Date de naissance <span class="text-red-500">*</span></label>
          <input 
            id="birthDate"
            v-model="v.birthDate"
            type="date" 
            class="input input-bordered w-full font-medium" 
            required
          />
        </div>

        <div>
           <label class="block text-sm font-bold text-[#333] mb-1" for="gender">Genre (Sexe) <span class="text-red-500">*</span></label>
           <select id="gender" v-model="v.gender" class="select select-bordered w-full font-medium">
             <option value="Masculin">Masculin</option>
             <option value="Feminin">Féminin</option>
           </select>
        </div>

        <div>
           <label class="block text-sm font-bold text-[#333] mb-1" for="originRegion">Région d'origine <span class="text-red-500">*</span></label>
           <Combobox 
             id="originRegion"
             v-model="v.residenceOrigin" 
             :options="REGIONS" 
             placeholder="Rechercher une région" 
             aria-label="Région d'origine"
           />
        </div>

        <div>
          <label class="block text-sm font-bold text-[#333] mb-1" for="birthPlace">Lieu de naissance <span class="text-red-500">*</span></label>
          <Combobox 
            id="birthPlace"
            v-model="v.birthPlace" 
            :options="BIRTH_PLACES" 
            placeholder="Lieu de naissance" 
            aria-label="Lieu de naissance"
          />
        </div>

        <div class="md:col-span-2">
          <label class="block text-sm font-bold text-[#333] mb-1" for="phone">Numéro téléphonique <span class="text-red-500">*</span></label>
          <input 
            id="phone"
            v-model="v.phoneNumber"
            type="tel" 
            class="input input-bordered w-full font-medium" 
            placeholder="+237 6 XX XX XX XX"
            :class="{ 'border-rose-500': phoneError }"
            aria-label="Numéro téléphonique camerounais"
          />
          <p v-if="phoneError" class="text-xs text-rose-500 mt-1 font-bold">{{ phoneError }}</p>
        </div>
      </div>
    </div>
  </div>
</template>


