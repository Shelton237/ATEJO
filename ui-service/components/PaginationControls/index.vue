<template>
  <div class="pagination-controls join mt-4 flex items-center justify-between">
    <!-- Previous Page Button -->
    <button
      class="join-item btn"
      @click="$emit('changePage', currentPage - 1)"
      :disabled="currentPage === 0"
    >
      «
    </button>

    <!-- Current Page Display -->
    <span class="join-item btn">
      Page {{ currentPage + 1 }} sur {{ totalPages }} ({{ totalElements }} total)
    </span>

    <!-- Next Page Button -->
    <button
      class="join-item btn"
      @click="$emit('changePage', currentPage + 1)"
      :disabled="currentPage >= totalPages - 1"
    >
      »
    </button>

    <!-- Page Size Selection -->
    <div class="flex items-center gap-2 ml-4">
      <label for="perPage" class="text-sm">Par page:</label>
      <select
        id="perPage"
        v-model="localPageSize"
        class="select join-item btn"
      >
        <option v-for="size in [5, 10, 20, 50, 100, 200]" :key="size" :value="size">
          {{ size }}
        </option>
      </select>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue';

// Props définition
const props = defineProps({
  currentPage: { type: Number, required: true },
  totalPages: { type: Number, required: true },
  totalElements: { type: Number, required: true },
  pageSize: { type: Number, required: true },
});

// Émissions d'événements
const emit = defineEmits(['changePage', 'updatePageSize']);

// Synchronisation locale pour la sélection de taille de page
const localPageSize = ref(props.pageSize);

// Surveiller les changements depuis les props
watch(
  () => props.pageSize,
  (newPageSize) => {
    localPageSize.value = newPageSize;
  }
);

// Surveiller localPageSize pour émettre des mises à jour automatiques
watch(localPageSize, (newSize) => {
  emit('updatePageSize', Number(newSize));
});
</script>

<style scoped>
.pagination-controls {
  padding: 1rem;
  background-color: #f8f9fa;
  border-top: 1px solid #dee2e6;
}

.join-item {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  border: 1px solid #ced4da;
  padding: 0.5rem 1rem;
  border-radius: 0.25rem;
  margin: 0 0.25rem;
}

.select {
  padding: 0.5rem;
  border: 1px solid #ced4da;
  border-radius: 0.25rem;
}
</style>