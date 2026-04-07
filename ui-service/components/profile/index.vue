<script setup lang="ts">
import type { Profile, Attachment } from "~/model/types/Profile"; 
import { useDaisyUiModal } from "~/composables/useDaisyUiModal";
import { computed, ref } from 'vue';
import CivilImage from '~/assets/images/civil.svg';
import SoldatImage from '~/assets/images/soldat.svg';
import { warVictimsService } from "../../services/warVictimsService";

const { modalRef, openModal, closeModal } = useDaisyUiModal();
const confirmModalRef = ref<HTMLDialogElement | null>(null); // Référence du modal de confirmation
const loading = ref(false); // État de chargement pour le loader
const errorMessage = ref<string | null>(null); // Message d'erreur
const successMessage = ref<string | null>(null); // Message de succès
const role = ref('');
const detailedProfile = ref<Profile | null>(null);
const detailsLoading = ref(false);
const detailsError = ref<string | null>(null);

// Define the emit function to notify the parent
const emit = defineEmits(['profileDeleted']);

const props = defineProps<{
  profile: Profile;
  editLink: string;
}>();

// Méthode pour déterminer l'abréviation en fonction de `recordType`
function getAbbreviation(recordType: string): string {
  switch (recordType) {
    case 'VICTIME_DE_GUERRE':
      return 'VG';
    case 'ANCIEN_COMBATTANT':
      return 'AC';
    case 'MORT_EN_OPERATIONS':
      return 'MO';
    default:
      return 'DD';
  }
}

function formatDate(dateString: string): string {
  if (!dateString) return 'Date inconnue';
  const date = new Date(dateString);
  const day = String(date.getDate()).padStart(2, '0');
  const month = String(date.getMonth() + 1).padStart(2, '0'); // Mois commence à 0
  const year = date.getFullYear();
  return `${day}-${month}-${year}`;
}

// Ouvrir le modal de confirmation
const openConfirmModal = () => {
  confirmModalRef.value?.showModal();
  errorMessage.value = null;
  successMessage.value = null;
};

// Fermer le modal de confirmation
const closeConfirmModal = () => {
  confirmModalRef.value?.close();
  loading.value = false; // Réinitialiser le chargement
};

// Méthode pour gérer la suppression du profil avec indicateur de chargement
const deleteProfile = async () => {
  loading.value = true; // Activer le chargement
  errorMessage.value = null;
  successMessage.value = null;

  try {
    const isDeleted = await warVictimsService.deleteWarVictim(props.profile.id);

    if (isDeleted) {
      successMessage.value = "Profil supprimé avec succès.";
      closeModal();
      // Ferme le modal principal après 5 secondes
      setTimeout(() => {
        closeConfirmModal(); 
        emit('profileDeleted'); // Notify parent to reload data
      }, 5000); // 5 seconds in milliseconds  
    } else {
      throw new Error("La suppression n'a pas été effectuée avec succès.");
    }
  } catch (error) {
    errorMessage.value = "Erreur lors de la suppression du profil.";
    console.error("Erreur lors de la suppression :", error);
  } finally {
    loading.value = false; // Désactiver le chargement
  }
};

// Fonction pour obtenir l'image du profil
const getProfileImage = computed(() => {
  const type = detailedProfile.value?.type ?? props.profile.type;
  return type === 'Civil' ? CivilImage : SoldatImage;
});

const profilePhoto = computed(() => detailedProfile.value?.photoBase64 || props.profile.photoBase64 || getProfileImage.value);
const attachments = computed(() => detailedProfile.value?.documents ?? props.profile.documents ?? []);

function formatSize(bytes?: number) {
  if ((!bytes && bytes !== 0) || typeof bytes !== 'number') return '';
  if (bytes < 1024) return `${bytes} o`;
  const kb = bytes / 1024;
  if (kb < 1024) return `${kb.toFixed(1)} Ko`;
  return `${(kb / 1024).toFixed(1)} Mo`;
}

function openAttachment(attachment: Attachment) {
  if (!attachment?.data) return;
  const url = `data:${attachment.contentType || 'application/pdf'};base64,${attachment.data}`;
  const win = window.open(url, '_blank');
  if (win) win.focus();
}

