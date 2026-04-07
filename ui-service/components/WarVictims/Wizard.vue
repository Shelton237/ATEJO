<script setup lang="ts">
import { ref, computed, watch, onMounted } from 'vue'
import type { Profile } from '~/model/types/Profile'
import FormStepIdentity from '~/components/WarVictims/FormStepIdentity.vue'
import FormStepService from '~/components/WarVictims/FormStepService.vue'
import FormStepResidence from '~/components/WarVictims/FormStepResidence.vue'
import ReviewCard from '~/components/WarVictims/ReviewCard.vue'
import { useFormDraft } from '~/composables/useFormDraft'

const props = defineProps<{ initial: Profile }>()
const emit = defineEmits<{ (e:'submit', profile: Profile): void }>()

const { data: model, saving, reset } = useFormDraft<Profile>('war-victim:wizard', props.initial)
const step = ref(0)
const attemptedNext = ref(false)
const stepsFixed = ['Identité','Service','Résidence','Récap']
const steps = ['Identité','Service','Résidence','Récap']

const canNext = computed(() => {
  if (step.value === 0) return !!(model.value.fullname && model.value.birthDate && model.value.birthPlace)
  if (step.value === 2) return !!(model.value.residenceRegion)
  return true
})

const identityErrors = computed(() => {
  const errs: string[] = []
  if (!model.value.fullname) errs.push('Noms et prénoms')
  if (!model.value.birthDate) errs.push('Date de naissance')
  if (!model.value.birthPlace) errs.push('Lieu de naissance')
  return errs
})

const residenceErrors = computed(() => {
  const errs: string[] = []
  if (!model.value.residenceRegion) errs.push('Région de résidence')
  return errs
})

const validationMessage = computed(() => {
  if (!attemptedNext.value || canNext.value) return ''
  if (step.value === 0 && identityErrors.value.length)
    return `Veuillez compléter: ${identityErrors.value.join(', ')}`
  if (step.value === 2 && residenceErrors.value.length)
    return `Veuillez compléter: ${residenceErrors.value.join(', ')}`
  return ''
})

function next() {
  attemptedNext.value = true
  if (step.value < stepsFixed.length - 1 && canNext.value) {
    step.value++
    attemptedNext.value = false
  }
}
function prev() { if (step.value > 0) step.value-- }
function submit() { emit('submit', { ...model.value }) }

onMounted(() => {
  // Valeurs par défaut
  model.value.recordType = model.value.recordType || 'VICTIME_DE_GUERRE'
  model.value.gender = model.value.gender || 'Masculin'
  model.value.type = model.value.type || 'Civil'
})
</script>

<template>
  <div class="space-y-4">
    <ul class="steps w-full">
      <li v-for="(s,i) in stepsFixed" :key="s" class="step" :class="{ 'step-primary': i <= step }">{{ s }}</li>
    </ul>
    <Alert v-if="attemptedNext && !canNext && validationMessage" type="error" :message="validationMessage" />

    <div v-show="step === 0">
      <FormStepIdentity v-model="model" />
    </div>
    <div v-show="step === 1">
      <FormStepService v-model="model" />
    </div>
    <div v-show="step === 2">
      <FormStepResidence v-model="model" />
    </div>
    <div v-show="step === 3">
      <ReviewCard :profile="model" />
    </div>

    <div class="flex items-center justify-between pt-2">
      <div class="text-sm text-gray-500" v-if="saving">Sauvegarde du brouillon…</div>
      <div class="flex gap-2 ml-auto">
        <button class="btn" :disabled="step===0" @click="prev">Précédent</button>
        <button v-if="step < 3" class="btn btn-primary" :disabled="!canNext" @click="next">Suivant</button>
        <button v-else class="btn btn-success" @click="submit">Enregistrer</button>
      </div>
    </div>
  </div>
</template>
