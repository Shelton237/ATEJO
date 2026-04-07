<script setup lang="ts">
import { ref, watch } from 'vue';
import type { Attachment } from '~/model/types/Profile';

const MAX_SIZE = 6 * 1024 * 1024; // 6 MB
const MAX_FILES = 10;

const props = defineProps<{
  modelValue?: Attachment[];
}>();

const emit = defineEmits<{
  (e: 'update:modelValue', value: Attachment[]): void;
}>();

const fileInput = ref<HTMLInputElement | null>(null);
const attachments = ref<Attachment[]>(props.modelValue ? [...props.modelValue] : []);
const errorMessage = ref<string | null>(null);

watch(
  () => props.modelValue,
  (value) => {
    attachments.value = value ? [...value] : [];
  }
);

function triggerSelect() {
  fileInput.value?.click();
}

function handleFileChange(event: Event) {
  const input = event.target as HTMLInputElement;
  const files = input.files;
  if (!files?.length) return;
  processFiles(files);
  input.value = '';
}

function processFiles(fileList: FileList) {
  errorMessage.value = null;

  if (attachments.value.length + fileList.length > MAX_FILES) {
    errorMessage.value = `Nombre maximal de fichiers (${MAX_FILES}) atteint. Supprimez un élément avant d'en ajouter un nouveau.`;
    return;
  }

  Array.from(fileList).forEach((file) => {
    if (file.type !== 'application/pdf') {
      errorMessage.value = 'Seuls les fichiers PDF sont autorisés.';
      return;
    }

    if (file.size > MAX_SIZE) {
      errorMessage.value = 'Chaque fichier doit être inférieur à 6 Mo.';
      return;
    }

    const reader = new FileReader();
    reader.onload = () => {
      const base64 = (reader.result as string).split(',')[1] || '';
      attachments.value = [
        ...attachments.value,
        {
          fileName: file.name,
          contentType: file.type,
          size: file.size,
          data: base64,
        },
      ];
      emit('update:modelValue', attachments.value.map((att) => ({ ...att })));
    };
    reader.readAsDataURL(file);
  });
}

function removeAttachment(index: number) {
  attachments.value.splice(index, 1);
  emit('update:modelValue', attachments.value.map((att) => ({ ...att })));
}

function openAttachment(att: Attachment) {
  if (!att.data) return;
  const url = `data:${att.contentType};base64,${att.data}`;
  const win = window.open(url, '_blank');
  if (win) {
    win.focus();
  }
}

function formatSize(bytes?: number) {
  if (!bytes && bytes !== 0) return '';
  if (bytes < 1024) return `${bytes} o`;
  const kb = bytes / 1024;
  if (kb < 1024) return `${kb.toFixed(1)} Ko`;
  return `${(kb / 1024).toFixed(1)} Mo`;
}
</script>

<template>
  <div class="attachment-uploader">
    <input
      ref="fileInput"
      type="file"
      accept="application/pdf"
      multiple
      class="hidden"
      @change="handleFileChange"
    />

    <div class="flex flex-col gap-3 rounded-xl border border-dashed border-slate-300 bg-slate-50/60 p-4 text-sm text-slate-600">
      <div class="flex flex-wrap items-center gap-3">
        <button type="button" class="btn btn-sm btn-outline" @click="triggerSelect">
          Sélectionner des PDF
        </button>
        <p class="text-xs text-slate-500">
          Jusqu'à {{ MAX_FILES }} fichiers PDF (≤ 6 Mo chacun).
        </p>
      </div>
      <div v-if="errorMessage" class="rounded-md bg-rose-50 px-3 py-2 text-xs text-rose-600">
        {{ errorMessage }}
      </div>
      <p v-if="!attachments.length" class="text-xs text-slate-400">
        Aucun document joint pour le moment.
      </p>
    </div>

    <ul v-if="attachments.length" class="mt-4 space-y-2">
      <li
        v-for="(attachment, index) in attachments"
        :key="attachment.fileName + index"
        class="flex items-center justify-between rounded-lg border border-slate-100 bg-white px-3 py-2 text-sm shadow-sm"
      >
        <div>
          <p class="font-medium text-slate-800">{{ attachment.fileName }}</p>
          <p class="text-xs text-slate-500">{{ formatSize(attachment.size) }}</p>
        </div>
        <div class="flex items-center gap-2">
          <button type="button" class="btn btn-xs btn-ghost text-default" @click="openAttachment(attachment)">
            Aperçu
          </button>
          <button type="button" class="btn btn-xs btn-ghost text-rose-500" @click="removeAttachment(index)">
            Retirer
          </button>
        </div>
      </li>
    </ul>
  </div>
</template>
