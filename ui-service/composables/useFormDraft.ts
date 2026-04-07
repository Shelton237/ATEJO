import { ref, watch, toRaw } from 'vue'

export function useFormDraft<T extends object>(key: string, initial: T) {
  const data = ref<T>(load() ?? initial) as any
  const saving = ref(false)

  let t: any
  watch(data, (val) => {
    saving.value = true
    clearTimeout(t)
    t = setTimeout(() => {
      try {
        localStorage.setItem(key, JSON.stringify(toRaw(val)))
      } finally {
        saving.value = false
      }
    }, 500)
  }, { deep: true })

  function reset() {
    data.value = JSON.parse(JSON.stringify(initial))
    localStorage.removeItem(key)
  }

  function load() {
    const raw = localStorage.getItem(key)
    if (!raw) return null
    try { return JSON.parse(raw) } catch { return null }
  }

  return { data, saving, reset }
}

