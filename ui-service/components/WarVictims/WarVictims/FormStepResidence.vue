<script setup lang="ts">
import { computed } from 'vue'
import type { Profile } from '~/model/types/Profile'
import { REGIONS } from '~/constants/regions'

const props = defineProps<{ modelValue: Profile }>()
const emit = defineEmits<{ (e:'update:modelValue', v: Profile): void }>()

const v = computed({
  get: () => props.modelValue,
  set: (val: Profile) => emit('update:modelValue', val)
})
</script>

<template>
  <div class="space-y-4">
    <div class="grid md:grid-cols-3 gap-4">
      <div>
        <label class="form-label font-semibold">Région de résidence<span class="text-red-600">*</span></label>
        <select class="select select-bordered w-full" v-model="v.residenceRegion">
          <option :value="''">—</option>
          <option v-for="r in REGIONS" :key="r" :value="r">{{ r }}</option>
        </select>
      </div>
      <div>
        <label class="form-label font-semibold">Origine</label>
        <input class="input input-bordered w-full" v-model="v.residenceOrigin" placeholder="Commune / Localité" />
      </div>
      <div>
        <label class="form-label font-semibold">Téléphone</label>
        <input class="input input-bordered w-full" v-model="v.phoneNumber" placeholder="Ex: 699 00 00 00" />
      </div>
    </div>

    <div>
      <label class="form-label font-semibold">Activité / Reconversion</label>
      <input class="input input-bordered w-full" v-model="v.occupationOrReconversionActivity" />
    </div>
  </div>
</template>

