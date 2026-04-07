<script setup lang="ts">
const role = ref('');
definePageMeta({
  layout: 'home-dashboard'
});

const handleLogout = async () => {
  await useAuthStore().logout();
};

onMounted(() => {
  const currentUser = JSON.parse(localStorage.getItem("CURRENT_USER") || '{}');
  role.value = currentUser.role || '';
});
</script>
<template>
        <div class="w-80 bg-t bg-shape relative bg-[length:800px_800px] flex items-end">
      <img src="~/assets/images/logo.png" alt="Logo ATEJO"
           class="absolute top-1/2 -right-24 -translate-y-1/2 w-52 h-52 select-none">

      <ul class="w-full p-10 flex flex-col gap-5 text-white">
        <li>
          <NuxtLink to="/help" class="flex items-center gap-1 font-semibold">
            <IconHelp class="text-primary"/>
            <span>Aide</span>
          </NuxtLink>
        </li>
        <li v-if="role === 'admin'">
          <NuxtLink to="/settings" class="flex items-center gap-1 font-semibold">
            <IconSettings class="text-primary"/>
            <span>Paramètres</span>
          </NuxtLink>
        </li>
        
        <li v-if="role === 'admin'">
          <NuxtLink to="/dashboard/statistics" class="flex items-center gap-1 font-semibold">
            <IconSettings class="text-primary"/>
            <span>Statistiques</span>
          </NuxtLink>
        </li>
        <li>
          <button class="flex items-center gap-1 font-semibold text-red-600" @click="handleLogout">
            <IconLogout/>
            <span>Déconnexion</span>
          </button>
        </li>
      </ul>
        </div>
</template>