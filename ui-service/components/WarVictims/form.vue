<script setup lang="ts">
import { ref, watch, onMounted, computed } from 'vue'
import type { Profile } from '~/model/types/Profile'
import { FormKit } from '@formkit/vue'
import AttachmentUploader from '~/components/common/AttachmentUploader.vue'
import Combobox from '~/components/common/Combobox.vue'
import PhotoFrame from '~/components/PhotoFrame/index.vue'
import { BIRTH_PLACES } from '~/constants/places'
import { REGIONS } from '~/constants/regions'
import civilImg from '~/assets/images/civil.svg'
import soldatImg from '~/assets/images/soldat.svg'

type FormProfile = Profile & { birthPlaceCustom?: string }

// ── Proposition 6 : cards illustrées avec assets existants ──
const TYPE_OPTIONS_CARDS = [
  { label: 'Civil', value: 'Civil', img: civilImg, desc: 'Non militaire' },
  { label: 'Ancien combattant', value: 'Soldat', img: soldatImg, desc: 'Personnel militaire' },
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
  (e: 'submit', isEditing: boolean, profile: Profile): void
  (e: 'update:errorMessage', message: string | null): void
  (e: 'update:successMessage', message: string | null): void
  (e: 'update:currentProfile', profile: Profile): void
}>()

const formProfile = ref<FormProfile>({ ...props.currentProfile })
const showDocumentsModal = ref(false)
const documentsCount = computed(() => formProfile.value.documents?.length ?? 0)
const showMilitaryFields = computed(() => formProfile.value.type === 'Soldat')
const grades = ref<string[]>([])
const showDeathMessageModal = ref(false)
const photoInputRef = ref<HTMLInputElement | null>(null)

watch(
  () => props.currentProfile,
  (newProfile) => { formProfile.value = { ...newProfile } },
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

function handleError(message: string) { emit('update:errorMessage', message) }
function handleSuccess(message: string) { emit('update:successMessage', message) }
function resetMessages() { handleError(null); handleSuccess(null) }

function resetForm(initialProfile: Profile) {
  formProfile.value = { ...initialProfile, deathMessage: '', isDeath: initialProfile.isDeath ?? false }
  resetMessages()
}

function handleResetClick() {
  resetForm(props.currentProfile)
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
      handleError('Veuillez préciser la date de décès.')
      return
    }
    emit('submit', props.isEditing, payload)
    handleSuccess('Formulaire soumis avec succès.')
  } else {
    handleError('Veuillez remplir tous les champs obligatoires.')
  }
}

function submitDeathMessage() {
  formProfile.value.isDeath = true
  emit('update:currentProfile', formProfile.value)
  showDeathMessageModal.value = false
  handleSuccess('Message concernant le décès enregistré avec succès.')
}

function selectType(value: Profile['type']) { formProfile.value.type = value }
function triggerPhotoUpload() { photoInputRef.value?.click() }

function handlePhotoUpload(event: Event) {
  const input = event.target as HTMLInputElement
  const file = input?.files?.[0]
  if (!file) return
  const reader = new FileReader()
  reader.onload = () => { formProfile.value.photoBase64 = reader.result as string }
  reader.readAsDataURL(file)
}

function clearPhoto() {
  formProfile.value.photoBase64 = ''
  if (photoInputRef.value) photoInputRef.value.value = ''
}
</script>

