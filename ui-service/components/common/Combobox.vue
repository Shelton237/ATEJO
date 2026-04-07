<script setup lang="ts">
import { ref, computed, watch, onMounted } from 'vue'

const props = defineProps<{
  modelValue: string | undefined,
  options: string[],
  placeholder?: string,
  label?: string,
  id?: string
}>()

const emit = defineEmits<{
  (e: 'update:modelValue', v: string): void
}>()

const query = ref(props.modelValue || '')
watch(() => props.modelValue, v => { if (v !== query.value) query.value = v || '' })
watch(query, v => emit('update:modelValue', v))

const open = ref(false)
const filtered = computed(() => {
  const q = query.value.trim().toLowerCase()
  if (!q) return props.options.slice(0, 20)
  return props.options.filter(o => o.toLowerCase().includes(q)).slice(0, 20)
})

function select(o: string) {
  query.value = o
  open.value = false
}

function onFocus() { open.value = true }
function onBlur() { setTimeout(() => open.value = false, 150) }

onMounted(() => { /* noop */ })
</script>

<template>
  <div class="relative">
    <input
      :id="id"
      type="text"
      class="input input-bordered w-full"
      :placeholder="placeholder || 'Rechercher...'"
      v-model="query"
      @focus="onFocus"
      @blur="onBlur"
      autocomplete="off"
    />
    <ul
      v-if="open && filtered.length"
      class="absolute z-20 mt-1 w-full max-h-60 overflow-auto rounded-md bg-white shadow ring-1 ring-black ring-opacity-5"
    >
      <li
        v-for="o in filtered"
        :key="o"
        class="px-3 py-2 cursor-pointer hover:bg-gray-100"
        @mousedown.prevent="select(o)"
      >{{ o }}</li>
    </ul>
  </div>
  <p v-if="label" class="sr-only">{{ label }}</p>
</template>

