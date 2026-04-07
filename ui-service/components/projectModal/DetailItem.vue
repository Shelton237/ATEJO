<script setup lang="ts">
defineProps({
  label: {
    type: String,
    required: true,
  },
  value: {
    type: String,
    required: true,
    default: '___'
  },
});
</script>

<template>
  <div class="flex flex-col mb-2">
    <span class="text-xs font-semibold">{{ label }}</span>
    <span class="text-black text-base font-semibold">{{ value }}</span>
  </div>
</template>
