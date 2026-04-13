<script setup lang="ts">
import type { Profile, Attachment } from "~/model/types/Profile";
import { useDaisyUiModal } from "~/composables/useDaisyUiModal";
import { computed, ref } from 'vue';
import CivilImage from '~/assets/images/civil.svg';
import SoldatImage from '~/assets/images/soldat.svg';
import { warVictimsService } from "../../services/warVictimsService";

const { modalRef, openModal, closeModal } = useDaisyUiModal();
const confirmModalRef = ref<HTMLDialogElement | null>(null);
const loading = ref(false);
const errorMessage = ref<string | null>(null);
const successMessage = ref<string | null>(null);
const role = ref('');
const detailedProfile = ref<Profile | null>(null);
const detailsLoading = ref(false);
const detailsError = ref<string | null>(null);

const emit = defineEmits(['profileDeleted']);

const props = defineProps<{
  profile: Profile;
  editLink: string;
}>();

function getInitials(name: string): string {
  return name.split(' ').map(p => p.charAt(0)).join('').slice(0, 2).toUpperCase();
}

function formatDate(dateString: string): string {
  if (!dateString) return 'Date inconnue';
  const date = new Date(dateString);
  const day = String(date.getDate()).padStart(2, '0');
  const month = String(date.getMonth() + 1).padStart(2, '0');
  const year = date.getFullYear();
  return `${day}/${month}/${year}`;
}

const openConfirmModal = () => {
  confirmModalRef.value?.showModal();
  errorMessage.value = null;
  successMessage.value = null;
};

const closeConfirmModal = () => {
  confirmModalRef.value?.close();
  loading.value = false;
};

