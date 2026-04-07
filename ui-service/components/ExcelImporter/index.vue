<template>
  <li class="mb-2">
    <!-- Button to open the Import Modal -->
    <button @click="openImportModal" class="mr-2 btn btn-sm text-black bg-white">
      <span>Importer</span>
      <IconImport />
    </button>

    <dialog ref="importModalRef" class="modal modal-bottom sm:modal-middle">
      <div class="modal-box">
        <!-- Composants d'alerte pour les messages d'état -->
        <Alert v-if="errorMessage" type="error" :message="errorMessage" />
        <Alert v-if="successMessage" type="success" :message="successMessage" />

        <!-- Loader actif pendant l'importation -->
        <div v-if="loading" class="flex justify-center items-center h-full">
          <i class="loading loading-bars loading-lg"></i>
        </div>

        <!-- Contenu pour l'importation de fichier -->
        <div v-if="!successMessage && !loading">
          <h3 class="text-lg font-bold">Importer des données</h3>
          <p class="py-4">Veuillez télécharger le fichier Excel contenant les données à importer.</p>
          <input type="file" @change="handleFileChange" accept=".xlsx" class="file-input file-input-bordered w-full max-w-xs" />

          <div class="modal-action">
            <!-- Bouton pour annuler l'importation -->
            <button @click="closeImportModal" class="btn">Annuler</button>

            <!-- Bouton pour commencer l'importation -->
            <button @click="importData" class="btn btn-primary" :disabled="!selectedFile || loading">Importer</button>
          </div>
        </div>
      </div>
    </dialog>
  </li>
</template>

<script setup lang="ts">
import { ref, defineProps, watch } from 'vue';
import { warVictimsService } from '../../services/warVictimsService';

const props = defineProps<{
  recordType: string;
  onImportSuccess: () => void; // Event handler for import success
}>();

const importModalRef = ref<HTMLDialogElement | null>(null);
const loading = ref(false);
const selectedFile = ref<File | null>(null);
const successMessage = ref<string | null>(null);
const errorMessage = ref<string | null>(null);

// Fonction pour gérer le changement de fichier
const handleFileChange = (event: Event) => {
  const target = event.target as HTMLInputElement;
  if (target.files && target.files.length > 0) {
    selectedFile.value = target.files[0];
  } else {
    selectedFile.value = null;
  }
};

// Fonction pour importer les données
const importData = async () => {
  if (selectedFile.value) {
    loading.value = true;
    successMessage.value = null;
    errorMessage.value = null;

    try {
      await warVictimsService.importWarVictimsFromExcel(selectedFile.value, props.recordType);
      successMessage.value = "Données importées avec succès!";
      props.onImportSuccess(); // Emit the import success event
      setTimeout(() => { successMessage.value = null }, 3000); // Réinitialiser le message après 3s
      closeImportModal();
    } catch (error) {
      errorMessage.value = "Erreur lors de l'importation : " + (error as Error).message;
    } finally {
      loading.value = false;
    }
  }
};

// Fonction pour fermer le modal d'importation
const closeImportModal = () => {
  importModalRef.value?.close();
};

// Ouvrir le modal d'importation
const openImportModal = () => {
  importModalRef.value?.showModal();
};
</script>

<style scoped>
/* Ajoutez vos styles ici si nécessaire */
</style>