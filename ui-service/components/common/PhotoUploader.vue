<script setup lang="ts">
import { ref, watch } from 'vue'

const props = defineProps<{ modelValue?: string }>()
const emit = defineEmits<{ (e: 'update:modelValue', v: string | undefined): void }>()

const preview = ref<string | undefined>(props.modelValue)
watch(() => props.modelValue, v => { preview.value = v })

function onChange(e: Event) {
  const input = e.target as HTMLInputElement
  const file = input?.files?.[0]
  if (!file) return
  const reader = new FileReader()
  reader.onload = () => {
    const val = reader.result as string
    preview.value = val
    emit('update:modelValue', val)
  }
  reader.readAsDataURL(file)
}
</script>

<template>
  <div class="flex flex-col items-center gap-2">
    <div class="w-32 h-40 rounded overflow-hidden border bg-base-200 flex items-center justify-center">
      <img v-if="preview" :src="preview" alt="Photo" class="object-cover w-full h-full" />
      <span v-else class="text-xs text-gray-500">4x4</span>
    </div>
    <input type="file" accept="image/*" class="file-input file-input-bordered w-full" @change="onChange" />
  </div>
  
</template>