<template>
  <FormKit type="form" :actions="false" @submit="submitForm" :classes="{ form: 'form-root' }">

    <div class="form-body">

      <!-- ══ SECTION IDENTITÉ ══ -->
      <!-- Proposition 4 : titre avec border-left accent au lieu du badge filled -->
      <div class="section-title">IDENTITÉ</div>

      <!-- Proposition 3 : Photo + champs identité côte à côte -->
      <div class="identity-header">
        <div class="photo-block">
          <PhotoFrame :src="formProfile?.photoBase64" />
          <input ref="photoInputRef" type="file" class="hidden" accept="image/png,image/jpeg,image/jpg" @change="handlePhotoUpload" />
          <div class="flex flex-wrap gap-2 mt-2 justify-center">
            <button type="button" class="btn btn-xs btn-outline" @click="triggerPhotoUpload">
              <i class="fa-solid fa-camera mr-1"></i> Photo 4x4
            </button>
            <button type="button" class="btn btn-xs btn-ghost text-rose-500 hover:text-rose-600" @click="clearPhoto" :disabled="!formProfile.photoBase64">
              Retirer
            </button>
          </div>
        </div>

        <div class="identity-fields">
          <div>
            <label for="fullname" class="form-label">Noms et prénoms<span class="text-red-600">*</span></label>
            <FormKit type="text" id="fullname" name="fullname" placeholder="Entrer le nom complet" v-model="formProfile.fullname" :validation="'required'" />
          </div>
          <!-- Proposition 1 : grille 2 colonnes -->
          <div class="grid grid-cols-2 gap-3">
            <div>
              <label for="matricule" class="form-label">N° Matricule</label>
              <FormKit type="text" id="matricule" name="matricule" v-model="formProfile.matricule" :classes="{ input: 'w-full' }" />
            </div>
            <div>
              <!-- Proposition 2 : chips genre cohérents avec le reste du form -->
              <label class="form-label">Genre</label>
              <div class="gender-chips">
                <button type="button" :class="['gender-chip', formProfile.gender === 'Masculin' ? 'gender-chip--active' : '']" @click="formProfile.gender = 'Masculin'">
                  <i class="fa-solid fa-mars"></i> Masculin
                </button>
                <button type="button" :class="['gender-chip', formProfile.gender === 'Feminin' ? 'gender-chip--active gender-chip--female' : '']" @click="formProfile.gender = 'Feminin'">
                  <i class="fa-solid fa-venus"></i> Féminin
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- Proposition 1 : grille 2 colonnes pour naissance + contact + régions -->
      <div class="form-grid">
        <div>
          <label for="birthDate" class="form-label">Date de naissance<span class="text-red-600">*</span></label>
          <FormKit type="date" id="birthDate" name="birthDate" v-model="formProfile.birthDate" :validation="'required'" />
        </div>
        <div>
          <label for="birthPlace" class="form-label">Lieu de naissance<span class="text-red-600">*</span></label>
          <Combobox id="birthPlace" :options="BIRTH_PLACES" v-model="formProfile.birthPlace" placeholder="Rechercher ou saisir un lieu" class="w-full" />
        </div>
        <div>
          <label for="phoneNumber" class="form-label">Contact téléphonique</label>
          <FormKit type="text" inputmode="tel" id="phoneNumber" name="phoneNumber" placeholder="Ex: +237 6 XX XX XX XX" validation="matches:/^[0-9+ ]*$/" :validation-messages="{ matches: 'Uniquement chiffres, espaces ou +.' }" v-model="formProfile.phoneNumber" :classes="{ input: 'w-full' }" />
        </div>
        <div>
          <label for="residenceRegion" class="form-label">Région de résidence<span class="text-red-600">*</span></label>
          <Combobox id="residenceRegion" :options="REGIONS" v-model="formProfile.residenceRegion" placeholder="Région de résidence" class="w-full" />
        </div>
        <div>
          <label for="residenceOrigin" class="form-label">Région d'origine</label>
          <Combobox id="residenceOrigin" :options="REGIONS" v-model="formProfile.residenceOrigin" placeholder="Région d'origine" class="w-full" />
        </div>
      </div>

      <FormKit type="hidden" id="username" name="username" v-model="formProfile.username" />
      <FormKit type="hidden" id="userFullname" name="userFullname" v-model="formProfile.userFullname" />

      <!-- ══ SECTION STATUT ══ -->
      <div class="section-title">STATUT <span class="required-mark">*</span></div>

      <!-- Proposition 6 : cards illustrées avec civil.svg et soldat.svg -->
      <div class="type-card-group">
        <button
          v-for="option in TYPE_OPTIONS_CARDS"
          :key="option.value"
          type="button"
          class="type-card"
          :class="{ 'type-card--active': formProfile.type === option.value }"
          @click="selectType(option.value)"
        >
          <img :src="option.img" :alt="option.label" class="type-card__img" />
          <span class="type-card__label">{{ option.label }}</span>
          <span class="type-card__desc">{{ option.desc }}</span>
          <span v-if="formProfile.type === option.value" class="type-card__check">
            <i class="fa-solid fa-circle-check"></i>
          </span>
        </button>
      </div>

      <!-- Champs militaires conditionnels -->
      <div v-if="showMilitaryFields" class="military-section">
        <div class="form-grid">
          <div>
            <label for="corps" class="form-label">Corps</label>
            <FormKit type="select" id="corps" v-model="formProfile.profession" :options="Object.keys(corpsGrades)" class="w-full" />
          </div>
          <div>
            <label for="grade" class="form-label">Grade</label>
            <Combobox id="grade" :options="grades" v-model="formProfile.grade" placeholder="Sélectionner ou saisir un grade" class="w-full" />
          </div>
          <div class="col-span-2">
            <label for="campaignOrMilitaryOperation" class="form-label">Campagne / Opération militaire</label>
            <FormKit type="text" id="campaignOrMilitaryOperation" name="campaignOrMilitaryOperation" v-model="formProfile.campaignOrMilitaryOperation" placeholder="Ex: Opération Epervier" />
          </div>
          <div>
            <label for="retirementActNumber" class="form-label">N° Acte de retraite</label>
            <FormKit type="text" id="retirementActNumber" name="retirementActNumber" v-model="formProfile.retirementActNumber" />
          </div>
          <div>
            <label for="militaryDiploma" class="form-label">Diplôme militaire</label>
            <FormKit type="text" id="militaryDiploma" name="militaryDiploma" v-model="formProfile.militaryDiploma" />
          </div>
        </div>
      </div>

      <!-- ══ SECTION NIVEAU ══ -->
      <div class="section-title">NIVEAU</div>
      <div class="form-grid">
        <div :class="showMilitaryFields ? '' : 'col-span-2'">
          <label for="civilDiploma" class="form-label">Diplôme civil ou autre compétence</label>
          <FormKit type="text" id="civilDiploma" name="civilDiploma" v-model="formProfile.civilDiploma" placeholder="Ex: Baccalauréat, BTS..." />
        </div>
        <div>
          <label for="healthStatus" class="form-label">État de santé</label>
          <FormKit type="text" id="healthStatus" name="healthStatus" v-model="formProfile.healthStatus" placeholder="Ex: Bonne santé" />
        </div>
        <div>
          <label for="occupationOrReconversionActivity" class="form-label">Occupation / Reconversion</label>
          <FormKit type="text" id="occupationOrReconversionActivity" name="occupationOrReconversionActivity" v-model="formProfile.occupationOrReconversionActivity" />
        </div>
      </div>

      <!-- ══ SECTION DOSSIER ══ -->
      <div class="section-title">DOSSIER</div>

      <!-- Statut décès -->
      <div class="status-card" :class="{ 'status-card--death': formProfile.isDeath }">
        <div class="flex flex-wrap items-center justify-between gap-3">
          <div>
            <p class="font-semibold text-slate-800 text-sm">Statut du dossier</p>
            <p class="text-xs text-slate-500">Cochez si la personne est décédée puis renseignez la date.</p>
          </div>
          <label class="inline-flex items-center gap-2 text-sm font-semibold text-slate-600 cursor-pointer">
            <input type="checkbox" class="toggle toggle-success" v-model="formProfile.isDeath" />
            <span>Décédé(e)</span>
          </label>
        </div>
        <div v-if="formProfile.isDeath" class="mt-4 grid gap-4 md:grid-cols-2">
          <div>
            <label for="deathDate" class="form-label">Date de décès<span class="text-red-600">*</span></label>
            <FormKit type="date" id="deathDate" name="deathDate" v-model="formProfile.deathDate" />
          </div>
          <div class="flex flex-col gap-2">
            <label class="form-label">Message concernant le décès</label>
            <button type="button" class="btn btn-outline" @click="showDeathMessageModal = true">
              {{ formProfile.deathMessage ? 'Modifier le message' : 'Renseigner le message' }}
            </button>
            <p v-if="formProfile.deathMessage" class="text-xs text-slate-500 truncate">{{ formProfile.deathMessage }}</p>
          </div>
        </div>
      </div>

      <!-- Bouton documents -->
      <button type="button" class="btn-documents" @click="showDocumentsModal = true">
        <i class="fa-solid fa-paperclip"></i>
        <span v-if="documentsCount > 0">{{ documentsCount }} document{{ documentsCount > 1 ? 's' : '' }} sélectionné{{ documentsCount > 1 ? 's' : '' }}</span>
        <span v-else>Associer un dossier numérique</span>
        <span v-if="documentsCount > 0" class="doc-badge">{{ documentsCount }}</span>
      </button>

    </div><!-- /form-body -->

    <!-- Proposition 5 : barre d'action sticky en bas -->
    <div class="sticky-action-bar">
      <button type="button" @click="handleResetClick" class="btn btn-secondary">
        <i class="fas fa-undo mr-2"></i> Réinitialiser
      </button>
      <button type="submit" :disabled="props.loading" class="btn btn-primary">
        <i v-if="props.loading" class="loading loading-bars loading-sm mr-2"></i>
        <i v-else class="fas fa-save mr-2"></i>
        {{ props.isEditing ? 'Mettre à jour' : 'Enregistrer' }}
      </button>
    </div>

  </FormKit>

  <!-- Modal documents -->
  <div v-if="showDocumentsModal" class="modal-overlay" @click.self="showDocumentsModal = false">
    <div class="modal-box">
      <div class="flex items-center justify-between mb-4">
        <h2 class="text-lg font-bold text-[#1a2d4a]">Dossier numérique</h2>
        <button class="btn btn-sm btn-ghost" @click="showDocumentsModal = false">
          <i class="fa-solid fa-xmark"></i>
        </button>
      </div>
      <p class="text-sm text-slate-500 mb-4">Importez les documents PDF associés au dossier (jusqu'à 10 fichiers, 6 Mo max).</p>
      <AttachmentUploader v-model="formProfile.documents" />
      <div class="mt-6 flex justify-end">
        <button class="btn btn-secondary" @click="showDocumentsModal = false">Fermer</button>
      </div>
    </div>
  </div>

  <!-- Modal message décès -->
  <div v-if="showDeathMessageModal" class="modal-overlay" @click.self="showDeathMessageModal = false">
    <div class="modal-box modal-box--sm">
      <div class="flex items-center justify-between mb-4">
        <h2 class="text-lg font-bold text-[#1a2d4a]">Message concernant le décès</h2>
        <button class="btn btn-sm btn-ghost" @click="showDeathMessageModal = false">
          <i class="fa-solid fa-xmark"></i>
        </button>
      </div>
      <textarea v-model="formProfile.deathMessage" placeholder="Écrivez un message concernant le décès..." class="death-textarea"></textarea>
      <div class="flex justify-end gap-2 mt-4">
        <button @click="showDeathMessageModal = false" class="btn btn-secondary">Annuler</button>
        <button @click="submitDeathMessage" class="btn btn-primary">Valider</button>
      </div>
    </div>
  </div>
</template>

<style scoped>
/* ── Root ── */
.form-root {
  display: flex;
  flex-direction: column;
}

.form-body {
  padding: 1.5rem 1.5rem 1rem;
  display: flex;
  flex-direction: column;
  gap: 1.25rem;
}

/* ── Proposition 4 : Titres section — border-left accent ── */
.section-title {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  border-left: 4px solid #4D6079;
  padding-left: 0.75rem;
  font-family: 'Genesize Grotesk', sans-serif;
  font-size: 1.1rem;
  letter-spacing: 0.06em;
  color: #1a2d4a;
  line-height: 1;
}

.required-mark {
  color: #dc2626;
  font-size: 0.9rem;
  font-family: 'Inter', sans-serif;
}

/* ── Proposition 3 : Bloc identité photo + champs ── */
.identity-header {
  display: grid;
  grid-template-columns: 140px 1fr;
  gap: 1.25rem;
  align-items: start;
}

@media (max-width: 560px) {
  .identity-header {
    grid-template-columns: 1fr;
  }
}

.photo-block {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 0;
}

.identity-fields {
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
}

/* ── Proposition 1 : Grille 2 colonnes ── */
.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 1rem;
}

