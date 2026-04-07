<script setup lang="ts">
defineProps<{ src?: string }>();
</script>

<template>
  <div class="photo-frame" aria-label="Photo 4x4">
    <img v-if="src" :src="src" alt="Photo 4x4" />
    <div v-else class="photo-placeholder">4x4</div>
  </div>
  
  <p class="hint">Format requis: 4x4, visage centré (flou appliqué côté impression).</p>
</template>

<style scoped>
.photo-frame {
  width: 160px; /* ~4x4 cm à ~100-102dpi */
  height: 160px;
  border: 2px solid #ccc;
  border-radius: 4px;
  overflow: hidden;
  display: grid;
  place-items: center;
  background: #f9f9f9;
}
.photo-frame img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.photo-placeholder {
  color: #999;
  font-weight: 600;
}
.hint {
  font-size: 12px;
  color: #6b7280; /* gray-500 */
  margin-top: 6px;
}
</style>

