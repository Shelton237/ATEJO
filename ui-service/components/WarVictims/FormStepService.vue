<script setup lang="ts">
import { computed, watch } from 'vue'
import type { Profile } from '~/model/types/Profile'
import { GRADES_BY_CORPS } from '~/constants/grades'

const props = defineProps<{ modelValue: Profile }>()
const emit = defineEmits<{ (e:'update:modelValue', v: Profile): void }>()

const v = computed({
  get: () => props.modelValue,
  set: (val: Profile) => emit('update:modelValue', val)
})

const corps = Object.keys(GRADES_BY_CORPS)

watch(() => v.value.profession, (p) => {
  if (!p) return
  const grades = GRADES_BY_CORPS[p]
  if (grades && !((v.value as any).grade)) {
    (v.value as any).grade = grades[0]
  }
})
</script>

<template>
  <div class="space-y-4">
    <div class="grid md:grid-cols-3 gap-4">
      <div>
        <label class="form-label font-semibold">Type</label>
        <select class="select select-bordered w-full" v-model="v.type">
          <option value="Civil">Civil</option>
          <option value="Soldat">Soldat</option>
        </select>
      </div>
      <div>
        <label class="form-label font-semibold">Corps / Profession</label>
        <select class="select select-bordered w-full" v-model="v.profession">
          <option :value="''">—</option>
          <option v-for="c in corps" :key="c" :value="c">{{ c }}</option>
        </select>
      </div>
      <div>
        <label class="form-label font-semibold">Grade</label>
        <select class="select select-bordered w-full" v-model="(v as any).grade">
          <option :value="''">—</option>
          <option v-for="g in GRADES_BY_CORPS[v.profession || ''] || []" :key="g" :value="g">{{ g }}</option>
        </select>
      </div>
    </div>

    <div class="grid md:grid-cols-2 gap-4">
      <div>
        <label class="form-label font-semibold">Matricule</label>
        <input class="input input-bordered w-full" v-model="v.matricule" />
      </div>
      <div>
        <label class="form-label font-semibold">Santé</label>
        <input class="input input-bordered w-full" v-model="v.healthStatus" placeholder="Ex: Blessé(e), Handicap..." />
      </div>
    </div>

    <div class="grid md:grid-cols-2 gap-4">
      <div>
        <label class="form-label font-semibold">Diplôme civil</label>
        <input class="input input-bordered w-full" v-model="v.civilDiploma" />
      </div>
      <div>
        <label class="form-label font-semibold">Diplôme militaire</label>
        <input class="input input-bordered w-full" v-model="v.militaryDiploma" />
      </div>
    </div>

    <div class="grid md:grid-cols-2 gap-4">
      <div>
        <label class="form-label font-semibold">Campagne / Opération</label>
        <input class="input input-bordered w-full" v-model="v.campaignOrMilitaryOperation" />
      </div>
      <div>
        <label class="form-label font-semibold">Numéro d’acte de retraite</label>
        <input class="input input-bordered w-full" v-model="(v as any).retirementActNumber" />
      </div>
    </div>

    <div class="grid md:grid-cols-3 gap-4 items-end">
      <div>
        <label class="form-label font-semibold">Décès</label>
        <input type="date" class="input input-bordered w-full" v-model="v.deathDate" />
      </div>
      <div class="md:col-span-2" v-if="v.deathDate">
        <label class="form-label font-semibold">Message de décès</label>
        <textarea class="textarea textarea-bordered w-full" rows="2" v-model="v.deathMessage" />
      </div>
    </div>
  </div>
</template>