@media (max-width: 560px) {
  .form-grid {
    grid-template-columns: 1fr;
  }
}

.col-span-2 {
  grid-column: 1 / -1;
}

/* ── Proposition 2 : Chips genre ── */
.gender-chips {
  display: flex;
  gap: 0.5rem;
  height: 2.75rem;
}

.gender-chip {
  flex: 1;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 0.35rem;
  font-size: 0.82rem;
  font-weight: 600;
  border-radius: 0.75rem;
  border: 1.5px solid #e2e8f0;
  background: #f8fafc;
  color: #64748b;
  cursor: pointer;
  transition: all 0.15s ease;
}

.gender-chip:hover {
  border-color: #4D6079;
  color: #4D6079;
}

.gender-chip--active {
  background: #1a2d4a;
  border-color: #1a2d4a;
  color: #fff;
}

.gender-chip--female.gender-chip--active {
  background: #be185d;
  border-color: #be185d;
  color: #fff;
}

/* ── Proposition 6 : Cards type avec illustration ── */
.type-card-group {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 1rem;
}

@media (max-width: 480px) {
  .type-card-group {
    grid-template-columns: 1fr;
  }
}

.type-card {
  position: relative;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 0.35rem;
  padding: 1rem 0.75rem;
  border-radius: 1rem;
  border: 2px solid #e2e8f0;
  background: #f8fafc;
  cursor: pointer;
  transition: all 0.2s ease;
  text-align: center;
}