function downloadAttachment(attachment: Attachment) {
  if (!attachment?.data) return;
  const link = document.createElement('a');
  link.href = `data:${attachment.contentType || 'application/pdf'};base64,${attachment.data}`;
  link.download = attachment.fileName || 'document.pdf';
  document.body.appendChild(link);
  link.click();
  link.remove();
}

async function handleOpenModal() {
  detailsError.value = null;
  detailsLoading.value = true;
  openModal();
  try {
    const fetched = await warVictimsService.getWarVictimById(String(props.profile.id));
    if (fetched) {
      detailedProfile.value = fetched;
    }
  } catch (error) {
    console.error('Erreur chargement profil complet', error);
    detailsError.value = "Impossible de charger le dossier complet.";
  } finally {
    detailsLoading.value = false;
  }
}

onMounted(() => {
  const currentUser = JSON.parse(localStorage.getItem("CURRENT_USER") || '{}');
  role.value = currentUser.role || '';
});
</script>

<template>
  <!-- Carte de profil -->
<div @click="handleOpenModal" 
     class="relative shadow-md  bg-gray-default text-black hover:bg-default hover:text-white p-4 cursor-pointer flex flex-col gap-4 rounded-lg transition-all duration-300">
  <!-- Case à cocher en haut à droite -->
  <div v-if="props.profile.checked" class="absolute top-2 right-2">
    <input type="checkbox" v-model="props.profile.checked" class="w-5 h-5 cursor-pointer accent-blue-600">
  </div>

  <!-- En-tête de la carte -->
  <div class="flex items-center justify-between">
    <div class="flex items-center gap-3">
      <div class="w-10 h-10 bg-black text-white font-medium flex items-center justify-center rounded-full">
        {{ getAbbreviation(props.profile.recordType) }}
      </div>
      <img v-if="props.profile.photoBase64" :src="props.profile.photoBase64" alt="Photo" class="w-10 h-10 rounded object-cover" />
    </div>
    <img :src="getProfileImage" alt="Profile badge" class="w-12 h-12 rounded-full">
  </div>

  <!-- Informations principales -->
  <div class="flex flex-col gap-1">
    <div class="text-lg font-bold uppercase truncate">{{ props.profile.fullname || 'Nom inconnu' }}</div>
    <div class="text-sm font-medium text-gray-700">#{{ props.profile.profession || 'Profession non spécifiée' }}</div>
  </div>

  <!-- Statut de décès -->
  <div class="text-sm flex items-center justify-between mt-2">
    <div class="font-medium text-gray-600">Statut :</div>
    <div class="font-bold italic text-red-500">
      {{ props.profile.isDeath 
          ? `Décédé (${formatDate(props.profile.deathDate) || 'Date inconnue'})` 
          : 'Non Décédé' }}
    </div>
  </div>