const deleteProfile = async () => {
  loading.value = true;
  errorMessage.value = null;
  successMessage.value = null;
  try {
    const isDeleted = await warVictimsService.deleteWarVictim(props.profile.id);
    if (isDeleted) {
      successMessage.value = "Profil supprimé avec succès.";
      closeModal();
      setTimeout(() => {
        closeConfirmModal();
        emit('profileDeleted');
      }, 5000);
    } else {
      throw new Error("La suppression n'a pas été effectuée avec succès.");
    }
  } catch (error) {
    errorMessage.value = "Erreur lors de la suppression du profil.";
  } finally {
    loading.value = false;
  }
};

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
    if (fetched) detailedProfile.value = fetched;
  } catch (error) {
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
  <!-- ── Carte profil ── -->
  <div
    @click="handleOpenModal"
    class="group relative bg-white border border-slate-100 rounded-2xl p-4 cursor-pointer shadow-sm hover:shadow-md hover:border-[#1a2d4a]/20 transition-all duration-200 flex flex-col gap-3"
  >
    <!-- En-tête : avatar + type badge -->
    <div class="flex items-start justify-between gap-2">
      <!-- Avatar : photo ou initiales -->
      <div class="shrink-0">
        <img
          v-if="props.profile.photoBase64"
          :src="props.profile.photoBase64"
          alt="Photo"
          class="w-11 h-11 rounded-xl object-cover border border-slate-100"
        />
        <div
          v-else
          class="w-11 h-11 rounded-xl flex items-center justify-center text-sm font-bold text-white"
          :class="props.profile.type === 'Soldat' ? 'bg-[#1a2d4a]' : 'bg-[#4D6079]'"
        >
          {{ getInitials(props.profile.fullname) }}
        </div>
      </div>

      <!-- Badge type -->
      <span
        class="inline-flex items-center gap-1 px-2 py-0.5 rounded-lg text-[10px] font-bold uppercase tracking-wide"
        :class="props.profile.type === 'Soldat'
          ? 'bg-[#1a2d4a]/10 text-[#1a2d4a]'
          : 'bg-[#4D6079]/10 text-[#4D6079]'"
      >
        <img :src="getProfileImage" alt="" class="w-3.5 h-3.5 object-contain" />
        {{ props.profile.type }}
      </span>
    </div>

    <!-- Nom et corps -->
    <div class="flex flex-col gap-0.5">
      <p class="font-bold text-slate-900 text-sm leading-tight truncate group-hover:text-[#1a2d4a] transition-colors">
        {{ props.profile.fullname || 'Nom inconnu' }}
      </p>
      <p class="text-[11px] text-slate-400 truncate">
        <span v-if="props.profile.grade">{{ props.profile.grade }} · </span>
        <span v-if="props.profile.profession">{{ props.profile.profession }}</span>
        <span v-else class="italic">Corps non renseigné</span>
      </p>
    </div>

    <!-- Pied : statut + région -->
    <div class="flex items-center justify-between gap-2 pt-1 border-t border-slate-50">
      <!-- Statut décès -->
      <span
        class="inline-flex items-center gap-1 text-[10px] font-semibold"
        :class="props.profile.isDeath ? 'text-zinc-500' : 'text-emerald-600'"
      >
        <span
          class="w-1.5 h-1.5 rounded-full inline-block"
          :class="props.profile.isDeath ? 'bg-zinc-400' : 'bg-emerald-400'"
        ></span>
        {{ props.profile.isDeath ? `Décédé · ${formatDate(props.profile.deathDate)}` : 'En vie' }}
      </span>

      <!-- Région -->
      <span v-if="props.profile.residenceRegion" class="text-[10px] text-slate-400 truncate max-w-[80px]">
        {{ props.profile.residenceRegion }}
      </span>
    </div>
  </div>

  <!-- ── Modal détail ── -->
  <dialog ref="modalRef" class="modal">
    <div class="modal-box w-8/12 max-w-2xl relative">
      <button
        @click="closeModal"
        class="absolute right-2 top-2 w-9 h-9 bg-zinc-200 hover:bg-zinc-300 flex items-center justify-center rounded-full"
      >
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
              N° <span class="text-black">{{ props.profile.matricule || 'Non spécifié' }}</span>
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
              <ProjectModalDetailItem label="Nom Complet" :value="props.profile.fullname || 'Non spécifié'"/>
              <ProjectModalDetailItem label="Date et lieu de naissance" :value="props.profile.birthDate ? formatDate(props.profile.birthDate) : 'Non spécifié'"/>
              <div class="flex gap-8">
                <ProjectModalDetailItem label="Corps" :value="props.profile.profession || 'Non spécifié'"/>
                <ProjectModalDetailItem label="Grade" :value="props.profile.grade || 'Non spécifié'"/>
              </div>
              <div class="flex gap-8">
                <ProjectModalDetailItem label="Genre" :value="props.profile.gender || 'Non spécifié'"/>
                <ProjectModalDetailItem label="Région d'origine" :value="props.profile.residenceOrigin || 'Non spécifié'"/>
              </div>
              <ProjectModalDetailItem label="Région de résidence" :value="props.profile.residenceRegion || 'Non spécifié'"/>
              <ProjectModalDetailItem label="Département résidentiel" :value="props.profile.residentialDepartment || 'Non spécifié'"/>
            </div>
            <div class="flex-1 space-y-3">
              <ProjectModalDetailItem label="Diplôme civil / Compétences" :value="props.profile.civilDiploma || 'Non spécifié'"/>
              <ProjectModalDetailItem label="Diplôme militaire" :value="props.profile.militaryDiploma || 'Non spécifié'"/>
              <ProjectModalDetailItem label="Campagne / Opération militaire" :value="props.profile.campaignOrMilitaryOperation || 'Non spécifié'"/>
              <ProjectModalDetailItem label="N° Acte mise en retraite" :value="props.profile.retirementActNumber?.toString() || 'Non spécifié'"/>
              <ProjectModalDetailItem label="Occupation / Reconversion" :value="props.profile.occupationOrReconversionActivity || 'Non spécifié'"/>
              <ProjectModalDetailItem
                class="text-rose-500"
                label="Date de décès"
                :value="props.profile.isDeath ? formatDate(props.profile.deathDate) || 'Date inconnue' : 'Non spécifié'"
              />
              <ProjectModalDetailItem v-if="props.profile.isDeath && props.profile.deathMessage" label="Message lié au décès" :value="props.profile.deathMessage"/>
            </div>
          </div>

          <div class="grid gap-6 md:grid-cols-2">
            <div class="rounded-2xl border border-slate-100 bg-slate-50/70 p-4 shadow-sm">
              <p class="text-xs uppercase tracking-[0.3em] text-slate-400 mb-3">Coordonnées</p>
              <dl class="space-y-2 text-sm text-slate-600">
                <div class="flex items-center justify-between border-b border-slate-100 pb-2">
                  <dt>Contact</dt>
                  <dd class="font-semibold">{{ props.profile.phoneNumber || 'Non renseigné' }}</dd>
                </div>
                <div class="flex items-center justify-between border-b border-slate-100 pb-2">
                  <dt>Agent de saisie</dt>
                  <dd class="font-semibold">{{ props.profile.userFullname || 'Non renseigné' }}</dd>
                </div>
                <div class="flex items-center justify-between border-b border-slate-100 pb-2">
                  <dt>Statut dossier</dt>
                  <dd class="font-semibold" :class="props.profile.isDeath ? 'text-rose-600' : 'text-emerald-600'">
                    {{ props.profile.isDeath ? 'Décédé' : 'En vie' }}
                  </dd>
                </div>
                <div class="flex items-center justify-between">
                  <dt>Enregistré le</dt>
                  <dd class="font-semibold">{{ formatDate((props.profile as any).dateOfRecord) || 'N/A' }}</dd>
                </div>
              </dl>
            </div>
            <div class="rounded-2xl border border-slate-100 bg-white p-4 shadow-sm">
              <div class="flex items-center justify-between mb-3">
                <div>
                  <p class="text-xs uppercase tracking-[0.3em] text-slate-400">Dossier numérique</p>
                  <p class="text-sm text-slate-500">{{ attachments.length }} document(s) associé(s)</p>
                </div>
              </div>
              <div v-if="attachments.length" class="space-y-3 max-h-48 overflow-auto slim-scrollbar pr-1">
                <article
                  v-for="(doc, idx) in attachments"
                  :key="doc.fileName + idx"
                  class="rounded-xl border border-slate-100 bg-slate-50/60 p-3"
                >
                  <p class="text-sm font-semibold text-slate-800 truncate">{{ doc.fileName || 'Document.pdf' }}</p>
                  <p class="text-xs text-slate-500 mb-2">{{ doc.contentType || 'application/pdf' }} · {{ formatSize(doc.size) || 'Taille inconnue' }}</p>
                  <div class="flex flex-wrap gap-2">
                    <button type="button" class="btn btn-xs btn-outline" @click.stop="openAttachment(doc)">Ouvrir</button>
                    <button type="button" class="btn btn-xs btn-ghost text-default" @click.stop="downloadAttachment(doc)">Télécharger</button>
                  </div>
                </article>
              </div>
              <p v-else class="text-sm text-slate-400">Aucun fichier associé à ce dossier.</p>
            </div>
          </div>
        </div>

        <!-- Actions -->
        <div class="flex items-center justify-end gap-3" v-if="role === 'operator' || role === 'admin'">
          <button @click="openConfirmModal" class="btn btn-error btn-sm" v-if="role === 'admin'">
            <i class="fas fa-trash mr-2"></i> Supprimer
          </button>
          <NuxtLink :to="props.editLink" class="btn btn-sm bg-[#1a2d4a] text-white hover:bg-[#2a3d5a]">
            <i class="fas fa-pen mr-2"></i> Éditer le profil
          </NuxtLink>
        </div>
      </div>
    </div>
  </dialog>

  <!-- Modal confirmation suppression -->
  <dialog ref="confirmModalRef" class="modal modal-bottom sm:modal-middle">
    <div class="modal-box">
      <Alert v-if="errorMessage" type="error" :message="errorMessage" />
      <Alert v-if="successMessage" type="success" :message="successMessage" />
      <div v-if="loading" class="flex justify-center items-center h-full">
        <span class="loading loading-bars loading-lg"></span>
      </div>
      <div v-if="!successMessage && !loading">
        <h3 class="text-lg font-bold text-[#1a2d4a]">Confirmation de suppression</h3>
        <p class="py-4 text-sm text-slate-600">Êtes-vous sûr de vouloir supprimer ce profil ? Cette action est irréversible.</p>
        <div class="modal-action">
          <button @click="closeConfirmModal" class="btn btn-sm btn-ghost">Annuler</button>
          <button @click="deleteProfile" class="btn btn-sm btn-error">Confirmer la suppression</button>
        </div>
      </div>
    </div>
  </dialog>
</template>

<style scoped>
.slim-scrollbar::-webkit-scrollbar { width: 3px; }
.slim-scrollbar::-webkit-scrollbar-thumb { background: #e2e8f0; border-radius: 10px; }
</style>
