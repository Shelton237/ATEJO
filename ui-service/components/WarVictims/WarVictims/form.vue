<script setup lang="ts">
import { ref, watch, onMounted, defineEmits, defineProps, computed } from 'vue'
import type { Profile } from '~/model/types/Profile'
import { FormKit } from '@formkit/vue'
import AttachmentUploader from '~/components/common/AttachmentUploader.vue'
import Combobox from '~/components/common/Combobox.vue'
import PhotoFrame from '~/components/PhotoFrame/index.vue'
import { BIRTH_PLACES } from '~/constants/places'
import { REGIONS } from '~/constants/regions'

type FormProfile = Profile & { birthPlaceCustom?: string }

const TYPE_OPTIONS = [
  { label: 'Civil', value: 'Civil', icon: 'fa-user' },
  { label: 'Ancien combattant', value: 'Soldat', icon: 'fa-shield-halved' },
]

const corpsGrades: Record<string, string[]> = {
  'Gendarmerie Nationale': [
    "General d'Armee", "General de Corps d'Armee", "General de Division", "General de Brigade",
    'Colonel', 'Lieutenant-Colonel', "Chef d'Escadron", 'Capitaine', 'Lieutenant', 'Sous-Lieutenant',
    'Adjudant-Chef Major', 'Adjudant-Chef', 'Adjudant', 'Marechal-des-Logis Chef', 'Marechal-des-Logis',
    'Gendarme-Major', 'Gendarme', 'Eleve-Gendarme',
  ],
  'Armee de Terre': [
    "General d'Armee", "General de Corps d'Armee", "General de Division", "General de Brigade",
    'Colonel', 'Lieutenant-colonel', 'Chef de bataillon', 'Capitaine', 'Lieutenant', 'Sous-Lieutenant',
    'Adjudant-Chef Major', 'Adjudant-chef', 'Adjudant', 'Sergent-chef', 'Sergent', 'Caporal-chef', 'Caporal',
  ],
  "Armee de l'Air": [
    "General d'armee aerienne", "General de corps d'Armee", "General de division aerienne",
    "General de brigade aerienne", 'Colonel', 'Lieutenant-colonel', 'Commandant', 'Capitaine',
    'Lieutenant', 'Sous-lieutenant', 'Adjudant-Chef Major', 'Adjudant-chef', 'Adjudant',
    'Sergent-chef', 'Sergent', 'Caporal-chef', 'Caporal',
  ],
  'Marine Nationale': [
    'Amiral', "Vice-amiral d'Escadre", 'Vice-Amiral', 'Contre-amiral', 'Capitaine de vaisseau',
    'Capitaine de fregate', 'Capitaine de corvette', 'Lieutenant de Vaisseau',
    'Enseigne de Vaisseau de 1re cl.', 'Enseigne de Vaisseau de 2e cl.', 'Maitre principal Major',
    'Maitre Principal', 'Premier Maitre', 'Maitre', 'Second maitre',
    'Quartier-Maitre de 1re classe', 'Quartier-Maitre de 2e classe',
  ],
}

const props = defineProps<{
  currentProfile: Profile
  loading: boolean
  isEditing: boolean
  successMessage: string | null
  errorMessage: string | null
}>()

const emit = defineEmits<{
  (e: 'submit', isEditing: boolean): void
  (e: 'update:errorMessage', message: string | null): void
  (e: 'update:successMessage', message: string | null): void
  (e: 'update:currentProfile', profile: Profile): void
}>()

const formProfile = ref<FormProfile>({ ...props.currentProfile })
const showDocumentsModal = ref(false)
const documentsCount = computed(() => formProfile.value.documents?.length ?? 0)
const showMilitaryFields = computed(() => formProfile.value.type === 'Soldat')
const attachmentPreview = computed(() => formProfile.value.documents ?? [])
const grades = ref<string[]>([])
const showDeathMessageModal = ref(false)
const photoInputRef = ref<HTMLInputElement | null>(null)

watch(
  () => props.currentProfile,
  (newProfile) => {
    formProfile.value = { ...newProfile }
  },
  { immediate: true, deep: true },
)