</div>

  <dialog ref="modalRef" class="modal">
  <div class="modal-box w-8/12 max-w-2xl relative">
    <!-- Bouton de fermeture -->
    <button 
      @click="closeModal" 
      class="absolute right-2 top-2 w-9 h-9 bg-zinc-200 hover:bg-zinc-300 flex items-center justify-center rounded-full">
      <IconClose class="w-5 h-5"/>
    </button>

    <div class="p-4">
      <Alert v-if="detailsError" type="error" :message="detailsError" class="mb-4" />
      <div v-if="detailsLoading" class="mb-4 flex items-center gap-2 text-sm text-slate-500">
        <span class="loading loading-spinner loading-sm"></span>
        Chargement du dossier complet...
      </div>
      <div class="flex flex-wrap items-center gap-6 mb-8">
        <img src="~/assets/images/logo.png" alt="Logo ATEJO" class="w-20">
        <div class="flex flex-col gap-1">
          <div class="flex items-center gap-2 text-sm text-slate-500 uppercase">
            <img :src="getProfileImage" alt="Profile badge" class="h-6 w-6" />
            <span class="font-bold text-slate-800 tracking-wide">{{ props.profile.type }}</span>
            <span class="inline-flex items-center rounded-full bg-slate-100 px-2 py-0.5 text-xs text-slate-600">
              {{ props.profile.recordType || 'Type inconnu' }}
            </span>
          </div>
          <div class="text-3xl font-semibold text-slate-900">
            N° <span class="text-black">{{ props.profile.matricule || 'Non specifie' }}</span>
          </div>
          <p class="text-sm text-slate-500">
            Identifiant agent : <strong>{{ props.profile.username || '---' }}</strong>
          </p>
        </div>
        <div class="ml-auto">
          <div class="rounded-2xl border border-slate-100 bg-slate-50/70 p-3 shadow-sm">
            <p class="text-xs uppercase tracking-[0.3em] text-slate-400 mb-2">Photo du profil</p>
            <div class="flex items-center justify-center">
              <img
                v-if="profilePhoto"
                :src="profilePhoto"
                alt="Photo du profil"
                class="h-40 w-40 rounded-2xl object-cover border border-slate-200"
              />
              <div v-else class="flex h-40 w-40 items-center justify-center rounded-2xl bg-slate-200 text-slate-500 text-center text-xs px-4">
                Photo non disponible
              </div>
            </div>
          </div>
        </div>
      </div>

      <div class="flex flex-col gap-6 mb-3">
        <div class="flex flex-col lg:flex-row gap-6">
          <div class="flex-1 space-y-3">
            <ProjectModalDetailItem label="Nom Complet" :value="props.profile.fullname || 'Non specifie'"/>
            <ProjectModalDetailItem label="Date et lieu de naissance" :value="props.profile.birthDate ? `${formatDate(props.profile.birthDate)}` : 'Non specifie'"/>
            <div class="flex gap-8">
              <ProjectModalDetailItem label="Corps" :value="props.profile.profession  || 'Non specifie'"/>
              <ProjectModalDetailItem label="Grade" :value="props.profile.grade || 'Non specifie'"/>
            </div>
            <div class="flex gap-8">
              <ProjectModalDetailItem label="Genre" :value="props.profile.gender || 'Non specifie'"/>
              <ProjectModalDetailItem label="Region d'origine" :value="props.profile.residenceOrigin || 'Non specifie'"/>
            </div>
            <ProjectModalDetailItem label="Region residentielle" :value="props.profile.residenceRegion || 'Non specifie'"/>
            <ProjectModalDetailItem label="Departement residentiel" :value="props.profile.residentialDepartment || 'Non specifie'"/>
          </div>

          <div class="flex-1 space-y-3">
            <ProjectModalDetailItem label="Diplome Civil / Competences" :value="props.profile.civilDiploma || 'Non specifie'"/>
            <ProjectModalDetailItem label="Diplome Militaire" :value="props.profile.militaryDiploma || 'Non specifie'"/>
            <ProjectModalDetailItem label="Campagne / Operation Militaire" :value="props.profile.campaignOrMilitaryOperation || 'Non specifie'"/>
            <ProjectModalDetailItem label="N° Acte Mise en Retraite" :value="props.profile.retirementActNumber?.toString() || 'Non specifie'"/>
            <ProjectModalDetailItem label="Occupation ou Activite de Reconversion" :value="props.profile.occupationOrReconversionActivity || 'Non specifie'"/>
            <ProjectModalDetailItem class="text-red-500" label="Date de deces" :value="props.profile.isDeath ? formatDate(props.profile.deathDate) || 'Date inconnue' : 'Non specifie'"/>
            <ProjectModalDetailItem v-if="props.profile.isDeath && props.profile.deathMessage" label="Message lie au deces" :value="props.profile.deathMessage"/>
          </div>
        </div>

        <div class="grid gap-6 md:grid-cols-2">
          <div class="rounded-2xl border border-slate-100 bg-slate-50/70 p-4 shadow-sm">
            <p class="text-xs uppercase tracking-[0.3em] text-slate-400 mb-3">Coordonnees</p>
            <dl class="space-y-2 text-sm text-slate-600">
              <div class="flex items-center justify-between border-b border-slate-100 pb-2">
                <dt>Contact</dt>
                <dd class="font-semibold">{{ props.profile.phoneNumber || 'Non renseigne' }}</dd>
              </div>
              <div class="flex items-center justify-between border-b border-slate-100 pb-2">
                <dt>Agent saisie</dt>
                <dd class="font-semibold">{{ props.profile.userFullname || 'Non renseigne' }}</dd>
              </div>
              <div class="flex items-center justify-between border-b border-slate-100 pb-2">
                <dt>Statut dossier</dt>
                <dd class="font-semibold" :class="props.profile.isDeath ? 'text-rose-600' : 'text-emerald-600'">{{ props.profile.isDeath ? 'Decede' : 'En vie' }}</dd>
              </div>
              <div class="flex items-center justify-between">
                <dt>Enregistre le</dt>
                <dd class="font-semibold">{{ formatDate(props.profile.dateOfRecord as any) || 'N/A' }}</dd>
              </div>
            </dl>
          </div>
          <div class="rounded-2xl border border-slate-100 bg-white p-4 shadow-sm">
            <div class="flex items-center justify-between mb-3">
              <div>
                <p class="text-xs uppercase tracking-[0.3em] text-slate-400">Dossier numerique</p>
                <p class="text-sm text-slate-500">{{ attachments.length }} document(s) associe(s)</p>
              </div>
            </div>
            <div v-if="attachments.length" class="space-y-3 max-h-48 overflow-auto slim-scrollbar pr-1">
              <article
                v-for="(doc, idx) in attachments"
                :key="doc.fileName + idx"
                class="rounded-xl border border-slate-100 bg-slate-50/60 p-3"
              >
                <p class="text-sm font-semibold text-slate-800 truncate">{{ doc.fileName || 'Document.pdf' }}</p>
                <p class="text-xs text-slate-500 mb-2">{{ doc.contentType || 'application/pdf' }} &bull; {{ formatSize(doc.size) || 'Taille inconnue' }}</p>
                <div class="flex flex-wrap gap-2">
                  <button type="button" class="btn btn-xs btn-outline" @click.stop="openAttachment(doc)">Ouvrir</button>
                  <button type="button" class="btn btn-xs btn-ghost text-default" @click.stop="downloadAttachment(doc)">Telecharger</button>
                </div>
              </article>
            </div>
            <p v-else class="text-sm text-slate-400">Aucun fichier n'a ete associe a ce dossier.</p>
          </div>
        </div>
      </div>


      <!-- Boutons d'action -->
      <div class="flex items-center justify-end gap-3" v-if="role === 'operator' || role === 'admin'" >
        <button @click="openConfirmModal" class="btn btn-error" v-if="role === 'admin'" >
          <i class="fas fa-trash mr-2"></i> Supprimer
        </button>
        <NuxtLink :to="props.editLink" class="btn bg-deep-blue/90 text-white hover:bg-deep-blue">
          Éditer le profil
        </NuxtLink>
      </div>
    </div>
  </div>
