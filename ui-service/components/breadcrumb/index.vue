<template>
    <div class="mb-5 mt-10">
      <h3 class="text-5xl font-medium font-genesize">{{ title }}</h3>
      <div class="flex italic text-sm">
        <NuxtLink v-for="(link, index) in links" :key="index" :to="link.path" 
                  :class="link.class">{{ link.label }}</NuxtLink>
      </div>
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