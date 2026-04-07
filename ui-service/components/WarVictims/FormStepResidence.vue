<script setup lang="ts">
import { computed } from 'vue'
import type { Profile } from '~/model/types/Profile'

const props = defineProps<{ modelValue: Profile }>()
const emit = defineEmits<{ (e:'update:modelValue', v: Profile): void }>()

const v = computed({
  get: () => props.modelValue,
  set: (val: Profile) => emit('update:modelValue', val)
})
</script>

<template>
  <div class="space-y-6">
    <!-- Diplômes Section -->
    <div class="grid md:grid-cols-2 gap-6">
      <div class="space-y-4">
        <h3 class="text-sm font-bold text-slate-400 uppercase tracking-widest border-b pb-1">Éducation & Grades</h3>
        
        <div class="space-y-4">
          <div>
            <label class="block text-sm font-bold text-[#333] mb-1" for="civilDiploma">Dernier diplôme civil obtenu</label>
            <input 
              id="civilDiploma"
              v-model="v.civilDiploma"
              type="text" 
              class="input input-bordered w-full font-medium" 
              placeholder="Ex: Master, License, Baccalauréat..."
            />
          </div>
          <div>
            <label class="block text-sm font-bold text-[#333] mb-1" for="militaryDiploma">Dernier diplôme militaire obtenu</label>
            <input 
              id="militaryDiploma"
              v-model="v.militaryDiploma"
              type="text" 
              class="input input-bordered w-full font-medium" 
              placeholder="Ex: CAT 2, CIA..."
            />
          </div>
        </div>
      </div>

      <div class="space-y-4">
        <h3 class="text-sm font-bold text-slate-400 uppercase tracking-widest border-b pb-1">Santé & Situation</h3>
        
        <div class="space-y-4">
          <div>
            <label class="block text-sm font-bold text-[#333] mb-1" for="healthStatus">État de santé actuel <span class="text-red-500">*</span></label>
            <textarea 
              id="healthStatus"
              v-model="v.healthStatus"
              class="textarea textarea-bordered w-full font-medium" 
              placeholder="Blessé de guerre, handicap, maladie chronique..."
              rows="3"
              required
            ></textarea>
          </div>
        </div>
      </div>
    </div>

    <!-- Reconversion & Documents -->
    <div class="grid md:grid-cols-2 gap-6">
      <div>
        <label class="block text-sm font-bold text-[#333] mb-1" for="reconversion">Activité de reconversion / Compétences</label>
        <input 
          id="reconversion"
          v-model="v.occupationOrReconversionActivity"
          type="text" 
          class="input input-bordered w-full font-medium" 
          placeholder="Menuiserie, Agriculture, Enseignement..."
        />
      </div>

      <div class="space-y-2">
         <label class="block text-sm font-bold text-[#333] mb-1">Pièces justificatives (Documents)</label>
         <div class="p-4 border-2 border-dashed border-slate-200 rounded-2xl bg-slate-50 text-center hover:border-[#1a2d4a]/30 transition-all cursor-pointer">
            <i class="fas fa-file-pdf text-2xl text-slate-300 mb-2"></i>
            <p class="text-xs font-bold text-slate-500 uppercase">Joindre des fichiers (PDF, JPG)</p>
            <p class="text-[10px] text-slate-400 mt-1">Acte de retraite, certificat de santé, etc.</p>
         </div>
      </div>
    </div>

    <!-- Décès Status -->
    <div class="p-6 bg-rose-50 rounded-2xl border border-rose-100 space-y-4">
      <div class="flex items-center gap-3">
        <input type="checkbox" v-model="v.isDeath" class="checkbox checkbox-error" id="isDeath" />
        <label for="isDeath" class="font-bold text-rose-700">Dossier de personne décédée ?</label>
      </div>

      <div v-if="v.isDeath" class="grid md:grid-cols-2 gap-4 animate-in fade-in slide-in-from-top-2 duration-300">
        <div>
          <label class="block text-xs font-bold text-rose-600 mb-1 uppercase tracking-widest">Date du décès</label>
          <input 
            v-model="v.deathDate"
            type="date" 
            class="input input-bordered border-rose-200 w-full font-medium" 
          />
        </div>
        <div>
           <label class="block text-xs font-bold text-rose-600 mb-1 uppercase tracking-widest">Lieu ou Cause</label>
           <input 
             v-model="v.deathMessage"
             type="text" 
             class="input input-bordered border-rose-200 w-full font-medium" 
             placeholder="Opération, Maladie..."
           />
        </div>
      </div>
    </div>
  </div>
</template>