watch(
  () => formProfile.value.profession,
  (newProfession) => {
    grades.value = corpsGrades[newProfession] || []
    if (!formProfile.value.grade && grades.value.length > 0) {
      formProfile.value.grade = grades.value[0]
    }
  },
  { immediate: true },
)

watch(
  () => formProfile.value.type,
  (newType) => {
    if (newType === 'Soldat' && !formProfile.value.profession) {
      formProfile.value.profession = 'Gendarmerie Nationale'
    }
  },
  { immediate: true },
)

onMounted(() => {
  if (!formProfile.value.profession) {
    formProfile.value.profession = 'Gendarmerie Nationale'
  }
})

watch(
  () => formProfile.value.isDeath,
  (isDeath) => {
    if (!isDeath) {
      formProfile.value.deathDate = ''
      formProfile.value.deathMessage = ''
      showDeathMessageModal.value = false
    }
  },
)

function handleError(message: string) {
  emit('update:errorMessage', message)
}

function handleSuccess(message: string) {
  emit('update:successMessage', message)
}

function resetMessages() {
  handleError(null)
  handleSuccess(null)
}

function resetForm(initialProfile: Profile) {
  formProfile.value = { ...initialProfile, deathMessage: '', isDeath: initialProfile.isDeath ?? false }
  resetMessages()
}

function validateFields(fields: Array<keyof Profile>) {
  return fields.every((field) => !!formProfile.value[field])
}

function submitForm() {
  const payload: FormProfile = { ...formProfile.value }

  if (payload.birthPlace === 'Autres' && payload.birthPlaceCustom) {
    payload.birthPlace = payload.birthPlaceCustom
    formProfile.value.birthPlace = payload.birthPlaceCustom
  }

  payload.birthDate = payload.birthDate || undefined
  payload.deathDate = payload.deathDate || undefined

  const requiredFields: Array<keyof Profile> = ['fullname', 'birthDate', 'birthPlace', 'residenceRegion', 'type']
  if (validateFields(requiredFields)) {
    if (payload.isDeath && !payload.deathDate) {
      handleError('Veuillez preciser la date de deces.')
      return
    }
    emit('submit', props.isEditing, payload)
    handleSuccess('Formulaire soumis avec succes.')
  } else {
    handleError('Veuillez remplir tous les champs obligatoires.')
  }
}

function submitDeathMessage() {
  formProfile.value.isDeath = true
  emit('update:currentProfile', formProfile.value)
  showDeathMessageModal.value = false
  handleSuccess('Message concernant le deces enregistre avec succes.')
}

function selectType(value: Profile['type']) {
  formProfile.value.type = value
}

function triggerPhotoUpload() {
  photoInputRef.value?.click()
}

function handlePhotoUpload(event: Event) {
  const input = event.target as HTMLInputElement
  const file = input?.files?.[0]
  if (!file) return
  const reader = new FileReader()
  reader.onload = () => {
    formProfile.value.photoBase64 = reader.result as string
  }
  reader.readAsDataURL(file)
}

function clearPhoto() {
  formProfile.value.photoBase64 = ''
  if (photoInputRef.value) {
    photoInputRef.value.value = ''
  }
}

function formatSize(bytes?: number) {
  if ((!bytes && bytes !== 0) || typeof bytes !== 'number') return ''
  if (bytes < 1024) return `${bytes} o`
  const kb = bytes / 1024
  if (kb < 1024) return `${kb.toFixed(1)} Ko`
  return `${(kb / 1024).toFixed(1)} Mo`
}
</script>

