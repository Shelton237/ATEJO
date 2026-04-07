<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import type { Profile } from '~/model/types/Profile'
import FormStepIdentity from '~/components/WarVictims/FormStepIdentity.vue'
import FormStepService from '~/components/WarVictims/FormStepService.vue'
import FormStepResidence from '~/components/WarVictims/FormStepResidence.vue'
import ReviewCard from '~/components/WarVictims/ReviewCard.vue'
import { useFormDraft } from '~/composables/useFormDraft'

const props = defineProps<{ initial: Profile }>()
const emit = defineEmits<{ (e:'submit', profile: Profile): void }>()

const { data: model, saving, reset } = useFormDraft<Profile>('atejo:wizard', props.initial)
const step = ref(0)
const attemptedNext = ref(false)
const steps = ['Identité', 'Parcours militaire', 'Niveau & Statut']

const progress = computed(() => Math.round(((step.value + 1) / steps.length) * 100))

const canNext = computed(() => {
  if (step.value === 0) return !!(model.value.fullname && model.value.birthDate && model.value.gender)
  if (step.value === 1) return !!(model.value.matricule && model.value.residenceRegion)
  return true
})

const currentStepValidationMessage = computed(() => {
  if (!attemptedNext.value) return ''
  if (step.value === 0) return 'Veuillez renseigner les champs obligatoires (*) : Nom, Date de naissance et Genre.'
  if (step.value === 1) return 'Veuillez renseigner le Matricule et la Région de résidence.'
  return ''
})

function next() {
  attemptedNext.value = true
  if (step.value < steps.length - 1 && canNext.value) {
    step.value++
    attemptedNext.value = false
  }
}
function prev() { if (step.value > 0) step.value-- }
function submitForm() { emit('submit', { ...model.value }) }

onMounted(() => {
  model.value.recordType = model.value.recordType || 'ANCIEN_COMBATTANT'
  model.value.type = model.value.type || 'Soldat'
})
</script>

<template>
  <div class="space-y-8 font-sans">
    <!-- Stepper Header -->
    <div class="bg-white p-6 rounded-2xl shadow-sm border border-slate-100">
      <div class="flex justify-between items-center mb-4">
        <div>
          <h4 class="text-sm font-bold text-slate-400 uppercase tracking-widest">Étape {{ step + 1 }} sur {{ steps.length }}</h4>
          <h2 class="text-2xl font-bold text-[#1a2d4a]">{{ steps[step] }}</h2>
        </div>
        <div class="text-right">
          <span class="text-xs font-bold text-slate-400">{{ progress }}% complété</span>
        </div>
      </div>
      <div class="w-full bg-slate-100 h-2.5 rounded-full overflow-hidden">
        <div 
          class="bg-[#1a2d4a] h-full transition-all duration-500 ease-out" 
          :style="{ width: `${progress}%` }"
        ></div>
      </div>
    </div>

    <Alert v-if="attemptedNext && !canNext && currentStepValidationMessage" type="error" :message="currentStepValidationMessage" />

    <div class="bg-white p-8 rounded-3xl shadow-xl border border-slate-100 min-h-[400px]">
      <transition 
        enter-active-class="transition duration-300 ease-out"
        enter-from-class="opacity-0 translate-y-4"
        enter-to-class="opacity-100 translate-y-0"
        mode="out-in"
      >
        <div :key="step">
          <div v-if="step === 0">
            <FormStepIdentity v-model="model" />
          </div>
          <div v-else-if="step === 1">
            <FormStepService v-model="model" />
          </div>
          <div v-else-if="step === 2">
            <div class="grid lg:grid-cols-2 gap-8">
              <FormStepResidence v-model="model" />
              <div class="space-y-4">
                <h3 class="text-lg font-bold text-[#1a2d4a] border-b pb-2">Récapitulatif provisoire</h3>
                <ReviewCard :profile="model" />
              </div>
            </div>
          </div>
        </div>
      </transition>
    </div>

    <!-- Navigation Actions -->
    <div class="flex items-center justify-between bg-white p-4 rounded-2xl shadow-lg border border-slate-100">
      <div class="flex items-center gap-4">
        <button 
          class="btn btn-ghost text-slate-500 font-bold" 
          :disabled="step === 0" 
          @click="prev"
          aria-label="Étape précédente"
        >
          <i class="fas fa-arrow-left mr-2"></i> Précédent
        </button>
        <div v-if="saving" class="flex items-center text-xs text-emerald-600 font-bold animate-pulse">
           <i class="fas fa-cloud-upload-alt mr-2"></i> Brouillon actualisé...
        </div>
      </div>

      <div class="flex gap-3">
        <button 
          v-if="step < steps.length - 1" 
          class="btn bg-[#1a2d4a] border-none text-white px-8 hover:bg-[#2a3d5a] shadow-lg shadow-[#1a2d4a]/20" 
          @click="next"
          aria-label="Étape suivante"
        >
          Continuer <i class="fas fa-arrow-right ml-2"></i>
        </button>
        <button 
          v-else 
          class="btn bg-emerald-600 border-none text-white px-8 hover:bg-emerald-700 shadow-lg shadow-emerald-600/20" 
          @click="submitForm"
          aria-label="Enregistrer le dossier"
        >
          Enregistrer le dossier <i class="fas fa-save ml-2"></i>
        </button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.btn { text-transform: none; border-radius: 12px; }
</style>