.type-card:hover {
  border-color: #4D6079;
  background: #f1f4f8;
}

.type-card--active {
  border-color: #1a2d4a;
  background: #f0f4fa;
  box-shadow: 0 4px 16px rgba(26, 45, 74, 0.12);
}

.type-card__img {
  width: 56px;
  height: 56px;
  object-fit: contain;
}

.type-card__label {
  font-size: 0.88rem;
  font-weight: 700;
  color: #1a2d4a;
  letter-spacing: 0.01em;
}

.type-card__desc {
  font-size: 0.72rem;
  color: #94a3b8;
}

.type-card__check {
  position: absolute;
  top: 0.5rem;
  right: 0.5rem;
  color: #1a2d4a;
  font-size: 1rem;
}

/* ── Champs militaires ── */
.military-section {
  background: #f8fafc;
  border: 1px solid #e2e8f0;
  border-radius: 0.75rem;
  padding: 1rem;
}

/* ── Statut décès ── */
.status-card {
  border: 1.5px solid #e2e8f0;
  border-radius: 0.75rem;
  padding: 1rem;
  background: #f8fafc;
  transition: border-color 0.2s, background 0.2s;
}

.status-card--death {
  border-color: #fca5a5;
  background: #fff5f5;
}

/* ── Bouton documents ── */
.btn-documents {
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.6rem;
  padding: 0.75rem 1rem;
  border: 1.5px dashed #cbd5e1;
  border-radius: 0.75rem;
  background: #f8fafc;
  color: #4D6079;
  font-size: 0.85rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
}