<template>
  <FormKit type="form" :actions="false" @submit="submitForm" :classes="{ form: 'flex flex-col' }">
    <div class="flex flex-col gap-10 lg:flex-row">
      <div class="flex-1 flex flex-col items-start">
        <div class="text-white px-2.5 bg-default rounded tracking-widest font-genesize text-2xl mb-2">IDENTITE</div>

        <div class="w-full">
          <label for="fullname" class="form-label font-semibold">Noms et prenoms<span class="text-red-600">*</span></label>
          <FormKit
            type="text"
            id="fullname"
            name="fullname"
            placeholder="Entrer le nom complet"
            v-model="formProfile.fullname"
            :validation="'required'"
          />
        </div>

        <div class="w-full space-y-4">
          <div>
            <label for="birthDate" class="form-label font-semibold">Date de naissance<span class="text-red-600">*</span></label>
            <FormKit
              type="date"
              id="birthDate"
              name="birthDate"
              v-model="formProfile.birthDate"
              :validation="'required'"
            />
          </div>
          <div>
            <label for="birthPlace" class="form-label font-semibold">Lieu de naissance<span class="text-red-600">*</span></label>
            <Combobox
              id="birthPlace"
              :options="BIRTH_PLACES"
              v-model="formProfile.birthPlace"
              placeholder="Rechercher ou saisir un lieu"
              class="w-full"
            />
          </div>
        </div>

        <div class="w-full space-y-4">
          <div>
            <label for="phoneNumber" class="form-label font-semibold">Contact telephonique</label>
            <FormKit
              type="text"
              inputmode="tel"
              id="phoneNumber"
              name="phoneNumber"
              placeholder="Ex: +237 6 XX XX XX XX"
              validation="matches:/^[0-9+ ]*$/"
              :validation-messages="{ matches: 'Utilisez uniquement des chiffres, des espaces ou le signe +.' }"
              v-model="formProfile.phoneNumber"
              :classes="{ input: 'w-full' }"
            />
          </div>
          <div>
            <label for="matricule" class="form-label font-semibold">N° Matricule d'Incorporation</label>
            <FormKit
              type="text"
              id="matricule"
              name="matricule"
              v-model="formProfile.matricule"
              :classes="{ input: 'w-full' }"
            />
          </div>
          <div>
            <div class="font-semibold">Genre</div>
            <FormKit
              type="radio"
              id="gender"
              name="gender"
              :options="[ { label: 'M', value: 'Masculin' }, { label: 'F', value: 'Feminin' } ]"
              v-model="formProfile.gender"
              :classes="{ outer: 'w-full h-11 flex items-center border rounded', fieldset: 'h-full flex items-center px-4', options: 'flex gap-5', wrapper: 'flex flex-row-reverse gap-1', inner: 'inline-flex' }"
            />
          </div>
        </div>

        <div class="w-full space-y-4">
          <div>
            <label for="residenceRegion" class="form-label font-semibold">Region de residence<span class="text-red-600">*</span></label>
            <Combobox
              id="residenceRegion"
              :options="REGIONS"
              v-model="formProfile.residenceRegion"
              placeholder="Rechercher ou saisir la region de residence"
              class="w-full"
            />
          </div>
          <div>
            <label for="residenceOrigin" class="form-label font-semibold">Region d'origine</label>
            <Combobox
              id="residenceOrigin"
              :options="REGIONS"
              v-model="formProfile.residenceOrigin"
              placeholder="Rechercher ou saisir la region d'origine"
              class="w-full"
            />
          </div>
        </div>

        <FormKit type="hidden" id="username" name="username" v-model="formProfile.username" />
        <FormKit type="hidden" id="userFullname" name="userFullname" v-model="formProfile.userFullname" />

        <div class="w-full">
          <label class="form-label font-semibold flex items-center gap-2">
            Ancien combattant ou Civil ?<span class="text-red-600">*</span>
          </label>
          <div class="type-chip-group">
            <button
              v-for="option in TYPE_OPTIONS"
              :key="option.value"
              type="button"
              class="type-chip"
              :class="{ 'type-chip--active': formProfile.type === option.value }"
              @click="selectType(option.value)"
            >
              <span class="type-chip__icon">
                <i :class="['fa-solid', option.icon]"></i>
              </span>
              <span class="type-chip__label">{{ option.label }}</span>
            </button>
          </div>
        </div>

        <div v-if="showMilitaryFields" class="w-full space-y-4">
          <div>
            <label for="corps" class="form-label font-semibold">Corps</label>
            <FormKit type="select" id="corps" v-model="formProfile.profession" :options="Object.keys(corpsGrades)" class="w-full" />
          </div>
          <div>
            <label for="grade" class="form-label font-semibold">Grade</label>
            <Combobox
              id="grade"
              :options="grades"
              v-model="formProfile.grade"
              placeholder="Selectionner ou saisir un grade"
              class="w-full"
            />
          </div>
        </div>
      </div>

      <div class="flex-1 flex flex-col items-start">
        <div class="w-full mb-6 rounded-2xl border border-slate-100 bg-white/95 p-5 shadow-md">
          <div class="flex flex-col items-center gap-3">
            <PhotoFrame :src="formProfile?.photoBase64" />
            <input
              ref="photoInputRef"
              type="file"
              class="hidden"
              accept="image/png,image/jpeg,image/jpg"
              @change="handlePhotoUpload"
            />
            <div class="flex flex-wrap gap-2">
              <button type="button" class="btn btn-xs btn-outline" @click="triggerPhotoUpload">
                Importer la photo 4x4
              </button>
              <button
                type="button"
                class="btn btn-xs btn-ghost text-rose-500 hover:text-rose-600"
                @click="clearPhoto"
                :disabled="!formProfile.photoBase64"
              >
                Retirer
              </button>
            </div>
            <p class="text-[11px] text-slate-400 text-center max-w-[180px]">
              Formats acceptes : JPG ou PNG (max 4 Mo). Photo cadre 4x4.
            </p>
          </div>
        </div>

        <div class="text-white px-2.5 bg-default rounded tracking-widest font-genesize text-2xl mb-2">NIVEAU</div>

        <div class="w-full">
          <label for="civilDiploma" class="form-label font-semibold">Diplome civil ou autre competence</label>
          <FormKit type="text" id="civilDiploma" name="civilDiploma" v-model="formProfile.civilDiploma" />
        </div>

        <template v-if="showMilitaryFields">
          <div class="w-full">
            <label for="militaryDiploma" class="form-label font-semibold">Diplome militaire de specialite</label>
            <FormKit type="text" id="militaryDiploma" name="militaryDiploma" v-model="formProfile.militaryDiploma" />
          </div>
          <div class="w-full">
            <label for="campaignOrMilitaryOperation" class="form-label font-semibold">Campagne / Operation militaire</label>
            <FormKit type="text" id="campaignOrMilitaryOperation" name="campaignOrMilitaryOperation" v-model="formProfile.campaignOrMilitaryOperation" />
          </div>
          <div class="w-full">
            <label for="retirementActNumber" class="form-label font-semibold">N° Acte de retraite</label>
            <FormKit type="text" id="retirementActNumber" name="retirementActNumber" v-model="formProfile.retirementActNumber" />
          </div>
        </template>

        <div class="w-full">
          <label for="healthStatus" class="form-label font-semibold">Etat de sante</label>
          <FormKit type="text" id="healthStatus" name="healthStatus" v-model="formProfile.healthStatus" placeholder="Entrer l'etat de sante" />
        </div>

        <div class="w-full">
          <label for="occupationOrReconversionActivity" class="form-label font-semibold">Occupation / Activite de reconversion</label>
          <FormKit type="text" id="occupationOrReconversionActivity" name="occupationOrReconversionActivity" v-model="formProfile.occupationOrReconversionActivity" />
        </div>

        <div class="w-full mt-6 rounded-2xl border border-slate-200 bg-white/80 p-4 shadow-sm">
          <div class="flex flex-wrap items-center justify-between gap-3">
            <div>
              <p class="font-semibold text-slate-800">Statut du dossier</p>
              <p class="text-xs text-slate-500">Cochez si la personne est decedee puis renseignez la date et le message.</p>
            </div>
            <label class="inline-flex items-center gap-2 text-sm font-semibold text-slate-600 cursor-pointer">
              <input type="checkbox" class="toggle toggle-success" v-model="formProfile.isDeath" />
              <span>Decede(e)</span>
            </label>
          </div>
          <div v-if="formProfile.isDeath" class="mt-4 grid gap-4 md:grid-cols-2">
            <div>
              <label for="deathDate" class="form-label font-semibold">Date de deces<span class="text-red-600">*</span></label>
              <FormKit type="date" id="deathDate" name="deathDate" v-model="formProfile.deathDate" />
            </div>
            <div class="flex flex-col gap-2">
              <label class="form-label font-semibold">Message concernant le deces</label>
              <button type="button" class="btn btn-outline" @click="showDeathMessageModal = true">
                {{ formProfile.deathMessage ? 'Modifier le message' : 'Renseigner le message' }}
              </button>
              <p v-if="formProfile.deathMessage" class="text-xs text-slate-500 truncate">
                {{ formProfile.deathMessage }}
              </p>
            </div>
          </div>
        </div>

        <div class="w-full mt-8">
          <button type="button" class="btn btn-outline w-full justify-center" @click="showDocumentsModal = true">
            Associer un dossier numerique
          </button>
          <p class="mt-2 text-xs text-slate-500 text-center">
            <span v-if="documentsCount > 0">
              {{ documentsCount }} document{{ documentsCount > 1 ? 's' : '' }} selectionne{{ documentsCount > 1 ? 's' : '' }}.
            </span>
            <span v-else>
              Aucun document selectionne.
            </span>
          </p>
        </div>
      </div>
    </div>

    <div class="w-full flex items-center justify-center gap-2">
      <button :disabled="props.loading" type="submit" class="btn btn-primary btn-wide mt-5 transition-transform transform hover:scale-105">
        <i v-if="props.loading" class="loading loading-bars loading-lg"></i>
        <i v-else class="fas fa-save mr-2"></i> {{ props.isEditing ? 'Mettre à jour' : 'Enregistrer' }}
      </button>
      <button type="button" @click="resetForm" class="btn btn-secondary btn-wide mt-5 transition-transform transform hover:scale-105">
        <i class="fas fa-undo mr-2"></i> Réinitialiser
      </button>
    </div>
  </FormKit>

  <div v-if="showDocumentsModal" class="fixed inset-0 bg-gray-900 bg-opacity-50 flex items-center justify-center z-50">
    <div class="bg-white p-6 rounded-2xl shadow-xl w-full max-w-2xl">
      <div class="flex items-center justify-between mb-4">
        <h2 class="text-xl font-bold text-slate-900">Dossier numérique</h2>
        <button class="btn btn-sm btn-ghost" @click="showDocumentsModal = false">Fermer</button>
      </div>
      <p class="text-sm text-slate-500 mb-4">Importez ici les documents PDF associés au dossier (jusqu'à 10 fichiers, 6 Mo maximum chacun).</p>
      <AttachmentUploader v-model="formProfile.documents" />
      <div class="mt-6 flex justify-end gap-3">
        <button class="btn btn-secondary" @click="showDocumentsModal = false">Fermer</button>
      </div>
    </div>
  </div>

  <div v-if="showDeathMessageModal" class="fixed inset-0 bg-gray-900 bg-opacity-50 flex items-center justify-center z-50">
    <div class="bg-white p-5 rounded shadow-lg w-96">
      <h2 class="text-xl font-bold mb-4">Message concernant le décès</h2>
      <textarea
        v-model="formProfile.deathMessage"
        placeholder="Écrivez un message concernant le décès..."
        class="w-full h-32 p-2 border rounded"
      ></textarea>
      <div class="flex justify-end gap-2 mt-4">
        <button @click="showDeathMessageModal = false" class="btn btn-secondary">Annuler</button>
        <button @click="submitDeathMessage" class="btn btn-primary">Valider</button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.type-chip-group {
  display: flex;
  gap: 0.5rem;
  flex-wrap: wrap;
}

.type-chip {
  border-radius: 9999px;
  border: 1px solid #cdeacd;
  background-color: #f1fbf1;
  padding: 0.4rem 0.75rem;
  font-size: 0.85rem;
  color: #4a4f6a;
  display: inline-flex;
  align-items: center;
  gap: 0.35rem;
  transition: all 0.15s ease;
}

.type-chip__icon {
  color: #3b945e;
}

.type-chip:hover {
  border-color: #5fb97a;
  color: #2d2f4d;
}

.type-chip--active {
  border-color: #3b945e;
  color: #fff;
  background-color: #3b945e;
  box-shadow: 0 6px 16px rgba(59, 148, 94, 0.25);
}

.type-chip--active .type-chip__icon {
  color: #fff;
}
</style>