</dialog>


  <!-- Modal de confirmation pour la suppression -->
  <dialog ref="confirmModalRef" class="modal modal-bottom sm:modal-middle">
    <div class="modal-box">
      <!-- Composants d'alerte pour les messages d'état -->
      <Alert v-if="errorMessage" type="error" :message="errorMessage" />
      <Alert v-if="successMessage" type="success" :message="successMessage" />

      <!-- Loader actif pendant la suppression -->
      <div v-if="loading" class="flex justify-center items-center h-full">
        <i class="loading loading-bars loading-lg"></i>
      </div>

      <!-- Contenu de confirmation de suppression -->
      <div v-if="!successMessage && !loading">
        <h3 class="text-lg font-bold">Confirmation de suppression</h3>
        <p class="py-4">Êtes-vous sûr de vouloir supprimer ce profil ? Cette action est irréversible.</p>
        <div class="modal-action">
          <!-- Bouton pour annuler la suppression -->
          <button @click="closeConfirmModal" class="btn">Annuler</button>

          <!-- Bouton pour confirmer la suppression -->
          <button @click="deleteProfile" class="btn btn-error">Confirmer</button>
        </div>
      </div>
    </div>
  </dialog>
</template>

<style scoped>
/* Styles supplémentaires si nécessaires */
</style>
