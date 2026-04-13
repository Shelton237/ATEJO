<script setup lang="ts">
import { computed } from 'vue'
import type { Profile } from '~/model/types/Profile'
import PhotoUploader from '~/components/common/PhotoUploader.vue'
import Combobox from '~/components/common/Combobox.vue'
import { BIRTH_PLACES } from '~/constants/places'

const props = defineProps<{ modelValue: Profile }>()
const emit = defineEmits<{ (e:'update:modelValue', v: Profile): void }>()

const v = computed({
  get: () => props.modelValue,
  set: (val: Profile) => emit('update:modelValue', val)
})

function set<K extends keyof Profile>(k: K, val: Profile[K]) {
  emit('update:modelValue', { ...v.value, [k]: val } as Profile)
}
</script>

<template>
  <div class="space-y-4">
    <div class="grid md:grid-cols-3 gap-4">
      <div class="md:col-span-2 space-y-4">
        <div>
          <label class="form-label font-semibold">Noms et prénoms<span class="text-red-600">*</span></label>
          <input class="input input-bordered w-full" v-model="v.fullname" placeholder="Ex: NGUEMA Roland" />
        </div>
        <div class="grid grid-cols-2 gap-4">
          <div>
            <label class="form-label font-semibold">Date de naissance<span class="text-red-600">*</span></label>
            <input type="date" class="input input-bordered w-full" v-model="v.birthDate" />
          </div>
          <div>
            <label class="form-label font-semibold">Sexe</label>
            <select class="select select-bordered w-full" v-model="v.gender">
              <option value="Masculin">Masculin</option>
              <option value="Feminin">Féminin</option>
            </select>
          </div>
        </div>
        <div>
          <label class="form-label font-semibold">Lieu de naissance<span class="text-red-600">*</span></label>
          <Combobox v-model="v.birthPlace" :options="BIRTH_PLACES" placeholder="Rechercher une localité" />
        </div>
      </div>
      <div>
        <PhotoUploader v-model="v.photoBase64" />
      </div>
    </div>
  </div>
</template>


