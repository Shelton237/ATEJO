<template>
    <div class="table-view w-full overflow-x-auto">
        <table class="table-auto w-full text-left border-collapse">
        <!-- Table Header with Sorting -->
        <thead>
          <tr>
            <th class="px-4 py-2 border-b font-semibold">#</th> <!-- Index column -->
            <th
              v-for="header in internalHeaders"
              :key="header.key"
              class="px-4 py-2 border-b font-semibold cursor-pointer"
              @click="header.sortable && sortBy(header.key)"
            >
              {{ header.label }}
              <span v-if="header.sortable" class="ml-1">
                <!-- Sort icons -->
                <span v-if="sortKey === header.key">
                  <IconAsc v-if="sortOrder === 'asc'" />
                  <IconDesc v-else-if="sortOrder === 'desc'" />
                </span>
                <i v-else class="fas fa-sort text-gray-400"></i> <!-- Default icon when not sorted -->
              </span>
            </th>
          </tr>
        </thead>
  
        <!-- Table Body -->
        <tbody>
          <tr v-for="(row, index) in sortedData" :key="index" class="hover:bg-gray-100">
            <th class="px-4 py-2 border-b">{{ index + 1 }}</th> <!-- Row Index -->
            <td v-for="header in internalHeaders" :key="header.key" class="px-4 py-2 border-b">
              <template v-if="typeof row[header.key] === 'string' && row[header.key]?.startsWith('data:image')">
                <img :src="row[header.key]" alt="photo" class="w-10 h-10 rounded object-cover" />
              </template>
              <template v-else>
                {{ row[header.key] }}
              </template>
            </td>
          </tr>
          <!-- No Data Row -->
          <tr v-if="sortedData.length === 0">
            <td :colspan="internalHeaders.length + 1" class="px-4 py-2 border-b text-center text-gray-500">
              Aucun profil trouvé
            </td>
          </tr>
        </tbody>
  
        <!-- Table Footer -->
        <tfoot>
          <tr>
            <th class="px-4 py-2 border-b font-semibold">#</th> <!-- Index column -->
            <th v-for="header in internalHeaders" :key="header.key" class="px-4 py-2 border-b font-semibold">
              {{ header.label }}
            </th>
          </tr>
        </tfoot>
      </table>
    </div>
  </template>
  
  <script setup lang="ts">
  
  interface Header {
    label: string;
    key: string;
    sortable?: boolean; // Make sortable optional
  }
  
  const props = defineProps({
    headers: {
      type: Array as PropType<Header[]>,
      required: true,
    },
    data: {
      type: Array as PropType<Record<string, any>[]>,
      required: true,
    },
  });
  
  const internalHeaders = computed<Header[]>(() => {
    const hasPhoto = (props.data || []).some((d: any) => typeof d?.photoBase64 === 'string' && d.photoBase64.startsWith('data:image'));
    const includesPhoto = (props.headers || []).some((h: any) => h?.key === 'photoBase64');
    if (hasPhoto && !includesPhoto) {
      return [{ label: 'Photo', key: 'photoBase64' }, ...(props.headers as Header[])];
    }
    return props.headers as Header[];
  });
  
  const sortKey = ref<string | null>(null); // Current column to sort by
  const sortOrder = ref<'asc' | 'desc' | null>(null); // Current sort order
  
  // Toggle sorting order on header click
  const sortBy = (key: string) => {
    if (sortKey.value === key) {
      // Toggle sort order
      sortOrder.value = sortOrder.value === 'asc' ? 'desc' : (sortOrder.value === 'desc' ? null : 'asc');
      if (sortOrder.value === null) sortKey.value = null; // Reset sort key if no order
    } else {
      sortKey.value = key;
      sortOrder.value = 'asc';
    }
  };
  
  // Helper function to normalize data types
  const compareValues = (a: any, b: any, order: 'asc' | 'desc') => {
    const [aValue, bValue] = [a, b].map(value => {
      if (value == null) return ''; // Treat null or undefined as empty string
      if (typeof value === 'string') return value.toLowerCase();
      if (value instanceof Date) return value.getTime();
      return value;
    });
  
    if (aValue === bValue) return 0;
    return order === 'asc' ? (aValue > bValue ? 1 : -1) : (aValue < bValue ? 1 : -1);
  };
  
  // Compute sorted data based on current sort key and order
  const sortedData = computed(() => {
    if (!sortKey.value || !sortOrder.value) return props.data;
  
    return [...props.data].sort((a, b) => {
      return compareValues(a[sortKey.value], b[sortKey.value], sortOrder.value as 'asc' | 'desc');
    });
  });
  </script>
  
