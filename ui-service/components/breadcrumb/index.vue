<template>
    <div class="mb-5 mt-4">
      <h3 class="text-3xl font-bold font-sans text-[#1a2d4a]">{{ title }}</h3>
      <nav class="flex text-sm space-x-2 mt-1">
        <template v-for="(link, index) in links" :key="index">
          <NuxtLink 
            v-if="link.path !== '#' && index < links.length - 1" 
            :to="link.path" 
            class="hover:underline transition-all opacity-70 hover:opacity-100"
          >{{ link.label }}</NuxtLink>
          <span v-else class="font-semibold text-[#1a2d4a]">{{ link.label }}</span>
          <span v-if="index < links.length - 1" class="opacity-50 mx-2">/</span>
        </template>
      </nav>
    </div>
  </template>
  
  <script>
  export default {
    name: 'Breadcrumb',
    props: {
      title: {
        type: String,
        required: true,
      },
      links: {
        type: Array,
        required: true,
      },
      type: {
        type: String,
        required: true,
      },
    },
  };
  </script>
  
  <style scoped>
  /* Ajoutez des styles personnalisés ici si nécessaire */
  </style>  