.btn-documents:hover {
  border-color: #4D6079;
  background: #f1f4f8;
  color: #1a2d4a;
}

.doc-badge {
  background: #1a2d4a;
  color: #fff;
  font-size: 0.7rem;
  font-weight: 700;
  min-width: 20px;
  height: 20px;
  border-radius: 999px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 0 0.35rem;
}

/* ── Proposition 5 : Barre d'action sticky ── */
.sticky-action-bar {
  position: sticky;
  bottom: 0;
  display: flex;
  justify-content: flex-end;
  gap: 0.75rem;
  padding: 0.875rem 1.5rem;
  background: rgba(255, 255, 255, 0.97);
  backdrop-filter: blur(8px);
  border-top: 1px solid #e2e8f0;
  border-radius: 0 0 1rem 1rem;
}

/* ── Modals ── */
.modal-overlay {
  position: fixed;
  inset: 0;
  background: rgba(15, 23, 42, 0.55);
  backdrop-filter: blur(3px);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 9999;
  padding: 1rem;
}

.modal-box {
  background: #fff;
  border-radius: 1.25rem;
  box-shadow: 0 24px 56px rgba(0, 0, 0, 0.2);
  width: 100%;
  max-width: 640px;
  max-height: 90vh;
  overflow-y: auto;
  padding: 1.5rem;
}

.modal-box--sm {
  max-width: 420px;
}

.death-textarea {
  width: 100%;
  height: 120px;
  padding: 0.75rem;
  border: 1.5px solid #e2e8f0;
  border-radius: 0.75rem;
  font-size: 0.85rem;
  color: #1e293b;
  resize: none;
  outline: none;
  font-family: 'Inter', sans-serif;
  transition: border-color 0.2s;
}

.death-textarea:focus {
  border-color: #4D6079;
  box-shadow: 0 0 0 3px rgba(77, 96, 121, 0.1);
}

.hidden { display: none; }
</style>
