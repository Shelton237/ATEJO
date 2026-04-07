<script setup lang="ts">
import { computed, watch } from 'vue'
import type { Profile } from '~/model/types/Profile'
import { GRADES_BY_CORPS } from '~/constants/grades'
import { REGIONS } from '~/constants/regions'
import Combobox from '~/components/common/Combobox.vue'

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
  if (grades && !(v.value.grade)) {
    v.value.grade = grades[0]
  }
})
</script>

<template>
  <div class="space-y-6">
    <!-- Statut Stylisé -->
    <div class="space-y-3">
      <label class="block text-sm font-bold text-[#333]">Statut de l'agent <span class="text-red-500">*</span></label>
      <div class="grid grid-cols-2 gap-4">
        <label 
          class="flex items-center justify-between p-4 border-2 rounded-2xl cursor-pointer transition-all"
          :class="v.type === 'Soldat' ? 'border-[#1a2d4a] bg-[#1a2d4a]/5 ring-2 ring-[#1a2d4a]/10' : 'border-slate-100 bg-slate-50 opacity-60'"
        >
          <div class="flex items-center gap-3">
            <div 
              class="w-6 h-6 rounded-full border-2 flex items-center justify-center"
              :class="v.type === 'Soldat' ? 'border-[#1a2d4a]' : 'border-slate-300'"
            >
              <div v-if="v.type === 'Soldat'" class="w-3 h-3 rounded-full bg-[#1a2d4a]"></div>
            </div>
            <span class="font-bold" :class="v.type === 'Soldat' ? 'text-[#1a2d4a]' : 'text-slate-500'">Ancien Combattant</span>
          </div>
          <i class="fas fa-medal text-xl" :class="v.type === 'Soldat' ? 'text-[#1a2d4a]' : 'text-slate-300'"></i>
          <input type="radio" value="Soldat" v-model="v.type" class="hidden" />
        </label>

        <label 
          class="flex items-center justify-between p-4 border-2 rounded-2xl cursor-pointer transition-all"
          :class="v.type === 'Civil' ? 'border-[#1a2d4a] bg-[#1a2d4a]/5 ring-2 ring-[#1a2d4a]/10' : 'border-slate-100 bg-slate-50 opacity-60'"
        >
          <div class="flex items-center gap-3">
            <div 
              class="w-6 h-6 rounded-full border-2 flex items-center justify-center"
              :class="v.type === 'Civil' ? 'border-[#1a2d4a]' : 'border-slate-300'"
            >
              <div v-if="v.type === 'Civil'" class="w-3 h-3 rounded-full bg-[#1a2d4a]"></div>
            </div>
            <span class="font-bold" :class="v.type === 'Civil' ? 'text-[#1a2d4a]' : 'text-slate-500'">Civil</span>
          </div>
          <i class="fas fa-user-tie text-xl" :class="v.type === 'Civil' ? 'text-[#1a2d4a]' : 'text-slate-300'"></i>
          <input type="radio" value="Civil" v-model="v.type" class="hidden" />
        </label>
      </div>
    </div>

    <div class="grid md:grid-cols-2 gap-6">
      <div>
        <label class="block text-sm font-bold text-[#333] mb-1">N° Matricule d'Incorporation <span class="text-red-500">*</span></label>
        <input 
          v-model="v.matricule"
          type="text" 
          class="input input-bordered w-full font-medium" 
          placeholder="Ex: 23-S-1234 (Format matricule militaire)"
          required
        />
      </div>

      <div>
        <label class="block text-sm font-bold text-[#333] mb-1">Région de résidence <span class="text-red-500">*</span></label>
        <Combobox 
          v-model="v.residenceRegion" 
          :options="REGIONS" 
          placeholder="Sélectionnez la région actuelle" 
          required
        />
      </div>
    </div>

    <div class="grid md:grid-cols-2 gap-6" v-if="v.type === 'Soldat'">
      <div>
        <label class="block text-sm font-bold text-[#333] mb-1">Corps / Profession</label>
        <select class="select select-bordered w-full font-medium" v-model="v.profession">
          <option :value="''">Sélectionner un corps</option>
          <option v-for="c in corps" :key="c" :value="c">{{ c }}</option>
        </select>
      </div>
      <div>
        <label class="block text-sm font-bold text-[#333] mb-1">Grade</label>
        <select class="select select-bordered w-full font-medium" v-model="v.grade">
          <option :value="''">Sélectionner un grade</option>
          <option v-for="g in GRADES_BY_CORPS[v.profession || ''] || []" :key="g" :value="g">{{ g }}</option>
        </select>
      </div>
    </div>
    
    <div v-else>
      <label class="block text-sm font-bold text-[#333] mb-1">Profession actuelle</label>
      <input 
        v-model="v.profession"
        type="text" 
        class="input input-bordered w-full font-medium" 
        placeholder="Métier exercé"
      />
    </div>
  </div>
</template>

