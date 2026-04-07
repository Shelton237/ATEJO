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
  <div class="flex min-h-screen">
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
            <IconSpeedor class="text-primary"/>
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
    <div class="flex flex-1 items-center justify-center flex-col gap-10">
      <div
          class="w-[92%] max-w-3xl h-[350px] md:h-[500px] lg:h-[550px] m-grid font-genesize text-2xl leading-[.8] text-center md:text-5xl">
        <NuxtLink to="/dashboard/deceased"
                  class="hover:scale-[1.02] transition-all border-2 border-zinc-200 div1 bg-white px-2 py-5 flex items-center justify-center flex-col gap-1 md:gap-2">
          <img src="~/assets/images/deceased.png" alt="" class="w-1/2">
          <span>DÉCÉDÉS</span>
        </NuxtLink>
        <NuxtLink to="/dashboard/veterans"
                  class="hover:scale-[1.02] transition-all border-2 border-zinc-200 div2 bg-deep-blue px-2 py-5 flex items-center justify-center text-center leading-none flex-col gap-1 md:gap-2">
          <img src="~/assets/images/old-cmb.png" alt="" class="w-1/4">
          <span>ANCIENS CMB</span>
        </NuxtLink>
        <NuxtLink to="/dashboard/war-victims"
                  class="hover:scale-[1.02] border-2 border-zinc-200 div3 bg-white px-2 py-5 flex items-center justify-center flex-col gap-1 md:gap-2">
          <img src="~/assets/images/victim.png" alt="" class="w-1/3">
          <span>VICTIME DE GUERRE</span>
        </NuxtLink>
        <NuxtLink to="/dashboard/death-in-operations"
                  class="hover:scale-[1.02] border-2 relative border-zinc-200 div4 bg-deep-blue px-2 py-5 flex items-center justify-center flex-col">
          <span class="absolute left-3 top-5">MORTS EN OPÉRATION</span>
          <img src="~/assets/images/deaths.png" alt="" class="">
        </NuxtLink>
      </div>
      <div class="font-bold text-center">copyright &copy; <span class="text-black/90">
      Ministère de la défense du Cameroun | SED/CAVG</span> by ZTechnologies
      </div>
    </div>
  </div>
</template>

<style scoped lang="scss">

.m-grid {
  display: grid;
  gap: 5px;
  grid-template-columns: repeat(3, 1fr);
  grid-template-areas:
      "div1 div2 div3"
      "div1 div2 div3"
      "div1 div4 div4";
}

.div1 {
  grid-area: div1;
}

.div2 {
  grid-area: div2;
}

.div3 {
  grid-area: div3;
}

.div4 {
  grid-area: div4;
}


</style>