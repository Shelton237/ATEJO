<template>
  <div class="md:h-24 py-4 bg-deep-blue text-white font-genesize md:fixed z-50 inset-x-0 top-0">
    <div class="container flex flex-col md:flex-row md:justify-between gap-4">
      <!-- Logo and Title -->
      <div class="flex items-center flex-col md:flex-row md:gap-4">
        <NuxtLink to="/dashboard">
          <img src="~/assets/images/logo.png" alt="Logo ATEJO" class="w-16" />
        </NuxtLink>
        <div class="text-5xl">Gestion - {{ title }}</div>
      </div>
      
      <!-- Navigation Links -->
      <div class="flex items-center justify-center text-zinc-400 text-4xl md:text-5xl gap-3 md:gap-4">
        <NuxtLink 
          to="/dashboard/veterans" 
          class="lg:hover:text-white lg:hover:underline" 
          :class="{ 'text-white underline': isActiveRoute('/dashboard/veterans') }"
        >
          AC
        </NuxtLink>
        <NuxtLink 
          to="/dashboard/death-in-operations" 
          class="lg:hover:text-white lg:hover:underline" 
          :class="{ 'text-white underline': isActiveRoute('/dashboard/death-in-operations') }"
        >
          MO
        </NuxtLink>
        <NuxtLink 
          to="/dashboard/war-victims" 
          class="lg:hover:text-white lg:hover:underline" 
          :class="{ 'text-white underline': isActiveRoute('/dashboard/war-victims') }"
        >
          VG
        </NuxtLink>
        <NuxtLink 
          to="/dashboard/deceased" 
          class="lg:hover:text-white lg:hover:underline" 
          :class="{ 'text-white underline': isActiveRoute('/dashboard/deceased') }"
        >
          DD
        </NuxtLink>
      </div>
      
      <!-- User Dropdown with Username and Role -->
      <div class="dropdown dropdown-end flex items-center relative">
        <div tabindex="0" role="button" class="w-12 h-12 bg-black text-white flex items-center justify-center border-2 border-primary rounded-full">
          <IconUser />
        </div>
        <ul tabindex="0" class="dropdown-content top-full menu bg-base-100 text-2xl text-black rounded-box z-[1] w-60 p-2 shadow">
          <li>
            <span class="hidden md:inline font-medium">
              {{ username }} - <span class="text-gray-400">{{ role }}</span>
            </span>
          </li>
          <li v-if="role === 'admin'">
            <NuxtLink to="/settings" class="hover:bg-gray-default transition-colors">
              <IconSettings />
              <span>Paramètres</span>
            </NuxtLink>
          </li>
          <li>
            <button @click="handleLogout" class="hover:bg-gray-default transition-colors">
              <IconLogout />
              <span>Déconnexion</span>
            </button>
          </li>
        </ul>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { useRoute } from 'vue-router';

const props = defineProps<{
  title: string; // Define prop type
}>();

const route = useRoute(); // Get the current route

// Computed function to check if the route matches the given path
const isActiveRoute = (path: string) => {
  return route.path.startsWith(path);
};

// Retrieve username and role from localStorage
const username = ref(''); 
const role = ref('');

onMounted(() => {
  const currentUser = JSON.parse(localStorage.getItem("CURRENT_USER") || '{}');
  username.value = currentUser.username || 'User';
  role.value = currentUser.role || 'Role';
});

// Logout function
const handleLogout = async () => {
  await useAuthStore().logout(); // Ensure this method is defined in your auth store
  console.log('Déconnexion...'); // Log logout action
};
</script>

<style scoped>
/* Additional styles if necessary */
</style>